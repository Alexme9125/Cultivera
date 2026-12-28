package com.cultivera.cvera.food;

import com.cultivera.cvera.GameBindings;
import com.cultivera.cvera.SaveTags;
import com.cultivera.cvera.cellar.WineData;
import com.cultivera.cvera.cellar.WineFlavor;
import com.cultivera.cvera.machine.ProgressProbe;
import com.machinera.mhera.industrial.WorkshopPlatform;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Direct server checks against registered bottle items, shared cooldowns and player state. */
public final class WineChecks {
    private static final String PAIRED = "cvera:brew/paired";
    private static final String COLD = "cvera:brew/cold";
    private static final String CLEAR = "cvera:brew/clear_head";
    private static final String BOOK = "cvera:brew/cellar_book";
    private static final String FLIGHTS = "cvera:brew/flights";

    private WineChecks() {}

    private static void verify(boolean valid, String message) {
        if (!valid) throw new IllegalStateException("Wine cellar: " + message);
    }

    private static ItemStack bottle(String kind, String flavor) {
        var item = WorkshopPlatform.itemStack("cvera:bottle/wine/" + kind + "/reserve", 1);
        verify(!item.isEmpty(), "missing " + kind);
        return WineData.apply(item, flavor, WineFlavor.match(flavor));
    }

    private static void waitForCooldown(Player p) {
        for (int i = 0; i < 100; i++) p.getCooldowns().tick();
    }

    private static void coldAndPunch(ServerLevel level, ServerPlayer p) {
        verify(
                !ProgressProbe.done(p, PAIRED) && !ProgressProbe.done(p, COLD),
                "pairing or cold awarded before tasting");
        verify(!ProgressProbe.done(p, CLEAR), "sober juice awarded clear head");
        var plain = WineData.apply(bottle("dewberry_ale", ""), "", "cold");
        verify(plain.finishUsingItem(level, p).is(Items.GLASS_BOTTLE), "plain cold ale");
        verify(!ProgressProbe.done(p, COLD), "cold without flavor");
        WineSession.clear(p);
        p.removeAllEffects();
        waitForCooldown(p);

        var cold = WineData.apply(bottle("corn_whiskey", "caramel"), "caramel", "cold");
        verify(cold.finishUsingItem(level, p).is(Items.GLASS_BOTTLE), "cold whiskey");
        verify(ProgressProbe.done(p, COLD), "flavored cold drink not recorded");
        Meals.finished(p, "minecraft:baked_potato");
        verify(
                !ProgressProbe.done(p, PAIRED) && ProgressProbe.count(p, BOOK) == 0,
                "cold bonus substituted for an actual meal pairing");

        verify(WineSession.points(p) == 3, "low-alcohol punch fixture");
        var punch = WorkshopPlatform.itemStack("cvera:bottle/juice/cvera/dewberry_punch", 1);
        verify(punch.finishUsingItem(level, p).is(Items.GLASS_BOTTLE), "low-alcohol punch");
        verify(!ProgressProbe.done(p, CLEAR), "punch below four points");
        var state = SaveTags.getCompound(p.getPersistentData(), "cvera_cellar");
        int accelerated = SaveTags.getInt(state, "pace");
        verify(accelerated == 200, "punch did not accelerate recovery");
        // The beer takes us to exactly four points and resets the recovery rate.
        waitForCooldown(p);
        verify(
                bottle("wheat_beer", "").finishUsingItem(level, p).is(Items.GLASS_BOTTLE)
                        && WineSession.points(p) == 4,
                "clear head boundary");
        // Model a saved player already under the punch effect but without the advancement.
        state = SaveTags.getCompound(p.getPersistentData(), "cvera_cellar");
        int original = SaveTags.getInt(state, "pace");
        state.putInt("pace", accelerated);
        var repeat = WorkshopPlatform.itemStack("cvera:bottle/juice/cvera/dewberry_punch", 1);
        verify(repeat.finishUsingItem(level, p).is(Items.GLASS_BOTTLE), "repeat punch");
        verify(!ProgressProbe.done(p, CLEAR), "ineffective repeat punch awarded clear head");
        SaveTags.getCompound(p.getPersistentData(), "cvera_cellar").putInt("pace", original);
        var weaker = WorkshopPlatform.itemStack("cvera:bottle/juice/cvera/dewberry", 1);
        verify(weaker.finishUsingItem(level, p).is(Items.GLASS_BOTTLE), "plain dewberry juice");
        verify(!ProgressProbe.done(p, CLEAR), "plain dewberry juice awarded clear head");
        var effective = WorkshopPlatform.itemStack("cvera:bottle/juice/cvera/dewberry_punch", 1);
        verify(
                effective.finishUsingItem(level, p).is(Items.GLASS_BOTTLE)
                        && ProgressProbe.done(p, CLEAR),
                "effective punch at exactly four points");
        WineSession.clear(p);
        p.removeAllEffects();
        waitForCooldown(p);
    }

