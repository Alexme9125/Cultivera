package com.cultivera.cvera.machine;

import com.cultivera.cvera.Content;
import com.cultivera.cvera.agriculture.FieldVarieties;
import com.cultivera.cvera.catalog.Catalogs;
import com.cultivera.cvera.catalog.Profiles.Fluid;
import com.cultivera.cvera.cellar.IndustrialBrewing;
import com.cultivera.cvera.cellar.WineData;
import com.cultivera.cvera.compat.viewer.RecipePages;
import com.machinera.mhera.api.crop.minecraft.CropSeedAccess;
import com.machinera.mhera.content.ChemicalPoolLogic;
import com.machinera.mhera.content.ChemicalPoolLogic.ItemView;
import com.machinera.mhera.content.ChemicalPoolLogic.TankView;
import com.machinera.mhera.content.ChemicalReactionRecipes;
import com.machinera.mhera.industrial.WorkshopPlatform;
import com.machinera.mhera.world.MachineAutomation;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;

/**
 * Dedicated world checks that execute actual machine transactions with a deterministic tick clock.
 */
public final class FarmChecks {
    private FarmChecks() {}

    static MachineNode machine(ServerLevel server, BlockPos pos, String path) {
        server.setBlockAndUpdate(pos, Machines.block(path).defaultBlockState());
        return (MachineNode) server.getBlockEntity(pos);
    }

    static void test(boolean ok, String message) {
        if (!ok) throw new IllegalStateException(message);
    }

    static void charge(MachineNode node, int amount) {
        for (int n = amount; n > 0; n -= 32)
            test(node.receive(Math.min(32, n)) == Math.min(32, n), "Unexpected FE capacity");
    }

    static void run(ServerLevel server, MachineNode node, int start, int time) {
        for (int i = start; i < start + time; i++) node.advance(server, i);
    }

    /** Checks which recipes actually reached the live Machinera pool. */
    public static int checkReactions() {
        var expected = new TreeSet<>(Set.of("knead_sorghum", "sorghum_syrup", "dewberry_punch"));
        var mods = Catalogs.modules();
        if (mods.enabled("farmersdelight")) {
            expected.addAll(
                    List.of(
                            "corn_beef",
                            "grape_roll",
                            "knead_wheat",
                            "tomato_noodles",
                            "tomato_sauce"));
        }
        if (mods.enabled("kaleidoscope_cookery")
                && Catalogs.registry().item("kaleidoscope_cookery:flour")
                && Catalogs.registry().item("kaleidoscope_cookery:raw_dough")) {
            expected.add("knead_cookery");
        }
        var actual = new TreeSet<String>();
        for (var recipe : ChemicalReactionRecipes.all()) {
            if (!recipe.id().startsWith("cvera:")) continue;
            var key = recipe.id().substring(recipe.id().lastIndexOf('/') + 1);
            test(actual.add(key), "Repeated reaction " + key);
            int cost = key.equals("corn_beef") || key.equals("tomato_sauce") ? 24 : 16;
            test(recipe.energyPerTick() == cost, "Reaction FE/t " + key);
            if (key.equals("sorghum_syrup") || key.equals("dewberry_punch")) {
                boolean syrup = key.equals("sorghum_syrup");
                var liquid =
                        syrup ? "cvera:juice/cvera/honey_sorghum" : "cvera:juice/cvera/dewberry";
                int amount = syrup ? 500 : 250;
                var portion = new ItemView("cvera:sorghum_syrup", 1, 64);
                var empty = new ItemView("", 0, 64);
                for (int input : List.of(amount - 1, amount)) {
                    var result =
                            ChemicalPoolLogic.match(
                                    recipe,
                                    1,
                                    1,
                                    List.of(new TankView(liquid, input, 1000)),
                                    List.of(new TankView("", 0, 1000)),
                                    List.of(syrup ? empty : portion),
                                    List.of(empty),
                                    String::equals,
                                    (slot, tag) -> false);
                    test(result.ready() == (input == amount), "Reaction threshold " + key);
                    if (!result.ready()) continue;
                    test(
                            result.fluidDebits()
                                    .equals(List.of(new ChemicalPoolLogic.FluidDebit(0, amount))),
                            "Wrong fluid consumption " + key);
                    if (syrup) {
                        test(
                                result.itemCredits()
                                                .equals(
                                                        List.of(
                                                                new ChemicalPoolLogic.ItemCredit(
                                                                        0, portion.itemId(), 1)))
                                        && result.fluidCredits().isEmpty(),
                                "Syrup yield");
                    } else {
                        test(
                                result.itemDebits()
                                                .equals(
                                                        List.of(
                                                                new ChemicalPoolLogic.ItemDebit(
                                                                        0, 1)))
                                        && result.fluidCredits()
                                                .equals(
                                                        List.of(
                                                                new ChemicalPoolLogic.FluidCredit(
                                                                        0,
                                                                        "cvera:juice/cvera/dewberry_punch",
                                                                        250))),
                                "Punch yield");
                    }
                }
            }
        }
        test(expected.equals(actual), "Reactions " + actual + ", expected " + expected);
        com.mojang.logging.LogUtils.getLogger().info("CVERA REACTIONS OK {}", actual);
        return actual.size();
    }

