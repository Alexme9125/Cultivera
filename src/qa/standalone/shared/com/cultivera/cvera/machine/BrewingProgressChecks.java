package com.cultivera.cvera.machine;

import static com.cultivera.cvera.machine.FarmChecks.*;
import static com.cultivera.cvera.machine.ProgressProbe.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;

import com.cultivera.cvera.Content;
import com.cultivera.cvera.catalog.Catalogs;
import com.cultivera.cvera.cellar.IndustrialBrewing;
import com.cultivera.cvera.cellar.WineData;
import com.machinera.mhera.industrial.WorkshopPlatform;
import com.machinera.mhera.logistics.CellPlatform;
import com.mojang.logging.LogUtils;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Only completed player actions should award paid criteria. */
final class BrewingProgressChecks {
    private static final String DRAW = "cvera:industry/draw";
    private static final String DRY = "cvera:industry/dry";
    private static final String DOSE = "cvera:industry/culture";

    private BrewingProgressChecks() {}

    static void verify(ServerLevel world, BlockPos pos, ServerPlayer player) {
        var inventory = player.getInventory();
        var previous = new ItemStack[inventory.getContainerSize()];
        for (int i = 0; i < previous.length; i++) previous[i] = inventory.getItem(i).copy();
        var location = player.position();
        var original = player.containerMenu;
        boolean sneak = player.isShiftKeyDown();
        try {
            inventory.clearContent();
            player.setPos(pos.getX() + .5, pos.getY(), pos.getZ() + 1.5);
            player.setShiftKeyDown(false);
            bottles(world, pos, player);
            player.containerMenu = original;
            inventory.clearContent();
            industrial(world, pos, player);
            LogUtils.getLogger()
                    .info(
                            "CVERA BREWER PROGRESS OK valve, bottle, spirit, five fluids, culture={}",
                            Catalogs.modules().enabled("ecera"));
        } finally {
            player.containerMenu = original;
            inventory.clearContent();
            for (int i = 0; i < previous.length; i++) inventory.setItem(i, previous[i]);
            player.setPos(location.x, location.y, location.z);
            player.setShiftKeyDown(sneak);
            world.removeBlock(pos, false);
        }
    }

    private static void bottles(ServerLevel world, BlockPos pos, ServerPlayer player) {
        var barrel = machine(world, pos, "barrel");
        var menu = new MachineMenu(42, player.getInventory(), barrel, barrel.layout);
        player.containerMenu = menu;
        int time = 1;
        for (int rounds : List.of(0, 1, 2)) {
            barrel.mode = 2;
            test(
                    barrel.put(0, new ItemStack(Content.item("grape"), 4)).isEmpty()
                            && barrel.put(3, new ItemStack(Items.GLASS_BOTTLE, 4)).isEmpty()
                            && barrel.fill(0, IndustrialBrewing.WATER, 1000, false) == 1000,
                    "Prepare barrel");
            int elapsed = 6000 * rounds + 1;
            run(world, barrel, time, elapsed);
            time += elapsed;
            test(
                    !done(player, "cvera:brew/early")
                            && menu.clickMenuButton(player, 5)
                            && !barrel.batch.sealed()
                            && done(player, "cvera:brew/early") == (rounds == 2),
                    "Manual valve grade " + rounds);
            test(
                    !menu.quickMoveStack(player, 5).isEmpty()
                            && done(player, "cvera:brew/first_batch") == (rounds > 0),
                    "Bottle pickup " + rounds);
        }
        world.removeBlock(pos, false);
        var still = machine(world, pos, "distiller");
        player.containerMenu =
                menu = new MachineMenu(43, player.getInventory(), still, still.layout);
        for (var wood : List.of("spruce", "cherry")) {
            var wine = new ItemStack(Content.item("bottle/wine/red_wine/reserve"), 4);
            test(still.put(0, WineData.apply(wine, "floral", wood)).isEmpty(), "Load red wine");
            charge(still, 6400);
            run(world, still, time, 200);
            time += 200;
            test(
                    !done(player, "cvera:brew/distill")
                            && !menu.quickMoveStack(player, 2).isEmpty()
                            && !done(player, "cvera:brew/distill")
                            && !menu.quickMoveStack(player, 1).isEmpty()
                            && done(player, "cvera:brew/distill") == wood.equals("cherry"),
                    "Blend pickup " + wood);
        }
        world.removeBlock(pos, false);
    }

