package com.cultivera.cvera.food;

/** Per-recipe attribute deltas; grade affects only duration. */
record WineModifiers(double attack, double speed, double motion, double resistance) {
    static WineModifiers forBuff(String key) {
        return switch (key) {
            case "cvera:buff/wheat_beer" -> new WineModifiers(0, .10, 0, 0);
            case "cvera:buff/late_harvest_wine" -> new WineModifiers(1, 0, 0, .08);
            case "cvera:buff/aromatic_beer" -> new WineModifiers(0, .10, .05, 0);
            case "cvera:buff/fruit_beer" -> new WineModifiers(0, .05, .10, 0);
            case "cvera:buff/red_wine" -> new WineModifiers(1, 0, 0, 0);
            case "cvera:buff/dry_cider" -> new WineModifiers(0, .06, .06, 0);
            case "cvera:buff/berry_wine" -> new WineModifiers(0, 0, .10, 0);
            case "cvera:buff/rice_wine" -> new WineModifiers(1, 0, 0, .05);
            case "cvera:buff/sorghum_spirit" -> new WineModifiers(2, 0, 0, 0);
            case "cvera:buff/corn_whiskey" -> new WineModifiers(0, .15, 0, 0);
            case "cvera:buff/brandy" -> new WineModifiers(1, .10, 0, 0);
            case "cvera:buff/tea_rice_wine" -> new WineModifiers(0, .08, 0, .05);
            case "cvera:buff/ice_wine" -> new WineModifiers(1, 0, .08, 0);
            case "cvera:buff/dewberry_wine",
                    "cvera:buff/moon_wine",
                    "cvera:buff/lantern_wine",
                    "cvera:buff/millet_wine" ->
                    new WineModifiers(0, 0, 0, 0);
            case "cvera:buff/sweet_wine", "cvera:buff/dewberry_ale" ->
                    new WineModifiers(0, 0, .08, 0);
            case "cvera:buff/sorghum_rum" -> new WineModifiers(1, 0, .08, 0);
            case "cvera:buff/millet_spirit" -> new WineModifiers(0, 0, 0, .05);
            default -> null;
        };
    }
}