    private static void breedingPages() {
        var pages = RecipePages.active();
        var water = new Fluid("minecraft:water", 1000);
        var spirit = Catalogs.active().brews().get("cvera:wine/sorghum_spirit");
        for (String path : List.of("barrel", "iron_barrel")) {
            for (String grade : spirit.grades()) {
                var matching =
                        pages.stream()
                                .filter(
                                        page ->
                                                page.machine().equals(path)
                                                        && page.key().startsWith("brew/")
                                                        && page.fills().isEmpty()
                                                        && page.outputs().size() == 1
                                                        && page.outputs().get(0).count() == 4
                                                        && page.outputs()
                                                                .get(0)
                                                                .ids()
                                                                .equals(
                                                                        List.of(
                                                                                Catalogs.active()
                                                                                        .vintageItem(
                                                                                                grade))))
                                .toList();
                test(
                        matching.size() == 2
                                && !matching.get(0).key().equals(matching.get(1).key()),
                        "Missing or duplicate mash page " + path + " " + grade);
                var grains = new TreeSet<String>();
                for (var page : matching) {
                    test(
                            page.inputs().size() == 2
                                    && page.drains().equals(List.of(water))
                                    && page.inputs().get(0).slot() == 3
                                    && page.inputs().get(0).count() == 4
                                    && page.inputs()
                                            .get(0)
                                            .ids()
                                            .equals(List.of("minecraft:glass_bottle")),
                            "Mash viewer water or slots");
                    var grain = page.inputs().get(1);
                    test(grain.ids().size() == 1, "Mixed mash choices");
                    grains.add(grain.ids().get(0) + "@" + grain.count());
                }
                test(
                        grains.equals(Set.of("cvera:sorghum@4", "cvera:brewing_sorghum@3")),
                        "Incorrect mash grain amounts " + grains);
            }
        }
        test(
                pages.stream()
                        .anyMatch(
                                p ->
                                        p.machine().equals("juicer")
                                                && p.inputs().size() == 1
                                                && p.inputs()
                                                        .get(0)
                                                        .ids()
                                                        .equals(List.of("cvera:juicy_grape"))
                                                && p.inputs().get(0).count() == 1
                                                && p.drains().isEmpty()
                                                && p.fills()
                                                        .equals(
                                                                List.of(
                                                                        new Fluid(
                                                                                "cvera:juice/cvera/grape",
                                                                                250)))),
                "Missing single bunch pressing recipe");
        test(
                pages.stream()
                        .anyMatch(
                                p ->
                                        p.machine().equals("food_processor")
                                                && p.key().equals("mill/flour_sorghum")
                                                && p.outputs().size() == 1
                                                && p.outputs()
                                                        .get(0)
                                                        .ids()
                                                        .equals(List.of("cvera:sorghum_flour"))
                                                && p.outputs().get(0).count() == 2),
                "Milling viewer yield");
        test(
                pages.stream()
                        .anyMatch(
                                p ->
                                        p.machine().equals("porridge_cooker")
                                                && p.key()
                                                        .equals(
                                                                "food/cvera:porridge/pumpkin_millet")
                                                && p.inputs().get(0).count() == 1
                                                && p.drains()
                                                        .equals(
                                                                List.of(
                                                                        new Fluid(
                                                                                "minecraft:water",
                                                                                500)))
                                                && p.fills()
                                                        .equals(
                                                                List.of(
                                                                        new Fluid(
                                                                                "cvera:porridge/pumpkin_millet",
                                                                                500)))),
                "Single-use porridge mix");
        test(
                pages.stream()
                        .noneMatch(
                                p ->
                                        p.machine().equals("juicer")
                                                && p.fills()
                                                        .contains(
                                                                new Fluid(
                                                                        "cvera:juice/cvera/dewberry_punch",
                                                                        250))),
                "No direct punch pressing recipe");
    }

