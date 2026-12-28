package com.cultivera.cvera.cellar;

import java.util.Map;
import java.util.Set;

/** Discrete identities shared by harvested produce, tasting notes and bottles. */
public final class WineFlavor {
    private WineFlavor() {}

    private record Note(String wood, String foods) {}

    private static final Map<String, Note> NOTES =
            Map.ofEntries(
                    Map.entry("floral", new Note("cherry", "fruit")),
                    Map.entry("honey_sweet", new Note("oak", "sweet")),
                    Map.entry("tart", new Note("mangrove", "fish")),
                    Map.entry("fresh", new Note("birch", "vegetable")),
                    Map.entry("night", new Note("warped", "mushroom")),
                    Map.entry("crisp", new Note("spruce", "porridge")),
                    Map.entry("tropical", new Note("jungle", "fruit")),
                    Map.entry("nectar", new Note("jungle", "sweet")),
                    Map.entry("herbal", new Note("spruce", "vegetable")),
                    Map.entry("spicy", new Note("crimson", "meat")),
                    Map.entry("citrus", new Note("mangrove", "meat")),
                    Map.entry("peach", new Note("birch", "bread")),
                    Map.entry("grain", new Note("acacia", "porridge")),
                    Map.entry("cellar", new Note("crimson", "stew")),
                    Map.entry("milky", new Note("oak", "bread")),
                    Map.entry("caramel", new Note("dark_oak", "baked")),
                    Map.entry("molasses", new Note("acacia", "sweet")),
                    Map.entry("rice", new Note("birch", "porridge")),
                    Map.entry("nutty", new Note("dark_oak", "grain")),
                    Map.entry("green_citrus", new Note("", "fish")),
                    Map.entry("green_peach", new Note("", "bread")),
                    Map.entry("orange", new Note("", "meat")),
                    Map.entry("honey_peach", new Note("", "sweet")));
    private static final Map<String, String> WOODS =
            Map.of(
                    "oak",
                    "bread",
                    "spruce",
                    "fish mushroom",
                    "birch",
                    "vegetable porridge",
                    "jungle",
                    "fruit",
                    "acacia",
                    "meat",
                    "dark_oak",
                    "stew",
                    "mangrove",
                    "fish",
                    "cherry",
                    "sweet",
                    "crimson",
                    "hot",
                    "warped",
                    "mushroom special");
    private static final Set<String> BEERS =
            Set.of("wheat_beer", "aromatic_beer", "fruit_beer", "dewberry_ale");
    private static final Set<String> SPIRITS =
            Set.of("sorghum_spirit", "corn_whiskey", "brandy", "sorghum_rum", "millet_spirit");

    /** Flavor ids, including four co-fermented pale ale variations. */
    public static Set<String> flavors() {
        return NOTES.keySet();
    }

    /** Approved nonempty wood/craft descriptors. */
    public static boolean wood(String key) {
        return key.equals("cold") || WOODS.containsKey(key);
    }

    /** The unique cask partner, or the empty string if this note does not form a blend. */
    public static String match(String flavor) {
        var note = NOTES.get(flavor);
        return note == null ? "" : note.wood();
    }

    /** Compound flavors form only on a fully aged bottle. */
    public static boolean blend(String flavor, String wood, int grade) {
        return grade == 3 && !wood.isEmpty() && wood.equals(match(flavor));
    }

    /** Food families accepted by the ingredient and, from grade two, the wood. */
    public static String pairings(String flavor, String wood, int grade) {
        var note = NOTES.get(flavor);
        if (note == null || wood.equals("cold")) return "";
        var result = new java.util.LinkedHashSet<String>();
        result.add(note.foods());
        if (grade >= 2 && WOODS.containsKey(wood))
            result.addAll(java.util.List.of(WOODS.get(wood).split(" ")));
        return String.join(" ", result);
    }

    /** Alcohol points are independent of quality or cask. */
    public static int alcohol(String recipe) {
        String id = recipe.substring(recipe.lastIndexOf('/') + 1);
        return BEERS.contains(id) ? 1 : SPIRITS.contains(id) ? 3 : 2;
    }

    /** Identify the food in a can by its original recipe ingredient before calling this method. */
    public static String meal(String id) {
        String name = id.substring(Math.max(id.lastIndexOf('/'), id.lastIndexOf(':')) + 1);
        if (id.contains("/porridge/") || name.contains("porridge") || name.equals("cooked_rice"))
            return "porridge grain";
        if (name.contains("cookie")
                || name.contains("cake")
                || name.contains("pie")
                || name.startsWith("honey_")
                || name.startsWith("candied_")) return "sweet bread";
        if (name.contains("mushroom") || name.contains("fungus")) return "mushroom stew";
        if (name.contains("salmon")
                || name.contains("cod")
                || name.contains("kelp")
                || name.contains("fish")
                || name.contains("sushi")) return "fish";
        if (name.contains("stew") || name.contains("soup") || name.contains("broth")) return "stew";
        if (name.contains("chili") || name.contains("pepper") || name.startsWith("spicy_"))
            return "hot";
        if (name.contains("salad")
                || name.contains("carrot")
                || name.contains("beetroot")
                || name.contains("cabbage")
                || name.contains("tomato")
                || name.contains("onion")) return "vegetable";
        if (name.contains("bread")
                || name.contains("noodle")
                || name.contains("pasta")
                || name.equals("mantou")) return "bread grain";
        if (name.equals("chorus_fruit") || name.equals("spider_eye")) return "special";
        if (name.equals("glow_berries")) return "fruit special";
        if (name.contains("apple")
                || name.endsWith("grape")
                || name.endsWith("berries")
                || name.endsWith("berry")
                || name.endsWith("fruit")
                || name.contains("melon")) return "fruit";
        if (name.equals("baked_potato")) return "vegetable baked";
        if (name.equals("popcorn") || name.contains("corn") || name.contains("millet"))
            return "grain baked";
        if (name.equals("cooked_porkchop")) return "meat hot baked";
        if (name.startsWith("cooked_")
                || name.startsWith("roasted_")
                || name.contains("beef")
                || name.contains("steak")
                || name.contains("bacon")) return "meat baked";
        return "";
    }
}
