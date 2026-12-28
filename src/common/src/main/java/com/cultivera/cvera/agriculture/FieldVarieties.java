package com.cultivera.cvera.agriculture;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Physical crops and their field-only pollination routes. IDs in a cross include the namespace. */
public final class FieldVarieties {
    /** Seed sources available without breeding, in creative-tab order. */
    public static final List<String> FOUNDERS = List.of("grape", "hops", "flax", "sorghum", "corn");

    /** Obtained only from a pollinated field. The planted block is distinct from its produce. */
    public static final List<String> HYBRIDS =
            List.of(
                    "pearl_millet",
                    "honey_sorghum",
                    "dewberry",
                    "golden_hops",
                    "honey_flax",
                    "long_flax",
                    "lantern_fruit",
                    "moon_grape");

    /** Harvest products whose identity changes a food-processing recipe. */
    public static final List<String> PRODUCTS =
            List.of(
                    "juicy_grape",
                    "late_grape",
                    "aromatic_hops",
                    "waxy_corn",
                    "popping_corn",
                    "flour_sorghum",
                    "brewing_sorghum");

    private static final Set<String> VINES =
            Set.of("grape", "hops", "dewberry", "golden_hops", "lantern_fruit", "moon_grape");
    private static final Set<String> TALL =
            Set.of("corn", "sorghum", "honey_sorghum", "pearl_millet");

    private static final Map<String, List<String>> FLAVORS =
            Map.of(
                    "cvera:grape", List.of("floral", "honey_sweet"),
                    "cvera:hops", List.of("herbal", "spicy"),
                    "cvera:sorghum", List.of("grain", "cellar"),
                    "cvera:corn", List.of("milky", "caramel"),
                    "cvera:dewberry", List.of("tart", "fresh"),
                    "cvera:golden_hops", List.of("citrus", "peach"),
                    "cvera:moon_grape", List.of("night", "crisp"),
                    "cvera:lantern_fruit", List.of("tropical", "nectar"),
                    "cvera:honey_sorghum", List.of("molasses", "caramel"),
                    "cvera:pearl_millet", List.of("rice", "nutty"));

    /** Only these ten field species carry a fifth independently inherited trait. */
    public static boolean flavored(String speciesId) {
        return speciesId != null && FLAVORS.containsKey(speciesId);
    }

    /** Return the flavor on a particular branch. Unselected crops retain a plain stack. */
    public static String flavor(String speciesId, int branch) {
        if (!flavored(speciesId) || branch < 1 || branch > 2) return "";
        return FLAVORS.get(speciesId).get(branch - 1);
    }

    /** The form and the harvesting date may change the product without changing its species. */
    static String sourceSpecies(String itemId) {
        if (itemId == null) return "";
        return switch (itemId) {
            case "cvera:juicy_grape", "cvera:late_grape" -> "cvera:grape";
            case "cvera:aromatic_hops" -> "cvera:hops";
            case "cvera:waxy_corn", "cvera:popping_corn" -> "cvera:corn";
            case "cvera:flour_sorghum", "cvera:brewing_sorghum" -> "cvera:sorghum";
            case "cvera:millet_grain" -> "cvera:pearl_millet";
            default -> flavored(itemId) ? itemId : "";
        };
    }

    /** True only for a recognized, nonempty flavor carried by this harvest product. */
    public static boolean acceptsFlavor(String itemId, String flavor) {
        var choices = FLAVORS.get(sourceSpecies(itemId));
        return flavor != null && choices != null && choices.contains(flavor);
    }

    private FieldVarieties() {}

    private static String path(String block) {
        if (!block.startsWith("cvera:") || !block.endsWith("_crop")) return "";
        return block.substring(6, block.length() - 5);
    }

    /** Whether the physical block bears fruit again without replanting. */
    public static boolean vine(String block) {
        return VINES.contains(path(block));
    }

    /** Whether the physical crop has an upper segment. */
    public static boolean tall(String block) {
        return TALL.contains(path(block));
    }

    /** Hybrid plants have no independent source of plain seeds. */
    public static boolean hybridBlock(String block) {
        return HYBRIDS.contains(path(block));
    }

    /** Species this module can plant from a Machinera seed bag. */
    public static boolean field(String id) {
        return id != null
                && id.startsWith("cvera:")
                && (FOUNDERS.contains(id.substring(6)) || HYBRIDS.contains(id.substring(6)));
    }

