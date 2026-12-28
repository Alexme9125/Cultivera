package com.cultivera.cvera.agriculture;

import static com.cultivera.cvera.agriculture.FieldVarieties.*;
import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class FieldVarietiesTest {
    @Test
    void namespaceAndSiteDetermineOneFieldChild() {
        assertEquals(
                "cvera:pearl_millet",
                cross("cvera:corn", "cvera:sorghum", "minecraft:clay", false, "", false).child());
        assertEquals(
                "cvera:honey_sorghum",
                cross("cvera:sorghum", "cvera:corn", "minecraft:sandstone", false, "", false)
                        .child());
        assertEquals(
                "trellis",
                cross("cvera:hops", "cvera:grape", "", false, "minecraft:glass", false).hint());
        assertEquals(
                "roof",
                cross("cvera:grape", "cvera:hops", "minecraft:glass", true, "", false).hint());
        assertEquals(
                "cvera:dewberry",
                cross("cvera:hops", "cvera:grape", "", true, "minecraft:oak_leaves", true).child());
        assertEquals(
                "cvera:golden_hops",
                cross("cvera:grape", "cvera:hops", "", true, "minecraft:glass", false).child());
        assertEquals(
                "cvera:flax",
                cross("cvera:flax", "cvera:flax", "minecraft:honey_block", false, "", false)
                        .child());
        assertEquals(
                "cvera:honey_flax",
                cross("cvera:flax", "mhera:flax", "minecraft:honey_block", false, "", false)
                        .child());
        assertEquals(
                "cvera:long_flax",
                cross("cvera:flax", "mhera:flax", "minecraft:hay_block", false, "", false).child());
        assertFalse(
                cross("mhera:flax", "cvera:flax", "minecraft:honey_block", false, "", false)
                        .matched());
        assertFalse(
                cross("cvera:grape", "mhera:shining", "", true, "minecraft:glass", false)
                        .matched());
        assertEquals(
                "cvera:lantern_fruit",
                cross("cvera:grape", "mhera:shining", "minecraft:glass", true, "", false).child());
        assertEquals(
                "cvera:moon_grape",
                cross("cvera:grape", "mhera:shining", "minecraft:amethyst_block", true, "", false)
                        .child());
        assertFalse(
                cross("cvera:grape", "cvera:corn", "minecraft:glass", true, "", false).matched());
    }

    @Test
    void fieldHintsShowOnlyApplicableInputs() {
        assertEquals(
                List.of("minecraft:clay", "minecraft:sandstone"),
                conditions("cvera:sorghum", "cvera:corn"));
        assertEquals(
                List.of("cvera:leaf_canopy", "cvera:glass_canopy"),
                conditions("cvera:grape", "cvera:hops"));
        assertEquals(
                List.of("minecraft:honey_block", "minecraft:hay_block"),
                conditions("cvera:flax", "mhera:flax"));
        assertEquals(
                List.of("minecraft:glass", "minecraft:amethyst_block"),
                conditions("cvera:grape", "mhera:shining"));
        assertTrue(conditions("cvera:grape", "cvera:grape").isEmpty());
        assertTrue(conditions("cvera:flax", "cvera:grape").isEmpty());
        assertTrue(conditions("mhera:flax", "cvera:flax").isEmpty());
    }

    @Test
    void specialHarvestIsStackableAndLatePickingCostsFruit() {
        assertEquals("cvera:grape", product("cvera:grape", 2, false, "cvera:grape"));
        assertEquals("cvera:late_grape", product("cvera:grape", 2, true, "cvera:grape"));
        assertEquals("cvera:juicy_grape", product("cvera:grape", 1, true, "cvera:grape"));
        assertEquals(2, yieldCount("cvera:grape", 2, 1, 3, true));
        assertEquals(3, yieldCount("cvera:grape", 2, 1, 3, false));
        assertEquals(1, yieldCount("cvera:grape", 2, 1, 1, true));
        assertEquals(4, seeds("cvera:flax", 2));
        assertEquals(2, seeds("cvera:flax", 1));
        assertEquals(4, yieldCount("cvera:flax", 1, 1, 3, false));
        assertEquals(4, yieldCount("cvera:hops", 2, 1, 3, false));
        assertEquals(64, yieldCount("cvera:hops", 2, 31, 64, false));
        assertEquals("custom:product", product("cvera:pearl_millet", 1, false, "custom:product"));
    }

    @Test
    void onlyMatchingHarvestProductsCanCarryOneOfTheNineteenNotes() {
        var flavors = new HashSet<String>();
        int count = 0;
        for (String name : Stream.concat(FOUNDERS.stream(), HYBRIDS.stream()).toList()) {
            String id = "cvera:" + name;
            assertEquals("", flavor(id, 0));
            if (name.contains("flax")) {
                assertFalse(flavored(id));
                assertEquals("", flavor(id, 1));
                continue;
            }
            count++;
            assertNotEquals(flavor(id, 1), flavor(id, 2));
            for (int branch : List.of(1, 2)) {
                String note = flavor(id, branch);
                assertTrue(com.cultivera.cvera.cellar.WineFlavor.flavors().contains(note), id);
                flavors.add(note);
                assertTrue(acceptsFlavor(id, note));
                assertTrue(acceptsFlavor(product(id, 1, false, id), note));
                assertTrue(acceptsFlavor(product(id, 2, true, id), note));
            }
        }
        assertEquals(10, count);
        assertEquals(19, flavors.size());
        assertFalse(acceptsFlavor("cvera:grape", "peach"));
        assertFalse(acceptsFlavor("cvera:grape", ""));
        assertFalse(acceptsFlavor("cvera:grape_seeds", "floral"));
        assertFalse(acceptsFlavor("minecraft:apple", "floral"));
        assertTrue(acceptsFlavor("cvera:millet_grain", "nutty"));
    }

    @Test
    void allThirteenFrameProfilesMatchFieldsAndArtwork() throws IOException {
        var roots = Path.of("src/common/src/main/resources/data/cvera/mhera_crops/species");
        var profiles =
                JsonParser.parseString(
                                Files.readString(Path.of("src/datagen/parts/04/fields.json")))
                        .getAsJsonArray();
        var samples = new HashSet<String>();
        Files.readAllLines(Path.of("src/datagen/catalog/samples.csv"))
                .forEach(line -> samples.add(line.split(",")[0]));
        assertEquals(13, profiles.size());
        Set<String> unique = new HashSet<>();
        Set<String> outputs = new HashSet<>();
        for (var row : profiles) {
            var crop = row.getAsJsonObject();
            String id = crop.get("produce").getAsString();
            assertTrue(field(id) && unique.add(id), id);
            var def =
                    JsonParser.parseString(
                                    Files.readString(roots.resolve(id.substring(6) + ".json")))
                            .getAsJsonObject();
            assertFalse(def.get("tier_pool").getAsBoolean());
            var traits = def.get("traits").getAsJsonArray();
            assertEquals(flavored(id) ? 10 : 8, traits.size());
            for (String trait : List.of("mhera:flavor", "mhera:flavor_steps")) {
                assertEquals(
                        flavored(id),
                        traits.contains(new com.google.gson.JsonPrimitive(trait)),
                        id);
            }
            assertTrue(def.get("scan_levels").getAsInt() >= 4);
            var harvest = def.getAsJsonObject("harvest");
            assertEquals(8, harvest.get("gain_step").getAsInt());
            for (int form : List.of(1, 2)) {
                boolean prolific =
                        harvest.has("prolific_form")
                                && form == harvest.get("prolific_form").getAsInt();
                boolean moreSeeds =
                        harvest.has("seed_form") && form == harvest.get("seed_form").getAsInt();
                boolean late =
                        harvest.has("late_form") && form == harvest.get("late_form").getAsInt();
                assertEquals(prolific ? 4 : 3, yieldCount(id, form, 8, 2, false), id);
                assertEquals(moreSeeds ? 4 : 2, seeds(id, form), id);
                assertEquals(late, product(id, form, true, id).equals("cvera:late_grape"));
            }
            assertEquals(
                    id,
                    harvest.getAsJsonArray("outputs")
                            .get(0)
                            .getAsJsonObject()
                            .get("item")
                            .getAsString());
            assertEquals(vine(id + "_crop") ? 4 : 0, harvest.get("regrow_stage").getAsInt());
            if (harvest.has("products")) {
                var products = harvest.getAsJsonArray("products");
                assertEquals(2, products.size());
                for (int f = 1; f <= 2; f++) {
                    String key = products.get(f - 1).getAsString();
                    assertEquals(product(id, f, true, id), key);
                    if (!key.equals(id)) outputs.add(key.substring(6));
                }
            }
            var appearance = def.getAsJsonObject("appearance").getAsJsonArray("textures");
            assertEquals(8, appearance.size());
            for (var art : appearance) {
                var path =
                        Path.of("assets/cvera/textures", art.getAsString().substring(6) + ".png");
                assertTrue(Files.isRegularFile(path), path.toString());
            }
            var seed = crop.get("seed").getAsString();
            if (hybridBlock(id + "_crop")) {
                assertTrue(def.getAsJsonArray("seeds").isEmpty());
                assertFalse(samples.contains(id) || samples.contains(seed));
            } else {
                assertEquals(seed, def.getAsJsonArray("seeds").get(0).getAsString());
                assertTrue(samples.contains(id) && samples.contains(seed));
            }
        }
        assertEquals(Set.copyOf(PRODUCTS), outputs);
        assertTrue(
                Collections.disjoint(samples, PRODUCTS.stream().map(p -> "cvera:" + p).toList()));
        for (String lang : List.of("zh_cn", "en_us")) {
            var keys =
                    JsonParser.parseString(
                                    Files.readString(
                                            Path.of("assets/cvera/lang/" + lang + ".json")))
                            .getAsJsonObject();
            for (String id : Stream.concat(FOUNDERS.stream(), HYBRIDS.stream()).toList())
                for (int form : List.of(1, 2))
                    assertTrue(keys.has("crop.cvera." + id + ".form." + form), id);
            for (String roof : List.of("glass_canopy", "leaf_canopy"))
                assertTrue(keys.has("crop.cvera.condition." + roof));
        }
    }
}
