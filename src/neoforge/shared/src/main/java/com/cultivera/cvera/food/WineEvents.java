package com.cultivera.cvera.food;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.SleepFinishedTimeEvent;

final class WineEvents {
    private WineEvents() {}

    static void install() {
        var events = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        events.addListener(
                PlayerEvent.Clone.class,
                e -> WineSession.cloned(e.getOriginal(), e.getEntity(), e.isWasDeath()));
        events.addListener(
                net.neoforged.neoforge.event.tick.PlayerTickEvent.Post.class,
                e -> {
                    if (e.getEntity() instanceof ServerPlayer player) WineSession.tick(player);
                });
        events.addListener(
                SleepFinishedTimeEvent.class,
                e -> {
                    if (e.getLevel() instanceof ServerLevel level) {
                        for (ServerPlayer p : level.players())
                            if (p.isSleeping()) WineSession.clear(p);
                    }
                });
        events.addListener(
                LivingEntityUseItemEvent.Finish.class,
                e -> {
                    if (e.getEntity() instanceof ServerPlayer player)
                        WineSession.finish(player, e.getItem());
                });
        events.addListener(
                ItemTooltipEvent.class,
                e -> WineSession.tooltip(e.getEntity(), e.getItemStack(), e.getToolTip()));
        events.addListener(
                PlayerEvent.BreakSpeed.class,
                e -> {
                    int bonus = MealPlatform.indicator(e.getEntity(), false);
                    if (bonus > 0) e.setNewSpeed(e.getNewSpeed() * (1 + bonus * .05f));
                });
        events.addListener(
                LivingIncomingDamageEvent.class,
                e -> {
                    float amount = WineSession.damage(e.getEntity(), e.getSource(), e.getAmount());
                    if (amount != e.getAmount()) e.setAmount(amount);
                });
        WineNative.listen();
    }
}