    private static void allNotes(ServerLevel level, ServerPlayer p) {
        int blends = 0;
        int paired = 2;
        verify(
                ProgressProbe.count(p, BOOK) == paired,
                "expected floral and caramel before full tasting");
        boolean berry = ProgressProbe.has(p, FLIGHTS, "dewberry");
        boolean hops = ProgressProbe.has(p, FLIGHTS, "golden_hops");
        int field = (berry ? 1 : 0) + (hops ? 1 : 0);
        int ales = 0;
        verify(ProgressProbe.count(p, FLIGHTS) == field, "ale flight credited before drinking");
        for (String flavor : WineFlavor.flavors()) {
            String style =
                    switch (flavor) {
                        case "floral", "honey_sweet" -> "red_wine";
                        case "herbal", "spicy" -> "wheat_beer";
                        case "grain", "cellar" -> "sorghum_spirit";
                        case "milky", "caramel" -> "corn_whiskey";
                        case "tart", "fresh" -> "dewberry_wine";
                        case "citrus", "peach" -> "fruit_beer";
                        case "night", "crisp" -> "moon_wine";
                        case "tropical", "nectar" -> "lantern_wine";
                        case "molasses" -> "sweet_wine";
                        case "rice", "nutty" -> "millet_wine";
                        case "green_citrus", "green_peach", "orange", "honey_peach" ->
                                "dewberry_ale";
                        default -> throw new IllegalStateException(flavor);
                    };
            WineSession.clear(p);
            p.removeAllEffects();
            waitForCooldown(p);
            p.getFoodData().setFoodLevel(10);
            p.getFoodData().setSaturation(0);
            p.setHealth(8);
            var sample = bottle(style, flavor);
            var tooltip = new java.util.ArrayList<net.minecraft.network.chat.Component>();
            ((Serving) sample.getItem()).describe(sample, tooltip);
            verify(tooltip.size() >= 5, "incomplete tooltip " + flavor);
            String wood = WineFlavor.match(flavor);
            boolean blend = !wood.isEmpty();
            if (blend) blends++;
            boolean known = blend && ProgressProbe.has(p, BOOK, flavor);
            if (!blend) verify(!ProgressProbe.has(p, FLIGHTS, flavor), "early flight " + flavor);
            verify(
                    sample.finishUsingItem(level, p).is(Items.GLASS_BOTTLE),
                    "did not drink " + flavor);
            verify(ProgressProbe.count(p, BOOK) == paired, "unpaired blend credited " + flavor);
            if (!blend) {
                ales++;
                verify(ProgressProbe.has(p, FLIGHTS, flavor), "missing ale flight " + flavor);
            }
            verify(
                    ProgressProbe.count(p, FLIGHTS) == field + ales,
                    "unexpected flight progress after " + flavor);
            var record = SaveTags.getCompound(p.getPersistentData(), "cvera_cellar_book");
            verify(SaveTags.getInt(record, flavor) == (blend ? 3 : 1), "journal " + flavor);
            var sip =
                    SaveTags.getCompound(
                            SaveTags.getCompound(p.getPersistentData(), "cvera_cellar"), "sip");
            verify(
                    SaveTags.getBoolean(sip, "blend") == blend
                            && !SaveTags.getBoolean(sip, "paired"),
                    "tier " + flavor);
            String meal =
                    switch (WineFlavor.pairings(flavor, wood, 3).split(" ")[0]) {
                        case "fruit" -> "apple";
                        case "sweet" -> "cookie";
                        case "vegetable" -> "carrot";
                        case "fish" -> "cooked_cod";
                        case "mushroom" -> "mushroom_stew";
                        case "stew" -> "rabbit_stew";
                        case "bread", "grain" -> "bread";
                        case "meat" -> "cooked_beef";
                        case "baked" -> "baked_potato";
                        case "porridge" -> "corn_porridge";
                        default -> throw new IllegalStateException(flavor);
                    };
            Meals.finished(
                    p,
                    meal.equals("corn_porridge")
                            ? "cvera:bowl/corn_porridge"
                            : "minecraft:" + meal);
            verify(SaveTags.getBoolean(sip, "paired"), "no pairing " + flavor);
            if (blend) {
                if (!known) paired++;
                verify(ProgressProbe.has(p, BOOK, flavor), "missing paired blend " + flavor);
            }
            verify(ProgressProbe.count(p, BOOK) == paired, "wrong pairing count " + flavor);
            verify(
                    ProgressProbe.done(p, BOOK) == (paired == 19),
                    "cellar book completion boundary " + paired);
            WineSession.tick(p);
            switch (flavor) {
                case "night" -> verify(p.hasEffect(MobEffects.NIGHT_VISION), "night vision");
                case "honey_sweet" -> verify(p.getAbsorptionAmount() >= 4, "absorption");
                case "milky" ->
                        verify(
                                p.getFoodData().getFoodLevel() == 12
                                        && p.getFoodData().getSaturationLevel() == 3,
                                "saturation");
                case "tart" -> verify(p.hasEffect(MobEffects.WATER_BREATHING), "water breathing");
                case "tropical" -> verify(p.getEffect(WineNative.JUMP).getAmplifier() == 1, "jump");
                case "grain", "peach" -> verify(MealPlatform.indicator(p, false) >= 4, "mining");
                case "herbal" -> {
                    p.addEffect(
                            new net.minecraft.world.effect.MobEffectInstance(
                                    MobEffects.WEAKNESS, 200));
                    WineSession.tick(p);
                    verify(
                            p.getEffect(MobEffects.WEAKNESS).getDuration() == 100,
                            "herbal resistance");
                }
            }
        }
        verify(blends == 19, "blend coverage");
        verify(paired == 19 && ProgressProbe.done(p, BOOK), "cellar book incomplete");
        verify(
                ales == 4 && ProgressProbe.count(p, FLIGHTS) == field + 4,
                "four individual ale flavors");
        verify(
                ProgressProbe.has(p, FLIGHTS, "dewberry") == berry
                        && ProgressProbe.has(p, FLIGHTS, "golden_hops") == hops,
                "drinking changed field criteria");
        verify(ProgressProbe.done(p, FLIGHTS) == (field == 2), "six-part flight completion");
        LogUtils.getLogger()
                .info(
                        "CVERA WINE PROGRESS OK 19 paired blends, 4 ale flavors, {} field criteria, cold and clear head",
                        field);
        LogUtils.getLogger()
                .info(
                        "CVERA FLAVORS OK {} cask blends and four co-ferments, drinking, pairing, journal and tooltips",
                        blends);
    }