    static void breedingKitchen(ServerLevel level, BlockPos pos) {
        level.removeBlock(pos, false);
        var chamber = machine(level, pos, "organic_chamber");
        var forbidden = new TreeSet<>(FieldVarieties.PRODUCTS);
        for (String crop : FieldVarieties.HYBRIDS) {
            forbidden.add(crop);
            forbidden.add(crop + "_seeds");
        }
        for (String key : forbidden) {
            test(!chamber.put(0, new ItemStack(Content.item(key))).isEmpty(), "Cloned " + key);
        }
        var bag = CropSeedAccess.create("cvera:grape");
        test(!chamber.put(0, bag).isEmpty() && chamber.item(0).isEmpty(), "Cloned lineage bag");
        var floral = WineData.apply(new ItemStack(Content.item("grape")), "floral", "");
        test(!chamber.put(0, floral).isEmpty(), "Cloned flavored grape");
        breedingPages();
        var press = machine(level, pos, "juicer");
        test(
                press.put(
                                0,
                                WineData.apply(
                                        new ItemStack(Content.item("juicy_grape")), "floral", ""))
                        .isEmpty(),
                "Juicy grape admission");
        charge(press, 1280);
        run(level, press, 1, 80);
        test(
                press.item(0).isEmpty()
                        && press.amount(1) == 250
                        && press.fluid(1).equals("cvera:juice/cvera/grape"),
                "Selected grape yield");

        var mill = machine(level, pos, "food_processor");
        mill.mode = 1;
        test(
                mill.put(
                                0,
                                WineData.apply(
                                        new ItemStack(Content.item("flour_sorghum")), "grain", ""))
                        .isEmpty(),
                "Milling admission");
        charge(mill, 2400);
        run(level, mill, 1, 100);
        test(
                mill.item(0).isEmpty()
                        && mill.item(1).getCount() == 2
                        && mill.item(1).is(Content.item("sorghum_flour")),
                "Selected flour yield");
        for (String key :
                List.of(
                        "cvera:brew/brewing_sorghum",
                        "cvera:wine/fruit_beer",
                        "cvera:wine/late_harvest_wine",
                        "cvera:wine/aromatic_beer")) {
            level.removeBlock(pos, false);
            var recipe = Catalogs.active().brews().get(key);
            var barrel = machine(level, pos, "iron_barrel");
            barrel.batches = 4;
            barrel.mode = 2;
            int slot = 0;
            for (var grain : recipe.ingredients()) {
                int amount = 4 * grain.count();
                var extra = barrel.put(slot++, WorkshopPlatform.itemStack(grain.key(), amount + 1));
                test(extra.getCount() == 1, "Barrel limit " + grain.key());
            }
            if (slot == 1) {
                test(
                        !barrel.put(1, new ItemStack(Content.item("sorghum"))).isEmpty(),
                        "Mixed brewing grain accepted");
            }
            test(barrel.fill(0, "minecraft:water", 4000, false) == 4000, "Barrel water " + key);
            test(
                    barrel.put(3, new ItemStack(Items.GLASS_BOTTLE, 16)).isEmpty(),
                    "Barrel bottles " + key);
            for (int grade = 0; grade < 3; grade++) {
                run(level, barrel, 1 + 4500 * grade, 4500);
                test(
                        barrel.tanks.length == 1
                                && barrel.amount(0) == 0
                                && barrel.item(0).isEmpty()
                                && barrel.item(1).isEmpty()
                                && barrel.item(3).isEmpty()
                                && (grade < 2
                                        ? barrel.batch.sealed()
                                                && barrel.batch.grade() == grade + 1
                                                && barrel.item(5).isEmpty()
                                        : !barrel.batch.busy()
                                                && barrel.item(5).getCount() == 16
                                                && MachineAutomation.id(barrel.item(5))
                                                        .equals(
                                                                Catalogs.active()
                                                                        .vintageItem(
                                                                                recipe.grades()
                                                                                        .get(
                                                                                                grade)))),
                        "Bred harvest fermentation " + key + " grade " + grade);
            }
        }
        level.removeBlock(pos, false);
        cellarLines(level, pos);
        com.mojang.logging.LogUtils.getLogger()
                .info(
                        "CVERA BREEDING KITCHEN OK chamber, press, mill, four barrel recipes at all three grades, recipe pages and 24 rejected samples");
    }

