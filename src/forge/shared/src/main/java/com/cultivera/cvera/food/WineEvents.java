package com.cultivera.cvera.food;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.SleepFinishedTimeEvent;

final class WineEvents {
    private WineEvents() {}

    static void install() {
        var events = net.minecraftforge.common.MinecraftForge.EVENT_BUS;
        events.addListener(
                (PlayerEvent.Clone e) ->
                        WineSession.cloned(e.getOriginal(), e.getEntity(), e.isWasDeath()));
        events.addListener(
                (net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) -> {
                    if (com.cultivera.cvera.cellar.WineGuide.sneaking(
                            e.getLevel(), e.getPos(), e.getEntity(), e.getHand()))
                        e.setUseBlock(net.minecraftforge.eventbus.api.Event.Result.ALLOW);
                });
        events.addListener(
                (net.minecraftforge.event.TickEvent.PlayerTickEvent e) -> {
                    if (e.phase == net.minecraftforge.event.TickEvent.Phase.END
                            && e.player instanceof ServerPlayer player) WineSession.tick(player);
                });
        events.addListener(
                (SleepFinishedTimeEvent e) -> {
                    if (e.getLevel() instanceof ServerLevel level) {
                        for (ServerPlayer p : level.players())
                            if (p.isSleeping()) WineSession.clear(p);
                    }
                });
        events.addListener(
                (LivingEntityUseItemEvent.Finish e) -> {
                    if (e.getEntity() instanceof ServerPlayer player)
                        WineSession.finish(player, e.getItem());
                });
        events.addListener(
                (ItemTooltipEvent e) ->
                        WineSession.tooltip(e.getEntity(), e.getItemStack(), e.getToolTip()));
        events.addListener(
                (PlayerEvent.BreakSpeed e) -> {
                    int bonus = MealPlatform.indicator(e.getEntity(), false);
                    if (bonus > 0) e.setNewSpeed(e.getNewSpeed() * (1 + bonus * .05f));
                });
        events.addListener(
                (LivingHurtEvent e) -> {
                    float amount = WineSession.damage(e.getEntity(), e.getSource(), e.getAmount());
                    if (amount != e.getAmount()) e.setAmount(amount);
                });
        events.addListener(
                (net.minecraftforge.event.level.BlockEvent.BreakEvent e) ->
                        WineSession.mined(e.getPlayer()));
    }
}