    /** The first applicable hint does not disclose an undiscovered target. */
    public record Route(String child, String condition, String hint) {
        /** True for both same-species pollination and a new species. */
        public boolean matched() {
            return !child.isEmpty();
        }
    }

    private static Route failure(String hint) {
        return new Route("", "", hint);
    }

    private static Route target(String name, String condition) {
        return new Route("cvera:" + name, condition, "");
    }

    private static final String LEAVES = "cvera:leaf_canopy";
    private static final String GLASS = "cvera:glass_canopy";
    private static final List<Route> CANOPIES =
            List.of(target("dewberry", LEAVES), target("golden_hops", GLASS));
    private static final List<Route> GRAIN =
            List.of(
                    target("pearl_millet", "minecraft:clay"),
                    target("honey_sorghum", "minecraft:sandstone"));
    private static final List<Route> FIBER =
            List.of(
                    target("honey_flax", "minecraft:honey_block"),
                    target("long_flax", "minecraft:hay_block"));
    private static final List<Route> LIGHT =
            List.of(
                    target("lantern_fruit", "minecraft:glass"),
                    target("moon_grape", "minecraft:amethyst_block"));

    private static List<Route> branches(String mother, String donor) {
        if (!field(mother) || donor == null || mother.equals(donor)) return List.of();
        var pair = Set.of(mother, donor);
        if (pair.containsAll(List.of("cvera:grape", "cvera:hops"))) return CANOPIES;
        if (pair.containsAll(List.of("cvera:corn", "cvera:sorghum"))) return GRAIN;
        if (mother.equals("cvera:flax") && donor.equals("mhera:flax")) return FIBER;
        if (mother.equals("cvera:grape") && donor.equals("mhera:shining")) return LIGHT;
        return List.of();
    }

    /** The analyzer shares the pollination table but never discloses an unknown target. */
    public static List<String> conditions(String mother, String donor) {
        return branches(mother, donor).stream().map(Route::condition).toList();
    }

    /**
     * Only the mother's site is inspected. Field pairs are reciprocal. Frame pollen must come from
     * the specified industrial species. A missing roof is not soil.
     */
    public static Route cross(
            String mother, String donor, String soil, boolean fence, String roof, boolean leaves) {
        if (!field(mother)) return failure("pair");
        if (mother.equals(donor)) return new Route(mother, "", "");
        var choices = branches(mother, donor);
        if (choices.isEmpty()) return failure("pair");
        boolean canopy = choices.equals(CANOPIES);
        String condition = soil;
        if (canopy) {
            if (!fence) return failure("trellis");
            condition = leaves ? LEAVES : "minecraft:glass".equals(roof) ? GLASS : "";
        }
        for (var branch : choices) if (branch.condition().equals(condition)) return branch;
        return failure(canopy ? "roof" : "soil");
    }

    /** Convert the selected form to a stackable product only when a recipe needs it. */
    public static String product(String id, int form, boolean late, String ordinary) {
        if (form != 1 && form != 2) return ordinary;
        return switch (id) {
            case "cvera:grape" ->
                    form == 1 ? "cvera:juicy_grape" : late ? "cvera:late_grape" : ordinary;
            case "cvera:hops" -> form == 1 ? "cvera:aromatic_hops" : ordinary;
            case "cvera:corn" -> form == 1 ? "cvera:waxy_corn" : "cvera:popping_corn";
            case "cvera:sorghum" -> form == 1 ? "cvera:flour_sorghum" : "cvera:brewing_sorghum";
            default -> ordinary;
        };
    }

    /** A late crop trades some fruit for the later picking date. Gain increases normal yield. */
    public static int yieldCount(String id, int form, int gain, int ordinary, boolean late) {
        int quantity = ordinary + Math.min(31, Math.max(0, gain)) / 8;
        if (id.equals("cvera:grape") && form == 2 && late) quantity = Math.max(1, quantity - 1);
        if (form == 1 && (id.equals("cvera:flax") || hybridBlock(id + "_crop"))
                || id.equals("cvera:hops") && form == 2) quantity++;
        return Math.min(64, quantity);
    }

    /** Quantity from an eligible, dedicated seed mother. Manual backups always cost one crop. */
    public static int seeds(String id, int form) {
        return form == 2 && (id.equals("cvera:flax") || hybridBlock(id + "_crop")) ? 4 : 2;
    }
}