    private static void cellarLines(ServerLevel level, BlockPos pos) {
        var data = Catalogs.active();
        var glass = new ItemStack(Items.GLASS_BOTTLE, 4);
        String water = "minecraft:water";
        var barrel = machine(level, pos, "barrel");
        test(
                barrel.put(0, new ItemStack(Content.item("grape"), 4)).isEmpty()
                        && barrel.fill(0, water, 1000, false) == 1000,
                "Prime barrel");
        test(barrel.put(3, new ItemStack(Items.GLASS_BOTTLE, 3)).isEmpty(), "Three empty bottles");
        run(level, barrel, 1, 2);
        test(
                !barrel.batch.busy() && barrel.amount(0) == 1000 && barrel.item(0).getCount() == 4,
                "Sealed without bottles");
        barrel.put(3, new ItemStack(Items.GLASS_BOTTLE));
        run(level, barrel, 3, 5999);
        test(
                barrel.batch.sealed() && barrel.batch.grade() == 0 && barrel.item(3).isEmpty(),
                "Fresh sealed batch");
        barrel.batch.open();
        barrel.batch.open();
        test(
                !barrel.batch.busy()
                        && barrel.amount(0) == 0
                        && barrel.item(0).isEmpty()
                        && barrel.item(5).is(Items.GLASS_BOTTLE)
                        && barrel.extract(5, 64, false).getCount() == 4,
                "Interrupted batch must return only its four bottles once");
        barrel.mode = 2;
        int clock = 7000;
        for (int round = 1; round <= 3; round++) {
            var fruit = WineData.apply(new ItemStack(Content.item("grape"), 4), "honey_sweet", "");
            test(
                    barrel.put(0, fruit).isEmpty()
                            && barrel.put(3, glass.copy()).isEmpty()
                            && barrel.put(
                                            4,
                                            WorkshopPlatform.itemStack(
                                                    "cvera:toasted_oak_chips", 1))
                                    .isEmpty()
                            && barrel.fill(0, water, 1000, false) == 1000,
                    "Start flavored batch " + round);
            run(level, barrel, clock, 4100);
            clock += 4100;
            barrel.loadMachine(barrel.saveMachine(barrel::encode), barrel::decode);
            test(
                    !barrel.isolated() && barrel.batch.sealed() && barrel.progress() == 4100,
                    "Lost flavored batch");
            run(level, barrel, clock, round * 6000 - 4100);
            clock += round * 6000 - 4100;
            if (round < 3) {
                test(
                        barrel.item(5).isEmpty() && barrel.batch.grade() == round,
                        "Auto-opened early");
                barrel.batch.open();
            }
            var bottle = barrel.extract(5, 64, false);
            var expected = data.brews().get("cvera:wine/red_wine").grades().get(round - 1);
            test(
                    bottle.getCount() == 4
                            && MachineAutomation.id(bottle).equals(data.vintageItem(expected))
                            && WineData.flavor(bottle).equals("honey_sweet")
                            && WineData.wood(bottle).equals(round == 1 ? "" : "oak")
                            && barrel.item(4).isEmpty()
                            && !barrel.batch.busy(),
                    "Wrong bottled grade, flavor or wood " + round);
        }
        for (String fruit : List.of("tart", "fresh")) {
            for (String hop : List.of("citrus", "peach")) {
                barrel.mode = 0;
                test(
                        barrel.put(
                                                0,
                                                WineData.apply(
                                                        new ItemStack(Content.item("dewberry"), 2),
                                                        fruit,
                                                        ""))
                                        .isEmpty()
                                && barrel.put(1, new ItemStack(Items.WHEAT, 3)).isEmpty()
                                && barrel.put(
                                                2,
                                                WineData.apply(
                                                        new ItemStack(Content.item("golden_hops")),
                                                        hop,
                                                        ""))
                                        .isEmpty()
                                && barrel.put(3, glass.copy()).isEmpty()
                                && barrel.put(4, new ItemStack(Items.ICE)).isEmpty()
                                && barrel.fill(0, water, 1000, false) == 1000,
                        "Co-fermentation inputs");
                run(level, barrel, clock, 6000);
                clock += 6000;
                var result = barrel.extract(5, 64, false);
                var expected =
                        switch (fruit + "_" + hop) {
                            case "tart_citrus" -> "green_citrus";
                            case "tart_peach" -> "green_peach";
                            case "fresh_citrus" -> "orange";
                            default -> "honey_peach";
                        };
                test(
                        result.getCount() == 4
                                && MachineAutomation.id(result)
                                        .equals("cvera:bottle/wine/dewberry_ale/young")
                                && WineData.flavor(result).equals(expected)
                                && WineData.wood(result).equals("cold"),
                        "Cold co-fermentation " + expected);
            }
        }
        // A two-ingredient fruit beer is a subset of the ale. Wait for the last hopper.
        barrel.filter = "cvera:wine/dewberry_ale";
        test(
                barrel.put(0, new ItemStack(Items.WHEAT, 3)).isEmpty()
                        && barrel.put(1, new ItemStack(Content.item("golden_hops"))).isEmpty()
                        && barrel.put(3, glass.copy()).isEmpty()
                        && barrel.fill(0, water, 1000, false) == 1000,
                "Load locked barrel");
        run(level, barrel, clock++, 1);
        test(
                !barrel.batch.busy()
                        && barrel.amount(0) == 1000
                        && barrel.put(2, new ItemStack(Content.item("dewberry"), 2)).isEmpty(),
                "Recipe lock sealed a different beer");
        run(level, barrel, clock, 6000);
        clock += 6000;
        var ale = barrel.extract(5, 64, false);
        test(
                ale.getCount() == 4
                        && MachineAutomation.id(ale).equals("cvera:bottle/wine/dewberry_ale/young"),
                "Locked ale");
        barrel.filter = "";
        barrel.mode = 2;
        var vintages = new java.util.ArrayList<ItemStack>();
        for (String crop : List.of("grape", "corn", "corn")) {
            String id = "cvera:" + crop;
            int branch = vintages.size() == 2 ? 2 : 1;
            String product = FieldVarieties.product(id, branch, false, id);
            String flavor = FieldVarieties.flavor(id, branch);
            var picked = WineData.apply(WorkshopPlatform.itemStack(product, 4), flavor, "");
            test(
                    barrel.put(0, picked).isEmpty()
                            && barrel.put(3, glass.copy()).isEmpty()
                            && barrel.put(
                                            4,
                                            WorkshopPlatform.itemStack(
                                                    "cvera:toasted_oak_chips", 1))
                                    .isEmpty()
                            && barrel.fill(0, water, 1000, false) == 1000,
                    "Selected harvest rejected " + product);
            run(level, barrel, clock, 18000);
            clock += 18000;
            var vintage = barrel.extract(5, 64, false);
            String path = crop.equals("corn") ? "mash/corn_whiskey" : "wine/red_wine";
            test(
                    vintage.getCount() == 4
                            && MachineAutomation.id(vintage)
                                    .equals("cvera:bottle/" + path + "/reserve")
                            && WineData.flavor(vintage).equals(flavor)
                            && WineData.wood(vintage).equals("oak"),
                    "Selected harvest lost " + product);
            vintages.add(vintage);
        }
        level.removeBlock(pos, false);
        var still = machine(level, pos, "distiller");
        test(still.tanks.length == 0, "Distiller still exposes fluids");
        for (var vintage : vintages) {
            String flavor = WineData.flavor(vintage);
            var target =
                    data.stills()
                            .get(MachineAutomation.id(vintage).replace("cvera:bottle/", "cvera:"));
            test(target != null && still.put(0, vintage).isEmpty(), "Selected vintage refused");
            charge(still, 6400);
            run(level, still, clock, 200);
            clock += 200;
            var product = still.extract(1, 16, false);
            var empty = still.extract(2, 16, false);
            test(
                    product.getCount() == 2
                            && MachineAutomation.id(product)
                                    .equals(data.vintageItem(target.output()))
                            && WineData.flavor(product).equals(flavor)
                            && WineData.wood(product).equals("oak")
                            && empty.is(Items.GLASS_BOTTLE)
                            && empty.getCount() == 2,
                    "Selected vintage lost " + flavor);
        }
        for (var route : data.stills().values()) {
            var id = data.vintageItem(route.input());
            var input = WorkshopPlatform.itemStack(id, 4);
            boolean red = id.contains("/red_wine/");
            if (red) WineData.apply(input, "honey_sweet", id.endsWith("/young") ? "" : "oak");
            test(!input.isEmpty() && still.put(0, input.copy()).isEmpty(), "Distiller input " + id);
            if (red)
                test(
                        !still.put(
                                        0,
                                        WineData.apply(
                                                WorkshopPlatform.itemStack(id, 1), "floral", ""))
                                .isEmpty(),
                        "Mixed flavors " + id);
            charge(still, 6400);
            run(level, still, clock, 200);
            clock += 200;
            var spirit = still.extract(1, 16, false);
            var shells = still.extract(2, 16, false);
            test(
                    still.item(0).isEmpty()
                            && still.feStored() == 0
                            && spirit.getCount() == 2
                            && MachineAutomation.id(spirit).equals(data.vintageItem(route.output()))
                            && WineData.flavor(spirit).equals(WineData.flavor(input))
                            && WineData.wood(spirit).equals(WineData.wood(input))
                            && shells.is(Items.GLASS_BOTTLE)
                            && shells.getCount() == 2,
                    "Distillation " + id);
        }
        level.removeBlock(pos, false);
        industrialLines(level, pos);
        com.mojang.logging.LogUtils.getLogger()
                .info(
                        "CVERA CELLAR OK sealed batches, early opening, locked ale, four cold blends, selected grape and corn, {} distillations, {} rectifier recipes, full tank and blackout, culture={}",
                        data.stills().size(),
                        IndustrialBrewing.PASSES.size(),
                        Catalogs.modules().enabled("ecera"));
    }

