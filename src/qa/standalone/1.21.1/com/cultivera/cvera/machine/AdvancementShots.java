package com.cultivera.cvera.machine;

import com.cultivera.cvera.agriculture.FieldChecks;
import com.cultivera.cvera.food.WineChecks;
import com.machinera.mhera.industrial.WorkshopPlatform;
import com.mojang.logging.LogUtils;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Capture both synchronized native trees after the same actions used by the dedicated fixtures. */
@EventBusSubscriber(modid = "cvera", value = Dist.CLIENT)
public final class AdvancementShots {
    private static final String WORLD = "CveraProgress-" + UUID.randomUUID();
    private static int stage, elapsed;
    private static volatile Throwable failed;
    private static volatile boolean completed;

    private AdvancementShots() {}

    private static void exercise(ServerPlayer player) {
        try {
            player.setGameMode(GameType.SURVIVAL);
            var world = player.serverLevel();
            var pos = player.blockPosition();
            FrameProgressChecks.run(world, pos, player);
            FieldChecks.run(world, pos.above(16), player);
            FieldChecks.fullRow(world, pos.above(16), player);
            WineChecks.run(world, player);
            BrewingProgressChecks.verify(world, pos.above(12), player);
            for (String id : List.of("mhera:resin", "mhera:crop_stick", "cvera:pollination_brush"))
                player.getInventory().add(WorkshopPlatform.itemStack(id, 1));
            player.inventoryMenu.broadcastChanges();
            completed = true;
        } catch (Throwable err) {
            failed = err;
        }
    }

    private static boolean visible(Minecraft mc, String id) {
        return mc.getConnection().getAdvancements().getTree().get(ResourceLocation.parse(id))
                != null;
    }

    private static void select(Minecraft mc, String root) {
        var manager = mc.getConnection().getAdvancements();
        var node = manager.getTree().get(ResourceLocation.parse(root));
        if (node == null) throw new IllegalStateException("Missing tab " + root);
        manager.setSelectedTab(node.holder(), true);
        elapsed = 0;
    }

    private static void pan(Minecraft mc, int distance) {
        var screen = mc.screen;
        FarmChecks.test(screen instanceof AdvancementsScreen, "Missing native advancements screen");
        int x = screen.width / 2, y = screen.height / 2;
        screen.mouseDragged(x, y, 0, 0, 0);
        screen.mouseDragged(x, y, 0, 0, distance);
        screen.mouseReleased(x, y, 0);
        elapsed = 0;
    }

    /** Only the explicit client test creates a temporary world. */
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (!"1".equals(System.getenv("CVERA_ADVANCEMENT_CAPTURE")) || stage < 0) return;
        var mc = Minecraft.getInstance();
        try {
            if (failed != null) throw new IllegalStateException(failed);
            if (++elapsed > 2400)
                throw new IllegalStateException("Advancements screen timeout " + stage);
            if (BaseShot.overlay(mc)) return;
            if (stage == 0 && PanelCapture.ready(mc)) {
                stage = 1;
                mc.options.pauseOnLostFocus = false;
                PanelCapture.create(mc, WORLD);
            } else if (stage == 1
                    && mc.player != null
                    && mc.screen == null
                    && mc.getSingleplayerServer() != null) {
                var server = mc.getSingleplayerServer();
                if (!WORLD.equals(server.getWorldData().getLevelName()))
                    throw new IllegalStateException("Unrelated world");
                var id = mc.player.getUUID();
                stage = 2;
                server.execute(() -> exercise(server.getPlayerList().getPlayer(id)));
            } else if (stage == 2
                    && completed
                    && mc.screen == null
                    && visible(mc, "mhera:industry/crops/catalogue")
                    && visible(mc, "cvera:brew/cellar_book")
                    && visible(mc, "cvera:industry/dry")
                    && visible(mc, "cvera:field/full_row")) {
                Files.createDirectories(Path.of("screenshots"));
                mc.getToasts().clear();
                mc.setScreen(new AdvancementsScreen(mc.getConnection().getAdvancements(), null));
                select(mc, "cvera:root");
                stage = 3;
            } else if (stage == 3 && elapsed > 20) {
                FarmChecks.test(mc.screen instanceof AdvancementsScreen, "Cultivera screen");
                BaseShot.save(mc, "cultivera.png");
                pan(mc, 1000);
                stage = 4;
            } else if (stage == 4 && elapsed > 6) {
                BaseShot.save(mc, "upper.png");
                pan(mc, -1000);
                stage = 5;
            } else if (stage == 5 && elapsed > 6) {
                BaseShot.save(mc, "lower.png");
                select(mc, "mhera:industry/root");
                stage = 6;
            } else if (stage == 6 && elapsed > 6) {
                pan(mc, 63);
                stage = 7;
            } else if (stage == 7 && elapsed > 6) {
                BaseShot.save(mc, "machinera.png");
                LogUtils.getLogger().info("CVERA ADVANCEMENT CLIENT OK native tabs");
                stage = -1;
                mc.stop();
            }
        } catch (Throwable err) {
            LogUtils.getLogger().error("CVERA ADVANCEMENT CLIENT FAILED", err);
            stage = -1;
            mc.stop();
        }
    }
}
