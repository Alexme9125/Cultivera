package com.cultivera.cvera.machine;

import com.cultivera.cvera.catalog.Catalogs;
import com.machinera.mhera.gui.AuthoredScreen;
import com.machinera.mhera.industrial.WorkshopPlatform;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

/** Explicit QA launch only. Creates a disposable flat world and records the real network menus. */
final class PanelCaptureStages {
    private static final String WORLD = "Cultivera QA " + UUID.randomUUID();
    private static final Path SHOTS = Path.of("screenshots", "cvera");
    private static final List<String> PANELS = List.copyOf(MachineLayout.all().keySet());
    private static final List<String> FOODS =
            List.of(
                    "grape",
                    "corn",
                    "roasted_corn",
                    "sorghum",
                    "sorghum_flatbread",
                    "corn_beef_patty",
                    "grape_roll",
                    "tomato_noodles",
                    "hops",
                    "wheat_flour",
                    "sorghum_flour",
                    "sorghum_dough",
                    "tomato_noodle_mix",
                    "corn_beef_patty_mix",
                    "grape_roll_dough",
                    "bowl/rice_porridge",
                    "bowl/corn_porridge",
                    "bowl/sorghum_porridge",
                    "can/minecraft/apple",
                    "can/minecraft/cooked_salmon",
                    "can/cvera/corn",
                    "bottle/juice/cvera/grape",
                    "bottle/juice/minecraft/carrot",
                    "bottle/juice/farmersdelight/cabbage",
                    "bottle/sauce/farmersdelight/tomato",
                    "bottle/sauce/minecraft/cooked_cod",
                    "bottle/sauce/minecraft/sweet_berries");
    private static int stage, step, wait, elapsed;
    private static volatile Throwable failure;

    private PanelCaptureStages() {}