    private static void industrialLines(ServerLevel level, BlockPos pos) {
        var brewer = machine(level, pos, "industrial_brewer");
        var medium = IndustrialBrewing.MEDIUM;
        boolean eco = Catalogs.modules().enabled("ecera");
        test(
                Catalogs.active().boosterMb(IndustrialBrewing.BREWER, medium) == (eco ? 50 : 0),
                "Wrong culture dose");
        test(
                brewer.fill(1, "mhera:fertilizer_slurry", 50, true) == 0
                        && brewer.fill(1, medium, 50, true) == (eco ? 50 : 0),
                "Booster gating");
        test(
                !brewer.put(0, new ItemStack(Content.item("late_grape"), 4)).isEmpty(),
                "Rare grapes used as fuel");
        int clock = 1;
        int recipes = 0;
        for (var route : IndustrialBrewing.BATCHES) {
            if (!Catalogs.modules().enabled(route.input().split(":")[0])) continue;
            recipes++;
            for (int pass = 0; pass < (eco ? 2 : 1); pass++) {
                var raw = WorkshopPlatform.itemStack(route.input(), route.count());
                if (route.input().equals("cvera:brewing_sorghum"))
                    WineData.apply(raw, "cellar", "");
                test(
                        !raw.isEmpty()
                                && brewer.put(0, raw).isEmpty()
                                && brewer.fill(0, IndustrialBrewing.WATER, 1000, false) == 1000,
                        "Brewer inputs " + route.input());
                if (eco && pass == 0) test(brewer.fill(1, medium, 49, false) == 49, "Prime 49 mB");
                charge(brewer, 2560);
                run(level, brewer, clock, 100);
                clock += 100;
                test(
                        brewer.progress() == 100 && brewer.feStored() == 1760,
                        "Brewer FE/t " + route.input());
                if (eco && pass == 0) test(brewer.fill(1, medium, 1, false) == 1, "Late booster");
                brewer.loadMachine(brewer.saveMachine(brewer::encode), brewer::decode);
                run(level, brewer, clock, 220);
                clock += 220;
                int volume = pass == 0 ? route.volume() : route.volume() * 6 / 5;
                test(
                        brewer.amount(0) == 0
                                && brewer.item(0).isEmpty()
                                && brewer.feStored() == 0
                                && brewer.fluid(2).equals(route.output())
                                && brewer.amount(2) == volume
                                && brewer.amount(1) == (pass == 0 && eco ? 50 : 0),
                        "Wrong culture yield " + route.input() + " " + pass);
                brewer.drain(2, volume, false);
            }
        }
        test(recipes >= 12, "Missing industrial crops");
        int boostedVolume = eco ? 1200 : 1000;
        int occupied = 16000 - boostedVolume + 1;
        test(
                brewer.tanks[2].fill(IndustrialBrewing.FRUIT, occupied, false) == occupied
                        && brewer.put(0, new ItemStack(Content.item("grape"), 4)).isEmpty()
                        && brewer.fill(0, IndustrialBrewing.WATER, 1000, false) == 1000
                        && (!eco || brewer.fill(1, medium, 50, false) == 50),
                "Prepare full brewer");
        charge(brewer, 800);
        run(level, brewer, clock, 3);
        clock += 3;
        test(
                brewer.progress() == 0
                        && brewer.feStored() == 800
                        && brewer.item(0).getCount() == 4
                        && brewer.amount(0) == 1000
                        && brewer.amount(1) == (eco ? 50 : 0)
                        && brewer.amount(2) == occupied,
                "One millibucket short, brewer still charged");
        brewer.drain(2, 1, false);
        run(level, brewer, clock, 150);
        clock += 150;
        test(
                brewer.progress() == 100
                        && brewer.feStored() == 0
                        && brewer.amount(2) == occupied - 1,
                "Lost progress during blackout");
        charge(brewer, 1760);
        run(level, brewer, clock, 220);
        clock += 220;
        test(
                brewer.amount(2) == 16000
                        && brewer.amount(0) == 0
                        && brewer.amount(1) == 0
                        && brewer.item(0).isEmpty()
                        && brewer.feStored() == 0,
                "Brewer exact capacity");
        level.removeBlock(pos, false);
        var refiner = machine(level, pos, "rectifier");
        test(refiner.fill(0, "cvera:wine/red_wine/young", 250, true) == 0, "Food wine became fuel");
        for (var pass : IndustrialBrewing.PASSES) {
            refiner.mode = pass.mode();
            test(
                    refiner.fill(0, pass.input(), pass.dose(), false) == pass.dose(),
                    "Rectifier input " + pass.id());
            int ticks = 80 * pass.cycles();
            charge(refiner, ticks * 16);
            run(level, refiner, clock, ticks);
            clock += ticks;
            test(
                    refiner.amount(0) == 0
                            && refiner.feStored() == 0
                            && refiner.fluid(1).equals(pass.output())
                            && refiner.amount(1) == pass.volume(),
                    "Rectifier output " + pass.id());
            refiner.drain(1, pass.volume(), false);
        }
        refiner.mode = 1;
        refiner.fill(0, IndustrialBrewing.SPIRIT, 1000, false);
        charge(refiner, 7680);
        run(level, refiner, clock, 480);
        test(refiner.amount(1) == 0 && refiner.feStored() == 7680, "Repeated concentration");
        level.removeBlock(pos, false);
    }

