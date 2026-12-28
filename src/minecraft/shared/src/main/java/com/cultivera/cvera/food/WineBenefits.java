package com.cultivera.cvera.food;

import static com.cultivera.cvera.SaveTags.*;

import com.cultivera.cvera.GameBindings;
import com.machinera.mhera.world.MachineAutomation;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Applies a single bottle. Pairing pays only the additional benefit, never a second serving. */
final class WineBenefits {
    private static final Map<LivingEntity, Integer> HEATED = new WeakHashMap<>();

    private WineBenefits() {}

    private static int lifetime(CompoundTag sip) {
        return getInt(sip, "length") / (getBoolean(sip, "cold") ? 2 : 1);
    }

    private static boolean live(CompoundTag sip) {
        return getInt(sip, "age") < lifetime(sip);
    }

    private static void grant(Player p, CompoundTag s, boolean upgrade) {
        String note = getString(s, "note");
        boolean paired = getBoolean(s, "paired");
        boolean blend = getBoolean(s, "blend");
        int age = getInt(s, "age");
        switch (note) {
            case "floral" -> p.heal(upgrade ? 2 : paired ? 4 : 2);
            case "milky", "rice" -> {
                var food = p.getFoodData();
                if (note.equals("milky") && blend && !upgrade)
                    food.setFoodLevel(Math.min(20, food.getFoodLevel() + 2));
                int bonus =
                        note.equals("milky")
                                ? (upgrade ? 2 : paired ? 3 : 1)
                                : blend && !upgrade ? 2 : 0;
                food.setSaturation(
                        Math.min(food.getFoodLevel(), food.getSaturationLevel() + bonus));
                Meals.sync(p);
            }
            case "honey_sweet" -> {
                int until = blend ? 1800 : lifetime(s);
                if (!upgrade) s.putInt("before", Float.floatToIntBits(p.getAbsorptionAmount()));
                int hp = paired ? 4 : 2;
                s.putInt("shield", hp);
                s.putInt("until", until);
                WineAttrs.absorption(p, hp);
                p.setAbsorptionAmount(p.getAbsorptionAmount() + (upgrade ? 2 : hp));
            }
            default -> {
                int seconds =
                        switch (note) {
                            case "tart" -> paired ? 40 : 20;
                            case "night" -> paired ? 90 : 45;
                            case "tropical" -> 20;
                            case "green_peach", "nectar", "honey_peach" -> paired ? 20 : 10;
                            case "caramel", "orange" -> (paired ? 16 : 8) * (blend ? 3 : 2) / 2;
                            default -> 0;
                        };
                if (seconds == 0) return;
                int duration = seconds * (getBoolean(s, "cold") ? 10 : 20);
                int added = duration - getInt(s, "granted");
                int until = upgrade ? Math.max(age, getInt(s, "until")) + added : duration;
                if (until <= age) return;
                var kind =
                        switch (note) {
                            case "night" -> MobEffects.NIGHT_VISION;
                            case "tart" -> MobEffects.WATER_BREATHING;
                            case "tropical", "green_peach" -> WineNative.JUMP;
                            case "nectar", "honey_peach" -> MobEffects.SLOW_FALLING;
                            default -> MobEffects.FIRE_RESISTANCE;
                        };
                var active = p.getEffect(kind);
                if (active != null && !own(s, active)) return;
                int amp = note.equals("tropical") && paired ? 1 : 0;
                if (active != null) p.removeEffect(kind);
                if (p.addEffect(new MobEffectInstance(kind, until - age, amp, true, false, true))) {
                    s.putInt("until", until);
                    s.putInt("granted", duration);
                    s.putInt("amplifier", amp);
                    if (note.equals("nectar") && blend) s.putInt("safe", until + 300);
                }
            }
        }
    }

    static void start(Player p, CompoundTag s) {
        if (getString(s, "note").equals("herbal")) herbs(p, s, true);
        grant(p, s, false);
    }

    static void pair(Player p, CompoundTag s) {
        grant(p, s, true);
    }

