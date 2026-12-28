package com.cultivera.cvera;

import com.cultivera.cvera.agriculture.FieldVarieties;
import com.cultivera.cvera.catalog.Catalogs;
import com.cultivera.cvera.cellar.IndustrialBrewing;
import com.machinera.mhera.world.MachineAutomation;
import com.mojang.logging.LogUtils;
import com.wikiera.core.loader.WikiRepository;
import com.wikiera.core.model.WikiAnchor;
import com.wikiera.core.model.WikiBlock;
import com.wikiera.core.model.WikiEntry;
import com.wikiera.mc.WikiClientRuntime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

/** Checks the actual creative inventory, world blocks and guides in the live Wikiera index. */
public final class WikiInventory {
    private static final Pattern LINK = Pattern.compile("§<link;([^;]+);");
    private static final Set<String> SPECIES = Set.of(
            "crop_fibers", "crop_garden", "crop_produce", "crop_minerals", "crop_exotic");

    private WikiInventory() {}

    private static void target(WikiRepository wiki, String source, String raw) {
        var dest = WikiAnchor.parse(raw);
        var article = wiki.getEntry(dest).orElseThrow(
                () -> new IllegalStateException("Broken link " + source + " -> " + dest));
        if (dest.hasSection() && article.findSection(dest.sectionId()).isEmpty())
            throw new IllegalStateException("Missing section " + source + " -> " + dest);
    }

    private static int checkLinks(WikiRepository wiki, WikiEntry page) {
        int checked = 0;
        if (!page.language().equals(wiki.getLanguage()) || page.sections().isEmpty())
            throw new IllegalStateException("Incomplete translation " + page.anchor());
        for (var section : page.sections()) {
            for (var block : section.blocks()) {
                List<String> texts = List.of();
                if (block instanceof WikiBlock.Paragraph p) texts = List.of(p.text());
                if (block instanceof WikiBlock.Bullets b) texts = b.items();
                if (block instanceof WikiBlock.Callout c) texts = List.of(c.text());
                if (block instanceof WikiBlock.Table t) texts = t.rows().stream().flatMap(List::stream).toList();
                if (block instanceof WikiBlock.ItemShowcase display) {
                    for (var card : display.items()) {
                        if (card.target().isBlank()) continue;
                        target(wiki, page.id(), card.target());
                        checked++;
                    }
                }
                for (String text : texts) {
                    var links = LINK.matcher(text);
                    while (links.find()) {
                        target(wiki, page.id(), links.group(1));
                        checked++;
                    }
                }
            }
        }
        return checked;
    }

    private static void lookup(WikiRepository wiki, String key, String expected) {
        var anchors = wiki.resolveAllItemBindings(key);
        if (anchors.size() != 1 || !anchors.get(0).entryKey().equals(expected))
            throw new IllegalStateException("Expected " + key + " to open " + expected + ", got " + anchors);
    }

    private static void search(WikiRepository wiki, String zh, String en, String expected) {
        var query = wiki.getLanguage().equals("zh_cn") ? zh : en;
        var results = wiki.search(query);
        if (results.stream().noneMatch(hit -> hit.entry().anchor().entryKey().equals(expected)))
            throw new IllegalStateException("Missing search result " + query + " -> " + expected);
    }

    /** A guide can reuse an item icon but must never compete with the item's own binding. */
    public static int check() {
        var items = new TreeSet<String>();
        Content.display(item -> items.add(MachineAutomation.id(item.getDefaultInstance())));
        var wiki = WikiClientRuntime.get().repository();
        var articles = new TreeSet<String>();
        for (var id : items) {
            var links = wiki.resolveAllItemBindings(id);
            if (links.size() != 1) throw new IllegalStateException(id + " bindings: " + links);
            var page = wiki.getEntry(links.get(0)).orElseThrow();
            if (!page.icon().equals(id) || !articles.add(page.id()))
                throw new IllegalStateException("Wrong page " + id);
        }
        var pages = new ArrayList<>(wiki.getEntries("cvera"));
        boolean kitchen = Catalogs.modules().enabled("farmersdelight");
        // Eleven general equipment and material pages remain searchable without the kitchen.
        int guides = (int) pages.stream().filter(p -> p.id().equals("field")
                || p.category().endsWith("_guides")).count();
        for (String fluid : IndustrialBrewing.FLUIDS) lookup(wiki, fluid, fluid);
        if (guides != 19 || items.size() < (kitchen ? 288 : 225)
                || pages.size() != items.size() + guides + (kitchen ? 0 : 11))
            throw new IllegalStateException("Visible " + items.size() + " pages " + pages.size() + " guides " + guides);
        int crops = 0;
        for (var crop : Catalogs.active().crops().values()) {
            lookup(wiki, crop.block(), crop.produce());
            crops++;
        }
        for (String key : FieldVarieties.FOUNDERS) {
            lookup(wiki, "cvera:wild_" + key, Catalogs.fieldSeed("cvera:" + key + "_crop"));
            crops++;
        }
        if (crops != 18) throw new IllegalStateException("Plant block bindings " + crops);
        lookup(wiki, "mhera:crop_seed_bag", "mhera:crop_seed_bag");
        lookup(wiki, "mhera:crop_stick", "mhera:crop_stick");
        lookup(wiki, "mhera:crop_carrier", "mhera:crop_breeding");
        var breeding = wiki.getEntries("mhera").stream().filter(p ->
                p.category().startsWith("crop_") || p.category().equals("crops_construction")
                        || Set.of("seed_sorter", "seed_producer", "crop_harvester", "cropmatron").contains(p.id()))
                .toList();
        long hybrids = breeding.stream().filter(p -> SPECIES.contains(p.category())).count();
        if (hybrids != 33 || breeding.stream().noneMatch(p -> p.id().equals("cultivera_fields")))
            throw new IllegalStateException("Missing hybrid or bridge entries " + hybrids);
        pages.addAll(breeding);
        int checked = pages.stream().mapToInt(p -> checkLinks(wiki, p)).sum();
        search(wiki, "钻石蔗", "Diareed", "mhera:crop_diareed");
        search(wiki, "田间杂交", "Field breeding", "cvera:field_breeding");
        search(wiki, "风味选育", "Breeding for flavor", "cvera:brewing_flavors");
        search(wiki, "春樱花香", "Spring blossom", "cvera:brewing_casks");
        search(wiki, "酒意", "Alcohol", "cvera:brewing_alcohol");
        search(wiki, "工业果酒", "Industrial Fruit Wine", "cvera:industrial_fruit_wine");
        search(wiki, "培养液", "Culture medium", "cvera:brewing_industrial");
        LogUtils.getLogger().info("CVERA WIKI LINKS {} resolved, {} guides, {} field blocks, {} stick hybrids, 7 searches",
                checked, guides, crops, hybrids);
        return items.size();
    }
}