    static void legacyKitchen(ServerLevel server, BlockPos pos) {
        var cooker = machine(server, pos, "porridge_cooker");
        var old = cooker.saveMachine(cooker::encode);
        old.remove("steamSlot");
        var items = com.cultivera.cvera.SaveTags.getCompound(old, "inventory");
        items.put("0", cooker.encode(new ItemStack(Items.WHEAT, 7)));
        items.put("1", cooker.encode(new ItemStack(Items.REDSTONE, 1)));
        items.put("5", cooker.encode(WorkshopPlatform.itemStack("mhera:ejector_upgrade", 2)));
        old.putInt("ITEM", 2);
        cooker.loadMachine(old, cooker::decode);
        for (int n = 0; n < 2; n++) {
            test(
                    !cooker.isolated()
                            && cooker.item(0).getCount() == 7
                            && cooker.item(1).isEmpty()
                            && cooker.item(2).is(Items.REDSTONE)
                            && cooker.item(6).getCount() == 2
                            && cooker.routes.packed(
                                            com.cultivera.cvera.ports.FaceRoutes.Channel.ITEM)
                                    == 2,
                    "legacy cooker slots");
            cooker.loadMachine(cooker.saveMachine(cooker::encode), cooker::decode);
        }
        cooker.inventory.clearContent();
        server.removeBlock(pos, false);
        com.mojang.logging.LogUtils.getLogger()
                .info("CVERA OLD SLOTS OK grain, power, upgrades and routes after two loads");
    }