    /** Only remove a timed effect if it still matches this drink's own dose. */
    private static boolean own(CompoundTag s, MobEffectInstance effect) {
        return s.contains("granted")
                && effect.isAmbient()
                && !effect.isVisible()
                && effect.showIcon()
                && effect.getAmplifier() == getInt(s, "amplifier")
                && Math.abs(effect.getDuration() - (getInt(s, "until") - getInt(s, "age"))) <= 2;
    }

    static void end(Player p, CompoundTag s) {
        if (s.contains("shield")) shieldOff(p, s);
        if (!s.contains("granted")) return;
        var kind =
                switch (getString(s, "note")) {
                    case "night" -> MobEffects.NIGHT_VISION;
                    case "tart" -> MobEffects.WATER_BREATHING;
                    case "tropical", "green_peach" -> WineNative.JUMP;
                    case "nectar", "honey_peach" -> MobEffects.SLOW_FALLING;
                    default -> MobEffects.FIRE_RESISTANCE;
                };
        var effect = p.getEffect(kind);
        if (effect != null && own(s, effect)) p.removeEffect(kind);
    }

    private static void shieldOff(Player p, CompoundTag s) {
        float baseline = Float.intBitsToFloat(getInt(s, "before"));
        float current = p.getAbsorptionAmount();
        float extra = Math.min(getInt(s, "shield"), Math.max(0, current - baseline));
        p.setAbsorptionAmount(current - extra);
        WineAttrs.absorption(p, 0);
        s.remove("shield");
    }

    private static void herbs(Player p, CompoundTag s, boolean initial) {
        int n = getBoolean(s, "blend") ? 4 : 2;
        for (int i = 0; i < n; i++) {
            var kind =
                    switch (i) {
                        case 0 -> MobEffects.POISON;
                        case 1 -> MobEffects.HUNGER;
                        case 2 -> MobEffects.WEAKNESS;
                        default -> WineNative.SLOW;
                    };
            var current = p.getEffect(kind);
            int duration = current == null ? 0 : current.getDuration();
            String key = "herb" + i;
            if (!initial && current != null && duration > getInt(s, key) && duration > 1) {
                duration = Math.max(1, duration * (getBoolean(s, "paired") ? 2 : 3) / 4);
                p.removeEffect(kind);
                p.addEffect(
                        new MobEffectInstance(
                                kind,
                                duration,
                                current.getAmplifier(),
                                current.isAmbient(),
                                current.isVisible(),
                                current.showIcon()));
            }
            s.putInt(key, duration);
        }
    }

    private static void sprint(Player p, CompoundTag s, float saving) {
        if (!(p instanceof ServerPlayer server) || p.isCreative() || server.getStats() == null)
            return;
        int sprint = server.getStats().getValue(Stats.CUSTOM, Stats.SPRINT_ONE_CM);
        if (s.contains("sprint")) {
            int cm = sprint - getInt(s, "sprint");
            if (cm > 0 && cm < 10000) p.getFoodData().addExhaustion(-.001f * cm * saving);
        }
        s.putInt("sprint", sprint);
    }

    private static void ration(Player p, CompoundTag s, boolean paired) {
        var food = p.getFoodData();
        int units = food.getFoodLevel() + (int) Math.ceil(food.getSaturationLevel());
        if (s.contains("units") && units == getInt(s, "units") - 1) {
            // FoodData consumes one food or saturation unit per four exhaustion points.
            food.addExhaustion(paired ? -.8f : -.4f);
        }
        s.putInt("units", units);
    }

    private static boolean fieldTool(String id) {
        return id.endsWith("_axe") || id.endsWith("_hoe") || id.endsWith("_shovel");
    }

