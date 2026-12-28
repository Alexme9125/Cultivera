package com.cultivera.cvera.food;

import com.cultivera.cvera.catalog.Catalogs;
import com.cultivera.cvera.catalog.Profiles.Wine;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Loader binding for vanilla effect holders and stable, mutually exclusive wine modifiers. */
public final class MealPlatform {
    private static final Map<String, net.minecraft.core.Holder<MobEffect>> BUFFS =
            new LinkedHashMap<>();

    private MealPlatform() {}

    private static net.minecraft.core.Holder<MobEffect> tipsy;
    private static net.minecraft.core.Holder<MobEffect> work;

    private static final class Marker extends MobEffect {
        Marker(int color) {
            super(MobEffectCategory.NEUTRAL, color);
        }
    }

    static boolean active(Player p, String key) {
        var effect = BUFFS.get(key);
        return effect == null || p.hasEffect(effect);
    }

    static int indicator(Player p, boolean alcohol) {
        var marker = alcohol ? tipsy : work;
        if (marker == null) return 0;
        var current = p.getEffect(marker);
        return current == null ? 0 : current.getAmplifier() + 1;
    }

    static void indicator(Player p, boolean alcohol, int value, int ticks, boolean reset) {
        var marker = alcohol ? tipsy : work;
        if (marker == null) return;
        if (!reset && indicator(p, alcohol) == value) return;
        p.removeEffect(marker);
        if (value > 0 && ticks > 0)
            p.addEffect(new MobEffectInstance(marker, ticks, value - 1, false, false, alcohol));
    }

    /** Registers the can availability condition and one effect per supported wine style. */
    public static void register(IEventBus bus) {
        CanCondition.register(bus);
        DeferredRegister<MobEffect> effects =
                DeferredRegister.create(
                        net.minecraft.core.registries.Registries.MOB_EFFECT, "cvera");
        for (var wine : Catalogs.plan().wines().values()) {
            var key = wine.buff();
            var modifier = WineModifiers.forBuff(key);
            if (modifier != null)
                BUFFS.computeIfAbsent(
                        key, k -> effects.register(k.substring(6), () -> new Boost(k, modifier)));
        }
        tipsy = effects.register("tipsy", () -> new Marker(0x9d6c48));
        work = effects.register("cellar_work", () -> new Marker(0xac8e57));
        effects.register(bus);
        WineEvents.install();
    }

    static void effect(Player p, String id, int ticks, int amp) {
        var key = ResourceLocation.tryParse(id);
        var holder =
                net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT
                        .getHolder(key)
                        .orElse(null);
        if (holder != null) p.addEffect(new MobEffectInstance(holder, ticks, amp));
    }

    static boolean drink(Player p, Wine wine) {
        var custom = Catalogs.extensions().effects().get(wine.buff());
        if (!BUFFS.containsKey(wine.buff()) && custom == null) return false;
        int ticks = wine.duration();
        for (var e : BUFFS.entrySet()) {
            var effect = e.getValue();
            var active = p.getEffect(effect);
            if (active == null) continue;
            if (e.getKey().equals(wine.buff())) ticks = Math.max(ticks, active.getDuration());
            p.removeEffect(effect);
        }
        if (custom != null) custom.apply(new Meals.Actor(p), 1);
        else p.addEffect(new MobEffectInstance(BUFFS.get(wine.buff()), ticks, 0));
        return true;
    }

    private static final class Boost extends MobEffect {
        Boost(String key, WineModifiers modifiers) {
            super(MobEffectCategory.BENEFICIAL, 0x91385B);
            bonus(Attributes.ATTACK_DAMAGE, key + "/damage", modifiers.attack(), false);
            bonus(Attributes.ATTACK_SPEED, key + "/speed", modifiers.speed(), true);
            bonus(Attributes.MOVEMENT_SPEED, key + "/movement", modifiers.motion(), true);
            bonus(
                    Attributes.KNOCKBACK_RESISTANCE,
                    key + "/resistance",
                    modifiers.resistance(),
                    false);
        }

        private void bonus(
                net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>
                        attribute,
                String id,
                double value,
                boolean multiply) {
            if (value == 0) return;
            addAttributeModifier(
                    attribute,
                    ResourceLocation.tryParse(id),
                    value,
                    multiply
                            ? AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                            : AttributeModifier.Operation.ADD_VALUE);
        }
    }
}