    /** Tests retained samples, exact water boundaries, mode lock, juicing and casing tags. */
    public static void check(ServerLevel server, BlockPos pos) {
        checkReactions();
        legacyKitchen(server, pos.above(9));
        cropGrowth(server, pos.above(4).south(2));
        var grape = Content.item("grape");
        var crop = ((BlockItem) Content.item("grape_seeds")).getBlock();
        var root = pos.above(4);
        server.setBlockAndUpdate(root.below(), Blocks.FARMLAND.defaultBlockState());
        server.setBlockAndUpdate(root, crop.defaultBlockState().setValue(CropBlock.AGE, 2));
        ((CropBlock) crop)
                .performBonemeal(server, server.getRandom(), root, server.getBlockState(root));
        test(server.getBlockState(root).getValue(CropBlock.AGE) <= 3, "Bone meal bypassed trellis");
        server.setBlockAndUpdate(root.east(), Blocks.OAK_FENCE.defaultBlockState());
        for (int i = 0; i < 4; i++)
            ((CropBlock) crop)
                    .performBonemeal(server, server.getRandom(), root, server.getBlockState(root));
        test(
                server.getBlockState(root).getValue(CropBlock.AGE) == 7,
                "Vine did not mature on trellis");
        cropEnergy(server, pos);
        var grow = machine(server, pos, "organic_chamber");
        test(grow.put(0, new ItemStack(grape)).isEmpty(), "Grape sample rejected");
        test(grow.put(1, new ItemStack(Items.DIRT)).isEmpty(), "Retained soil rejected");
        test(
                grow.fill(0, "minecraft:water", 249, true) == 249 && grow.amount(0) == 0,
                "Water simulation mutated tank");
        grow.fill(0, "minecraft:water", 249, false);
        grow.fill(1, "mhera:fertilizer_slurry", 99, false);
        charge(grow, 19200);
        run(server, grow, 1, 4);
        test(grow.progress() == 0 && grow.feStored() == 19200, "Underfilled tank charged FE");
        grow.fill(0, "minecraft:water", 1, false);
        run(server, grow, 5, 150);
        test(grow.amount(0) == 250 && grow.feStored() == 9600, "Invalid partial cultivation");
        grow.fill(1, "mhera:fertilizer_slurry", 1, false);
        run(server, grow, 155, 150);
        test(
                grow.item(2).getCount() == 1
                        && grow.item(2).is(grape)
                        && grow.amount(0) == 0
                        && grow.amount(1) == 100
                        && grow.feStored() == 0,
                "Late booster changed yield");
        grow.fill(0, "minecraft:water", 250, false);
        charge(grow, 57600);
        run(server, grow, 305, 300);
        test(
                grow.item(2).getCount() == 4
                        && grow.item(0).getCount() == 1
                        && grow.item(1).is(Items.DIRT)
                        && grow.amount(0) == 0
                        && grow.amount(1) == 0
                        && grow.feStored() == 0,
                "Boosted cultivation lost resources");
        var press = machine(server, pos.east(), "juicer");
        press.put(0, grow.extract(2, 2, false));
        charge(press, 1280);
        run(server, press, 1, 80);
        test(
                press.item(0).isEmpty()
                        && press.amount(1) == 250
                        && press.fluid(1).equals("cvera:juice/cvera/grape")
                        && press.feStored() == 0,
                "Incorrect grape pressing");
        var shaper = machine(server, pos.south(), "can_shaper");
        test(
                shaper.put(0, WorkshopPlatform.itemStack("mhera:tin_casing", 1)).isEmpty(),
                "Tin casing not in tag");
        charge(shaper, 1280);
        run(server, shaper, 1, 80);
        test(
                shaper.item(1).is(Content.item("empty_can")) && shaper.item(1).getCount() == 1,
                "Shaper output mismatch");
        com.mojang.logging.LogUtils.getLogger()
                .info(
                        "CVERA FARM OK water 249/250, booster 99/100, FE 19200/57600, juice 250 mB, shaper 1 can");
    }

    private static void cropEnergy(ServerLevel server, BlockPos pos) {
        var rates =
                java.util.Map.of(
                        Items.BEETROOT,
                        672,
                        Items.CARROT,
                        672,
                        Items.POTATO,
                        672,
                        Items.BEETROOT_SEEDS,
                        336,
                        Items.MELON_SEEDS,
                        336,
                        Items.PUMPKIN_SEEDS,
                        336,
                        Items.MELON_SLICE,
                        336,
                        Items.PUMPKIN,
                        1344);
        for (var entry : rates.entrySet()) {
            for (int count : new int[] {1, 3}) {
                var node = machine(server, pos, "organic_chamber");
                var sample = entry.getKey();
                test(node.put(0, new ItemStack(sample)).isEmpty(), "Rejected " + sample);
                test(node.put(1, new ItemStack(Items.DIRT)).isEmpty(), "Missing dirt");
                node.fill(0, "minecraft:water", 250, false);
                if (count == 3) node.fill(1, "mhera:fertilizer_slurry", 100, false);
                for (int i = 1; i <= 300; i++) {
                    charge(node, entry.getValue() * count);
                    node.advance(server, i);
                    test(node.feStored() == 0, "Incorrect cost for " + sample + " x" + count);
                }
                test(
                        node.item(0).is(sample)
                                && node.item(2).is(sample)
                                && node.item(2).getCount() == count
                                && node.amount(0) == 0
                                && node.amount(1) == 0,
                        "Incorrect yield for " + sample);
                server.removeBlock(pos, false);
            }
        }
        com.mojang.logging.LogUtils.getLogger()
                .info("CVERA CROP FE OK 8 samples, normal and boosted");
    }