    /** Use a disposable test player and leave it sober. */
    public static void run(ServerLevel level, Player player) {
        ServerPlayer p = (ServerPlayer) player;
        boolean creative = p.getAbilities().instabuild;
        float health = p.getHealth();
        var hunger = p.getFoodData();
        int food = hunger.getFoodLevel();
        float saturation = hunger.getSaturationLevel();
        try {
            p.getAbilities().instabuild = false;
            WineSession.clear(p);
            p.removeAllEffects();
            coldAndPunch(level, p);
            p.setHealth(8);
            var sample = bottle("red_wine", "floral");
            verify(
                    WineData.clean(sample)
                            && WineData.flavor(sample).equals("floral")
                            && WineData.wood(sample).equals("cherry"),
                    "bottle stamp");
            verify(sample.finishUsingItem(level, p).is(Items.GLASS_BOTTLE), "bottle return");
            verify(WineSession.points(p) == 2 && p.getHealth() == 10, "floral drink and clock");
            verify(
                    SaveTags.getInt(
                                    SaveTags.getCompound(
                                            p.getPersistentData(), "cvera_cellar_book"),
                                    "floral")
                            == 3,
                    "discovery");
            verify(GameBindings.cooling(p, bottle("sorghum_spirit", "grain")), "shared cooldown");
            Meals.finished(p, "minecraft:cooked_cod");
            verify(
                    !ProgressProbe.done(p, PAIRED) && ProgressProbe.count(p, BOOK) == 0,
                    "uncoupled bottle or unrelated meal counted");
            Meals.finished(p, "minecraft:apple");
            verify(
                    ProgressProbe.done(p, PAIRED) && ProgressProbe.has(p, BOOK, "floral"),
                    "matching meal after drinking");
            Meals.finished(p, "minecraft:cookie");
            verify(ProgressProbe.count(p, BOOK) == 1, "duplicate pairing credit");
            verify(p.getHealth() == 12, "pairing difference must be credited only once");
            for (int n = 0; n < 120; n++) WineSession.tick(p);
            verify(p.getHealth() == 14, "two delayed floral heals");
            waitForCooldown(p);
            var juice = bottle("corn_whiskey", "caramel");
            Meals.finished(p, "minecraft:baked_potato");
            verify(juice.finishUsingItem(level, p).is(Items.GLASS_BOTTLE), "pre-pair");
            verify(ProgressProbe.has(p, BOOK, "caramel"), "meal before drinking");
            verify(
                    p.getEffect(MobEffects.FIRE_RESISTANCE) != null
                            && p.getEffect(MobEffects.FIRE_RESISTANCE).getDuration() == 480,
                    "toasted caramel 24 s");
            waitForCooldown(p);
            var velocity = p.getAttributeValue(Attributes.MOVEMENT_SPEED);
            bottle("sorghum_spirit", "grain").finishUsingItem(level, p);
            verify(!p.hasEffect(MobEffects.FIRE_RESISTANCE), "previous dose retained");
            verify(
                    WineSession.points(p) == 8
                            && p.getAttributeValue(Attributes.MOVEMENT_SPEED) < velocity,
                    "drunk penalty");
            waitForCooldown(p);
            var rejected = bottle("red_wine", "floral");
            verify(
                    rejected.finishUsingItem(level, p) == rejected && !rejected.isEmpty(),
                    "drunk player consumed another bottle");
            hunger.setFoodLevel(20);
            var punch = WorkshopPlatform.itemStack("cvera:bottle/juice/cvera/dewberry_punch", 1);
            verify(punch.finishUsingItem(level, p).is(Items.GLASS_BOTTLE), "punch while full");
            for (int n = 0; n < 400; n++) WineSession.tick(p);
            verify(
                    WineSession.points(p) == 6 && WineSession.canDrink(p),
                    "punch accelerated recovery");
            verify(
                    Math.abs(p.getAttributeValue(Attributes.MOVEMENT_SPEED) - velocity) < .0001,
                    "no tipsy modifier");
            allNotes(level, p);
            LogUtils.getLogger()
                    .info(
                            "CVERA WINE OK discovery, meal before/after, two delayed heals, caramel, replacement, cooldown, drunk and punch");
        } finally {
            WineSession.clear(p);
            p.removeAllEffects();
            p.getAbilities().instabuild = creative;
            p.setHealth(health);
            hunger.setFoodLevel(food);
            hunger.setSaturation(saturation);
            waitForCooldown(p);
        }
    }
}
