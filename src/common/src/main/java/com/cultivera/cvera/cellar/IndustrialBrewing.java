package com.cultivera.cvera.cellar;

import java.util.List;

/** Quantities per operation. Only these four ungraded fluids leave a brewery. */
public final class IndustrialBrewing {
    public static final String BREWER = "cvera:industrial_brewer";
    public static final String WATER = "minecraft:water";
    public static final String MEDIUM = "ecera:culture_medium";
    public static final String ETHANOL = "mhera:ethanol";
    public static final String FRUIT = "cvera:industrial_fruit_wine";
    public static final String GRAIN = "cvera:industrial_grain_wine";
    public static final String MOLASSES = "cvera:industrial_molasses_wine";
    public static final String SPIRIT = "cvera:industrial_spirit";
    public static final List<String> FLUIDS = List.of(FRUIT, GRAIN, MOLASSES, SPIRIT);
    public static final List<String> WOOD =
            List.of(
                    "oak",
                    "spruce",
                    "birch",
                    "jungle",
                    "acacia",
                    "dark_oak",
                    "mangrove",
                    "cherry",
                    "crimson",
                    "warped");

    private IndustrialBrewing() {}

    /** Food and fuel share inputs only. A dose can increase this first stage once. */
    public record Batch(String input, int count, String output, int volume) {
        /** Qualified lock key shared by boosted and ordinary variants. */
        public String id() {
            return "cvera:brew_industrial/" + input.replace(':', '/');
        }

        /** Output mB before handling tank limits. */
        public int amount(boolean boosted) {
            return boosted ? volume * 6 / 5 : volume;
        }
    }

    public static final List<Batch> BATCHES =
            List.of(
                    new Batch("minecraft:apple", 4, FRUIT, 750),
                    new Batch("minecraft:sweet_berries", 6, FRUIT, 750),
                    new Batch("cvera:grape", 4, FRUIT, 1000),
                    new Batch("cvera:juicy_grape", 3, FRUIT, 1000),
                    new Batch("minecraft:wheat", 8, GRAIN, 750),
                    new Batch("cvera:corn", 4, GRAIN, 750),
                    new Batch("farmersdelight:rice", 4, GRAIN, 750),
                    new Batch("kaleidoscope_cookery:rice", 4, GRAIN, 750),
                    new Batch("cvera:millet_grain", 4, GRAIN, 1000),
                    new Batch("cvera:sorghum", 4, GRAIN, 1000),
                    new Batch("cvera:brewing_sorghum", 3, GRAIN, 1000),
                    new Batch("minecraft:sugar", 8, MOLASSES, 500),
                    new Batch("cvera:honey_sorghum", 8, MOLASSES, 1000),
                    new Batch("cvera:sorghum_syrup", 1, MOLASSES, 1000));

    /** One pass through the rectifier. Concentrate can never be fed back to mode one. */
    public record Pass(String input, int dose, String output, int volume, int cycles) {
        /** Processing mode of this pass. */
        public int mode() {
            return output.equals(SPIRIT) ? 1 : 0;
        }

        /** Stable recipe key, distinct for direct and concentrating passes. */
        public String id() {
            return "cvera:refine/" + mode() + "/" + input.substring(6);
        }
    }

    public static final List<Pass> PASSES =
            List.of(
                    new Pass(FRUIT, 250, ETHANOL, 40, 1),
                    new Pass(GRAIN, 250, ETHANOL, 60, 1),
                    new Pass(MOLASSES, 250, ETHANOL, 80, 1),
                    new Pass(SPIRIT, 125, ETHANOL, 100, 1),
                    new Pass(FRUIT, 1000, SPIRIT, 250, 6),
                    new Pass(GRAIN, 1000, SPIRIT, 375, 6),
                    new Pass(MOLASSES, 1000, SPIRIT, 500, 6));
}