    private static void exchange(ServerLevel world, BlockPos pos, ServerPlayer player, int medium) {
        var cell = WorkshopPlatform.itemStack("mhera:fluid_cell", 1);
        player.setItemInHand(
                MAIN_HAND,
                medium > 0
                        ? CellPlatform.withContents(cell, IndustrialBrewing.MEDIUM, medium)
                        : cell);
        test(
                MachineBlock.interact(world, pos, player, MAIN_HAND, Direction.UP),
                "Player tank exchange");
    }

    private static void industrial(ServerLevel world, BlockPos pos, ServerPlayer player) {
        boolean eco = Catalogs.modules().enabled("ecera");
        test((BaseTests.progress(player, DOSE) != null) == eco, "Culture advancement condition");
        test(
                BaseTests.progress(player, "cvera:soil") == null,
                "Farmers Delight advancement leaked");
        var brewer = machine(world, pos, "industrial_brewer");
        int time = 1;
        int distinct = 0;
        for (String raw : List.of("grape", "grape", "sorghum", "honey_sorghum")) {
            test(
                    brewer.put(
                                            0,
                                            new ItemStack(
                                                    Content.item(raw),
                                                    raw.equals("honey_sorghum") ? 8 : 4))
                                    .isEmpty()
                            && brewer.fill(0, IndustrialBrewing.WATER, 1000, false) == 1000,
                    "Prime brewer");
            charge(brewer, 2560);
            run(world, brewer, time, 320);
            time += 320;
            test(
                    brewer.amount(2) == 1000
                            && count(player, DRY) == distinct
                            && done(player, DRAW) == (distinct > 0),
                    "Uncollected brew counted " + raw);
            boolean first = distinct == 0;
            int before = player.totalExperience;
            exchange(world, pos, player, 0);
            if (!raw.equals("grape") || distinct == 0) distinct++;
            test(
                    brewer.amount(2) == 0
                            && count(player, DRY) == distinct
                            && done(player, DRAW)
                            && player.totalExperience == before + (first ? 10 : 0),
                    "Brewer draw " + raw);
        }
        if (eco) {
            exchange(world, pos, player, 49);
            test(brewer.amount(1) == 49 && !done(player, DOSE), "Partial culture dose");
            // Use an empty tank: partially filled hand cells can also pull from an input.
            exchange(world, pos, player, 0);
            test(brewer.amount(1) == 0 && !done(player, DOSE), "Culture extraction counted");
            exchange(world, pos, player, 50);
            test(
                    brewer.amount(1) == 50 && done(player, DOSE),
                    "Complete culture dose " + brewer.amount(1));
        }
        world.removeBlock(pos, false);
        var rectifier = machine(world, pos, "rectifier");
        for (var pass : IndustrialBrewing.PASSES) {
            if (!(pass.input().equals(IndustrialBrewing.FRUIT) && pass.mode() == 1)
                    && !pass.input().equals(IndustrialBrewing.SPIRIT)) continue;
            rectifier.mode = pass.mode();
            test(
                    rectifier.fill(0, pass.input(), pass.dose(), false) == pass.dose(),
                    "Prepare rectifier");
            int ticks = 80 * pass.cycles();
            charge(rectifier, ticks * 16);
            run(world, rectifier, time, ticks);
            time += ticks;
            test(
                    rectifier.amount(1) == pass.volume() && !done(player, DRY),
                    "Early rectifier progress");
            exchange(world, pos, player, 0);
            distinct++;
            test(
                    rectifier.amount(1) == 0 && count(player, DRY) == distinct,
                    "Rectifier draw " + pass.output());
        }
        test(done(player, DRY), "Missing industrial collection reward");
    }
}