    static void update(Player p, CompoundTag s, boolean drunk) {
        String buff = getString(s, "buff"), note = getString(s, "note");
        boolean paired = getBoolean(s, "paired"), blend = getBoolean(s, "blend");
        int age = getInt(s, "age"), until = getInt(s, "until");
        boolean base = age < getInt(s, "length"), flavor = live(s);
        int mining = 0;
        double speed = 0, attack = 0, swim = 0, resistance = 0;
        if (base) {
            switch (buff) {
                case "cvera:buff/dewberry_wine" -> swim = .20;
                case "cvera:buff/dewberry_ale" -> swim = .10;
                case "cvera:buff/millet_wine" -> mining = 10;
                case "cvera:buff/millet_spirit" -> mining = 15;
                case "cvera:buff/moon_wine" -> {
                    if (GameBindings.world(p).getMaxLocalRawBrightness(p.blockPosition()) <= 7)
                        mining = 15;
                }
            }
        }
        if (s.contains("shield")) {
            if (age >= until) shieldOff(p, s);
            else if (age == 1 || age % 20 == 0) WineAttrs.absorption(p, getInt(s, "shield"));
        }
        if (blend && age < until) {
            if (note.equals("night") && p.isShiftKeyDown() && p.hasEffect(MobEffects.NIGHT_VISION))
                speed = .25;
            if (note.equals("tart") && p.hasEffect(MobEffects.WATER_BREATHING)) swim += .15;
        }
        if (flavor) {
            switch (note) {
                case "floral" -> {
                    if (blend && (age == 60 || age == 120)) p.heal(1);
                }
                case "fresh" -> {
                    swim += paired ? .3 : .15;
                    if (blend
                            && p.isUnderWater()
                            && age % 4 == 0
                            && p.getAirSupply() < p.getMaxAirSupply())
                        p.setAirSupply(p.getAirSupply() + 1);
                }
                case "crisp" -> {
                    speed = paired ? .15 : .08;
                    if (blend) sprint(p, s, .25f);
                }
                case "herbal" -> herbs(p, s, false);
                case "spicy" -> attack = paired ? .10 : .05;
                case "citrus", "nutty" -> {
                    resistance = paired ? .20 : .10;
                    if (note.equals("nutty") && blend && p.isShiftKeyDown()) resistance += .15;
                }
                case "grain", "peach" -> {
                    mining += paired ? 20 : 10;
                    if (note.equals("peach")
                            && blend
                            && fieldTool(MachineAutomation.id(p.getMainHandItem()))) mining += 10;
                }
                case "green_citrus" -> {
                    if (p.isUnderWater()) mining += paired ? 400 : 100;
                }
                case "cellar" -> {
                    if (blend && p.getHealth() < p.getMaxHealth() / 2) resistance = .2;
                }
                case "molasses" -> {
                    sprint(p, s, paired ? .4f : .2f);
                    if (blend && p.isSprinting()) speed = .05;
                }
                case "rice" -> ration(p, s, paired);
            }
        }
        // The base wine uses multiplicative modifiers. Convert percentage points once.
        var modifiers = base ? WineModifiers.forBuff(buff) : null;
        if (modifiers != null) {
            speed /= 1 + modifiers.motion();
            attack /= 1 + modifiers.speed();
        }
        WineAttrs.update(p, speed, attack, resistance, swim, drunk);
        MealPlatform.indicator(
                p, false, mining / 5, Math.max(1, getInt(s, "length") - age), age == 0);
    }

    static void mined(Player p, CompoundTag s) {
        if (live(s) && getBoolean(s, "blend") && getString(s, "note").equals("grain"))
            p.getFoodData().addExhaustion(-.0025f);
    }

    static boolean flame(ServerPlayer attacker, LivingEntity target, CompoundTag s) {
        if (!live(s) || !getBoolean(s, "blend") || !getString(s, "note").equals("spicy"))
            return false;
        int now = target.tickCount;
        var last = HEATED.get(target);
        if (last != null && now - last < 20) return false;
        HEATED.put(target, now);
        return true;
    }

    static float factor(Player p, CompoundTag s, DamageSource source, boolean melee) {
        if (s.isEmpty()) return 1;
        boolean blend = getBoolean(s, "blend");
        String note = getString(s, "note");
        if (WineNative.fall(source)) {
            int age = getInt(s, "age");
            if (blend
                    && note.equals("nectar")
                    && age >= getInt(s, "until")
                    && age < getInt(s, "safe")) return .5f;
            if (age < getInt(s, "length") && getString(s, "buff").equals("cvera:buff/lantern_wine"))
                return blend && note.equals("tropical") ? .6f : .8f;
        }
        if (!live(s)) return 1;
        if (melee && note.equals("cellar")) return getBoolean(s, "paired") ? .9f : .95f;
        if (blend && note.equals("citrus") && WineNative.projectile(source)) return .85f;
        return 1;
    }
}