    static void tick() {
        if (!"1".equals(System.getenv("CVERA_CAPTURE")) || stage < 0) return;
        var mc = Minecraft.getInstance();
        try {
            if (failure != null) throw new IllegalStateException("Server fixture failed", failure);
            if (++elapsed > 3600)
                throw new IllegalStateException(
                        "Capture timed out at " + stage + "/" + step + " " + mc.screen);
            if (wait > 0) {
                wait--;
                return;
            }
            if (mc.getOverlay() != null) return;
            if (stage == 0) {
                if (!PanelCapture.ready(mc)) return;
                Files.createDirectories(SHOTS);
                mc.options.pauseOnLostFocus = false;
                stage = 1;
                LogUtils.getLogger().info("CVERA CAPTURE creating {}", WORLD);
                PanelCapture.create(mc, WORLD);
                return;
            }
            if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null) return;
            if (!mc.getSingleplayerServer().getWorldData().getLevelName().equals(WORLD))
                throw new IllegalStateException("Refusing to interact with another world");
            switch (stage) {
                case 1 -> {
                    if (mc.screen != null) return;
                    stage = 2;
                    wait = 30;
                }
                case 2 -> {
                    PanelCapture.creative(mc);
                    stage = 3;
                    wait = 15;
                }
                case 3 -> {
                    capture(mc, "00-creative");
                    mc.player.closeContainer();
                    stage = 4;
                    wait = 5;
                }
                case 4 -> {
                    if (step >= PANELS.size()) {
                        LogUtils.getLogger()
                                .info("CVERA CAPTURE OK {} machine screens and creative tab", step);
                        stage = -1;
                        mc.stop();
                        return;
                    }
                    String path = PANELS.get(step);
                    var server = mc.getSingleplayerServer();
                    var uuid = mc.player.getUUID();
                    stage = 5;
                    server.execute(
                            () -> {
                                try {
                                    open(server.getPlayerList().getPlayer(uuid), path);
                                } catch (Throwable error) {
                                    failure = error;
                                }
                            });
                }
                case 5 -> {
                    if (mc.player.containerMenu instanceof MachineMenu menu
                            && menu.layout().path().equals(PANELS.get(step))
                            && mc.screen != null) {
                        if (menu.slots.size() != menu.layout().slots().size())
                            throw new IllegalStateException("Slot count " + PANELS.get(step));
                        stage = menu.layout().path().equals("electric_pot") ? 12 : 6;
                        if (Catalogs.modules().enabled("kaleidoscope_cookery")
                                && menu.layout().kitchen()
                                && stage == 6) {
                            boolean board = menu.layout().path().equals("electric_board");
                            com.cultivera.cvera.catalog.CatalogEvents.requestKitchen(
                                    menu.containerId,
                                    "kaleidoscope_cookery:"
                                            + (board
                                                    ? "chopping_board/raw_cow_offal"
                                                    : "flex_pot/scramble_egg_with_tomatoes"));
                            stage = 15;
                        }
                        wait = 10;
                    }
                }
                case 15 -> {
                    var menu = (MachineMenu) mc.player.containerMenu;
                    if (menu.value(MachineMenu.Field.PRESET) <= 0 || !menu.getSlot(0).hasItem())
                        throw new IllegalStateException("Kitchen order did not arrive");
                    if (menu.layout().path().equals("electric_board")) {
                        if (!menu.getSlot(1).hasItem())
                            throw new IllegalStateException("missing auto-filled knife");
                        stage = 6;
                    } else {
                        if (menu.value(MachineMenu.Field.FLEXIBLE) != 2
                                || !menu.getSlot(13).hasItem()
                                || !menu.getSlot(3).hasItem())
                            throw new IllegalStateException("missing Cookery inputs");
                        click(mc, 185, 143);
                        var server = mc.getSingleplayerServer();
                        var uuid = mc.player.getUUID();
                        server.execute(
                                () ->
                                        server.getPlayerList()
                                                .getPlayer(uuid)
                                                .getInventory()
                                                .setItem(
                                                        12,
                                                        WorkshopPlatform.itemStack(
                                                                "kaleidoscope_cookery:oil", 1)));
                        wait = 8;
                        stage = 16;
                    }
                }
                case 16 -> {
                    var menu = (MachineMenu) mc.player.containerMenu;
                    if (menu.book().icon(PresetPage.SIZE).getCount() != 2)
                        throw new IllegalStateException("ratio desync");
                    for (int i = 0; i < 4; i++)
                        if (menu.getSlot(menu.layout().size() + i).hasItem())
                            mc.gameMode.handleInventoryMouseClick(
                                    menu.containerId,
                                    menu.layout().size() + i,
                                    0,
                                    net.minecraft.world.inventory.ClickType.QUICK_MOVE,
                                    mc.player);
                    stage = 17;
                    wait = 20;
                }
                case 17 -> {
                    var menu = (MachineMenu) mc.player.containerMenu;
                    if (menu.value(MachineMenu.Field.PROGRESS) <= 0)
                        throw new IllegalStateException("pan did not start");
                    LogUtils.getLogger()
                            .info(
                                    "CVERA COOKERY CLIENT OK order, tool, oil, dish, ratio and progress");
                    stage = 6;
                }
                case 12 -> {
                    var menu = (MachineMenu) mc.player.containerMenu;
                    var sauce = WorkshopPlatform.itemStack("farmersdelight:tomato_sauce", 1);
                    for (int i = 0; i < PresetPage.SIZE; i++) {
                        if (!menu.book().icon(i).is(sauce.getItem())) continue;
                        click(mc, 186 + i % 4 * 20, 28 + i / 4 * 20);
                        wait = 8;
                        stage = 13;
                        return;
                    }
                    if (menu.value(MachineMenu.Field.PAGE) + 1
                            >= menu.value(MachineMenu.Field.PAGES))
                        throw new IllegalStateException("Missing tomato sauce preset");
                    click(mc, 247, 107);
                    wait = 6;
                }
                case 13 -> {
                    var menu = (MachineMenu) mc.player.containerMenu;
                    if (menu.value(MachineMenu.Field.PRESET) <= 0
                            || !menu.book()
                                    .icon(PresetPage.VESSEL)
                                    .is(net.minecraft.world.item.Items.BOWL)
                            || menu.getSlot(0).hasItem())
                        throw new IllegalStateException("Empty pot selection failed");
                    for (int i = 0; i < 2; i++)
                        mc.gameMode.handleInventoryMouseClick(
                                menu.containerId,
                                menu.layout().size() + i,
                                0,
                                net.minecraft.world.inventory.ClickType.QUICK_MOVE,
                                mc.player);
                    stage = 14;
                    wait = 12;
                }
                case 14 -> {
                    var menu = (MachineMenu) mc.player.containerMenu;
                    if (menu.getSlot(0).getItem().getCount() != 8
                            || menu.getSlot(7).getItem().getCount() != 4
                            || menu.value(MachineMenu.Field.PROGRESS) <= 0)
                        throw new IllegalStateException("Preset buffer quick move failed");
                    LogUtils.getLogger()
                            .info(
                                    "CVERA PRESET CLIENT OK empty selection, stacked ingredients, bowls and progress");
                    stage = 6;
                    wait = 104;
                }
                case 6 -> {
                    if (!(mc.player.containerMenu instanceof MachineMenu menu)
                            || !menu.layout().path().equals(PANELS.get(step)))
                        throw new IllegalStateException("Lost session for " + PANELS.get(step));
                    capture(mc, String.format("%02d-%s", step + 1, PANELS.get(step)));
                    if (step == 0) {
                        mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_TAB, 0, 0);
                        mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_TAB, 0, 0);
                        mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER, 0, 0);
                        stage = 7;
                        wait = 6;
                    } else if (menu.layout().path().equals("barrel")) {
                        click(mc, 101, 64);
                        stage = 10;
                        wait = 6;
                    } else if (menu.layout().path().equals("electric_pot")) {
                        if (!menu.getSlot(8).hasItem())
                            throw new IllegalStateException("No tomato sauce ready");
                        mc.gameMode.handleInventoryMouseClick(
                                menu.containerId,
                                8,
                                0,
                                net.minecraft.world.inventory.ClickType.QUICK_MOVE,
                                mc.player);
                        stage = 8;
                        wait = 6;
                    } else {
                        mc.player.closeContainer();
                        step++;
                        wait = 5;
                        stage = 4;
                    }
                }
                case 7 -> {
                    if (!(mc.player.containerMenu instanceof MachineMenu menu)
                            || menu.value(MachineMenu.Field.REDSTONE) != 1)
                        throw new IllegalStateException("Machine control sync");
                    LogUtils.getLogger().info("CVERA CAPTURE client control acknowledged");
                    for (int i = 0; i < FOODS.size(); i++) {
                        var stack = menu.getSlot(menu.layout().size() + i).getItem();
                        if (!stack.is(com.cultivera.cvera.Content.item(FOODS.get(i))))
                            throw new IllegalStateException(
                                    "Missing inventory sample " + FOODS.get(i));
                    }
                    click(mc, 160, 10);
                    click(mc, 130, 90);
                    stage = 9;
                    wait = 6;
                }
                case 9 -> {
                    if (!(mc.player.containerMenu instanceof MachineMenu menu)
                            || (menu.value(MachineMenu.Field.FE) & 15) != 1)
                        throw new IllegalStateException("Top power port was not enabled");
                    LogUtils.getLogger()
                            .info("CVERA CAPTURE inventory and port control acknowledged");
                    mc.player.closeContainer();
                    step++;
                    wait = 5;
                    stage = 4;
                }
                case 8 -> {
                    if (!(mc.player.containerMenu instanceof MachineMenu menu)
                            || menu.getSlot(8).hasItem()
                            || !mc.player
                                    .getInventory()
                                    .contains(
                                            WorkshopPlatform.itemStack(
                                                    "farmersdelight:tomato_sauce", 1)))
                        throw new IllegalStateException("Pot quick move");
                    LogUtils.getLogger().info("CVERA CAPTURE serving moved into inventory");
                    mc.player.closeContainer();
                    step++;
                    wait = 5;
                    stage = 4;
                }
                case 10 -> {
                    if (!(mc.player.containerMenu instanceof MachineMenu menu)
                            || menu.value(MachineMenu.Field.OPENED) != 0)
                        throw new IllegalStateException("Valve opened before confirmation");
                    click(mc, 101, 64);
                    stage = 11;
                    wait = 6;
                }
                case 11 -> {
                    if (!(mc.player.containerMenu instanceof MachineMenu menu)
                            || menu.getSlot(5).getItem().getCount() != 4
                            || menu.value(MachineMenu.Field.DURATION) != 0)
                        throw new IllegalStateException("Valve confirmation did not reach server");
                    LogUtils.getLogger().info("CVERA CAPTURE valve confirmation acknowledged");
                    mc.player.closeContainer();
                    step++;
                    wait = 5;
                    stage = 4;
                }
                default -> throw new IllegalStateException("Unknown capture step");
            }
        } catch (Throwable error) {
            LogUtils.getLogger().error("CVERA CAPTURE FAILED", error);
            stage = -1;
            mc.stop();
        }
    }

    private static void click(Minecraft mc, int x, int y) {
        var panel = (AuthoredScreen<?>) mc.screen;
        double px = panel.getGuiLeft() + x * panel.panelScale();
        double py = panel.getGuiTop() + y * panel.panelScale();
        panel.mouseClicked(px, py, 0);
        panel.mouseReleased(px, py, 0);
    }

    private static void capture(Minecraft mc, String label) throws IOException {
        try (var image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            image.writeToFile(SHOTS.resolve(label + ".png"));
        }
        LogUtils.getLogger().info("CVERA CAPTURE saved {}", label);
    }

    private static void open(ServerPlayer player, String path) {
        var level = player.getServer().overworld();
        // Display the food sprites on the same native wells as machine inputs in one capture.
        if (path.equals("organic_chamber") || path.equals("soil_enricher"))
            for (int i = 0; i < FOODS.size(); i++)
                player.getInventory()
                        .setItem(
                                i + 9,
                                path.equals("organic_chamber")
                                        ? WorkshopPlatform.itemStack("cvera:" + FOODS.get(i), 1)
                                        : net.minecraft.world.item.ItemStack.EMPTY);
        BlockPos pos = player.blockPosition().east(2);
        for (var previous : List.of(pos.above(), pos))
            if (level.getBlockEntity(previous) instanceof MachineNode old)
                old.inventory.clearContent();
        level.removeBlock(pos.above(), false);
        level.removeBlock(pos, false);
        var layout = MachineLayout.get(path);
        if (layout.kitchen()) {
            level.setBlockAndUpdate(pos, Machines.block("kitchen_base").defaultBlockState());
            pos = pos.above();
        }
        level.setBlockAndUpdate(pos, Machines.block(path).defaultBlockState());
        var node = (MachineNode) level.getBlockEntity(pos);
        var power = node.supply();
        if (power != null && !layout.passive())
            for (int i = 0; i < 256; i++) power.receiveFe(power.maxReceive(), false);
        if (Catalogs.modules().enabled("kaleidoscope_cookery")
                && (path.equals("electric_board") || path.equals("electric_skillet"))) {
            var inv = player.getInventory();
            if (path.equals("electric_board")) {
                inv.setItem(9, WorkshopPlatform.itemStack("minecraft:beef", 1));
                inv.setItem(
                        10,
                        WorkshopPlatform.itemStack("kaleidoscope_cookery:iron_kitchen_knife", 1));
            } else {
                inv.setItem(9, WorkshopPlatform.itemStack("minecraft:egg", 2));
                inv.setItem(10, WorkshopPlatform.itemStack("kaleidoscope_cookery:tomato", 1));
                inv.setItem(11, WorkshopPlatform.itemStack("minecraft:bowl", 3));
            }
            Machines.open(player, node);
            return;
        }
        String sample =
                switch (path) {
                    case "organic_chamber", "barrel", "iron_barrel", "juicer" -> "cvera:grape";
                    case "soil_enricher" -> "minecraft:dirt";
                    case "industrial_brewer" -> "cvera:brewing_sorghum";
                    case "distiller" -> "cvera:bottle/wine/red_wine/reserve";
                    case "electric_pot" -> "farmersdelight:tomato";
                    case "electric_board" -> "farmersdelight:rice_panicle";
                    case "electric_skillet" -> "minecraft:beef";
                    case "food_processor" -> "minecraft:cooked_beef";
                    case "porridge_cooker" -> "farmersdelight:rice";
                    case "can_shaper" -> "mhera:tin_casing";
                    default -> "";
                };
        if (path.equals("electric_pot")) {
            player.getInventory().setItem(9, WorkshopPlatform.itemStack(sample, 8));
            player.getInventory().setItem(10, WorkshopPlatform.itemStack("minecraft:bowl", 4));
        } else if (!sample.isEmpty())
            node.put(
                    0,
                    WorkshopPlatform.itemStack(
                            sample, layout.path().equals("organic_chamber") ? 1 : 8));
        for (int i = 0; i < node.tanks.length; i++) {
            var tank = layout.tanks().get(i);
            String fluid =
                    switch (tank.role()) {
                        case "water" -> "minecraft:water";
                        case "booster" ->
                                path.equals("industrial_brewer")
                                        ? (Catalogs.modules().enabled("ecera")
                                                ? "ecera:culture_medium"
                                                : "")
                                        : "mhera:fertilizer_slurry";
                        case "finished_wine" -> "cvera:industrial_grain_wine";
                        default -> "";
                    };
            if (!fluid.isEmpty()) node.fill(i, fluid, Math.min(tank.capacity(), 3000), false);
        }
        String second =
                switch (path) {
                    case "organic_chamber" -> "minecraft:dirt";
                    case "soil_enricher" -> "minecraft:bone_meal";
                    case "electric_board" -> "farmersdelight:iron_knife";
                    default -> "";
                };
        if (!second.isEmpty()) node.put(1, WorkshopPlatform.itemStack(second, 1));
        if (layout.passive()) {
            node.mode = 2;
            node.put(3, WorkshopPlatform.itemStack("minecraft:glass_bottle", 8));
            node.put(4, WorkshopPlatform.itemStack("cvera:toasted_oak_chips", 2));
        }
        int ticks =
                layout.passive()
                        ? 6400
                        : switch (path) {
                            case "organic_chamber" -> 145;
                            case "soil_enricher" -> 850;
                            default -> 110;
                        };
        for (int frame = 0; frame < ticks; frame++) power.advance(level, 100000L + frame);
        Machines.open(player, node);
    }
}
