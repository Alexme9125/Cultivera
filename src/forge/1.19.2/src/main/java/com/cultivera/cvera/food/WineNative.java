package com.cultivera.cvera.food;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

final class WineNative {
    private WineNative() {}

    static boolean fall(DamageSource d) {
        return d.isFall();
    }

    static boolean projectile(DamageSource d) {
        return d.isProjectile();
    }

    static final MobEffect JUMP = MobEffects.JUMP;
    static final MobEffect SLOW = MobEffects.MOVEMENT_SLOWDOWN;
}