    private static void cropGrowth(ServerLevel server, BlockPos root) {
        var corn = ((BlockItem) Content.item("corn_kernels")).getBlock();
        var start = corn.defaultBlockState().setValue(CropBlock.AGE, 3);
        var top = root.above();
        server.setBlockAndUpdate(root.below(), Blocks.FARMLAND.defaultBlockState());
        server.setBlockAndUpdate(root, start);
        try (var probe = new CropGrowthProbe(server, root)) {
            test(server.getRawBrightness(root, 0) >= 9, "Dark crop growth fixture");
            start.randomTick(server, root, RandomSource.create(320L));
            test(
                    probe.pre == 1 && probe.post == 0 && server.getBlockState(root) == start,
                    "Denied crop growth changed the root or fired a post event");
            probe.allow = true;
            server.setBlockAndUpdate(top, Blocks.STONE.defaultBlockState());
            start.randomTick(server, root, RandomSource.create(0L));
            test(
                    probe.pre == 1 && probe.post == 0 && server.getBlockState(top).is(Blocks.STONE),
                    "Forced growth bypassed an obstructed upper segment");
            server.removeBlock(top, false);
            start.randomTick(server, root, RandomSource.create(0L));
            var upper = server.getBlockState(top);
            test(
                    probe.pre == 2
                            && probe.post == 1
                            && probe.previous == start
                            && server.getBlockState(root).getValue(CropBlock.AGE) == 4
                            && upper.is(corn)
                            && upper.getValue(CropBlock.AGE) == 4,
                    "Forced growth did not mature both segments in one event pair");
            upper.randomTick(server, top, RandomSource.create(320L));
            test(
                    probe.pre == 2 && probe.post == 1 && server.getBlockState(top) == upper,
                    "Upper segment tick grew the crop twice");
        } finally {
            server.removeBlock(root, false);
            server.removeBlock(top, false);
            server.removeBlock(root.below(), false);
        }
    }

    /** Samples real vanilla chest loot tables to confirm active cans drop without breaking loot. */
    public static void chestLoot(ServerLevel server, BlockPos pos, Player player) {
        var active = Catalogs.server().cans().keySet();
        var chest = pos.east(2).above(2);
        server.setBlockAndUpdate(chest, Blocks.CHEST.defaultBlockState());
        try {
            var targets =
                    new java.util.ArrayList<>(
                            List.of(
                                    "village/village_plains_house",
                                    "village/village_butcher",
                                    "shipwreck_supply",
                                    "abandoned_mineshaft",
                                    "simple_dungeon",
                                    "end_city_treasure",
                                    "jungle_temple_dispenser"));
            String mc = Catalogs.modules().minecraftVersion();
            if (!mc.equals("1.19.2") && !mc.equals("1.20.1")) {
                targets.add("trial_chambers/supply");
            }
            Set<String> seenCans = new TreeSet<>();
            int totalCans = 0;
            var source = server.getServer().createCommandSourceStack().withSuppressedOutput();
            for (String path : targets) {
                int cans = 0;
                int other = 0;
                for (int sample = 1; sample <= 64; sample++) {
                    String cmd =
                            String.format(
                                    Locale.ROOT,
                                    "data merge block %d %d %d {Items:[],LootTable:\"minecraft:chests/%s\",LootTableSeed:%dL}",
                                    chest.getX(),
                                    chest.getY(),
                                    chest.getZ(),
                                    path,
                                    sample * 419231L);
                    server.getServer().getCommands().performPrefixedCommand(source, cmd);
                    var menu =
                            ((MenuProvider) server.getBlockEntity(chest))
                                    .createMenu(4, player.getInventory(), player);
                    for (int slot = 0; slot < 27; slot++) {
                        var stack = menu.slots.get(slot).getItem();
                        if (stack.isEmpty()) continue;
                        String id = MachineAutomation.id(stack);
                        if (id.startsWith("cvera:can/")) {
                            test(
                                    active.contains(id) && stack.getCount() <= 16,
                                    "Unexpected can " + id + " in " + path);
                            cans += stack.getCount();
                            seenCans.add(id);
                        } else {
                            other++;
                        }
                    }
                }
                if (path.equals("jungle_temple_dispenser")) {
                    test(cans == 0 && other > 0, "Dispenser should not receive cans");
                } else {
                    test(
                            cans > 0 && other > 0,
                            "Chest loot mismatch for "
                                    + path
                                    + ": cans="
                                    + cans
                                    + " other="
                                    + other);
                    totalCans += cans;
                }
            }
            for (String mod :
                    List.of("farmersdelight", "kaleidoscope_cookery", "kaleidoscope_tavern")) {
                boolean enabled = Catalogs.modules().enabled(mod);
                boolean saw =
                        seenCans.stream().anyMatch(id -> id.startsWith("cvera:can/" + mod + "/"));
                test(
                        saw == enabled,
                        mod + " can presence mismatch: saw=" + saw + " enabled=" + enabled);
            }
            com.mojang.logging.LogUtils.getLogger()
                    .info(
                            "CVERA LOOT OK {} cans across {} distinct types in {} tables",
                            totalCans,
                            seenCans.size(),
                            targets.size() - 1);
        } finally {
            server.removeBlock(chest, false);
        }
    }
}
