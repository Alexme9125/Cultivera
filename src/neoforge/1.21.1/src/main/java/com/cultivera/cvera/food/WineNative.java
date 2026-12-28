package com.cultivera.cvera.food;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

final class WineNative {
    private WineNative() {}

    static boolean fall(DamageSource d) {
        return d.is(net.minecraft.tags.DamageTypeTags.IS_FALL);
    }

    static boolean projectile(DamageSource d) {
        return d.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE);
    }

    static final net.minecraft.core.Holder<MobEffect> JUMP = MobEffects.JUMP;
    static final net.minecraft.core.Holder<MobEffect> SLOW = MobEffects.MOVEMENT_SLOWDOWN;

    static void listen() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock
                        .class,
                e -> {
                    if (com.cultivera.cvera.cellar.WineGuide.sneaking(
                            e.getLevel(), e.getPos(), e.getEntity(), e.getHand()))
                        e.setUseBlock(net.neoforged.neoforge.common.util.TriState.TRUE);
                });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                net.neoforged.neoforge.event.level.BlockEvent.BreakEvent.class,
                e -> WineSession.mined(e.getPlayer()));
    }
}
