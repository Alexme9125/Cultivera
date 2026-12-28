package com.cultivera.cvera.machine;

import static com.cultivera.cvera.machine.FarmChecks.*;

import com.cultivera.cvera.Content;
import com.cultivera.cvera.catalog.Catalogs;
import com.machinera.mhera.access.MachineAccess;
import com.machinera.mhera.industrial.WorkshopPlatform;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;

/** Runs the complete food table against physical devices, rather than just checking the JSON. */
public final class LineChecks {
    private LineChecks() {}

    private static final String WATER = "minecraft:water";

    /** Uses a three by four air zone in the synthetic test dimension. */
    public static void check(ServerLevel level, BlockPos pos, ServerPlayer player) {
        var data = Catalogs.active();
        var grow = machine(level, pos, "soil_enricher");
        grow.put(0, new ItemStack(Items.DIRT));
        grow.put(1, new ItemStack(Items.BONE_MEAL));
        test(grow.fill(0, WATER, 250, true) == 0, "Water entered booster tank");
        grow.fill(0, "mhera:fertilizer_slurry", 100, false);
        charge(grow, 28800);
        run(level, grow, 1, 1800);
        test(
                grow.item(2).is(WorkshopPlatform.itemStack("farmersdelight:rich_soil", 1).getItem())
                        && grow.item(2).getCount() == 2
                        && grow.amount(0) == 0
                        && grow.energy.stored() == 0,
                "Rich soil");
        breedingKitchen(level, pos.east());
        int count = 0;
        for (var recipe : data.liquids().values()) {
            if (recipe.source().isEmpty()) continue;
            String path =
                    switch (recipe.type()) {
                        case "juice" -> "juicer";
                        case "sauce" -> "food_processor";
                        case "porridge" -> "porridge_cooker";
                        default -> throw new IllegalArgumentException(recipe.type());
                    };
            var site = pos.east();
            level.removeBlock(site, false);
            var node = machine(level, site, path);
            var cost = data.machines().get("cvera:" + path);
            var input = WorkshopPlatform.itemStack(recipe.source(), recipe.count());
            test(
                    !input.isEmpty() && node.put(0, input).isEmpty(),
                    "Food admission " + recipe.source());
            if (recipe.waterMb() > 0) node.fill(0, WATER, recipe.waterMb(), false);
            charge(node, cost.ticks() * cost.fePerTick());
            run(level, node, 1, cost.ticks());
            int tank = recipe.type().equals("sauce") ? 0 : 1;
            test(
                    node.item(0).isEmpty()
                            && node.fluid(tank).equals(recipe.fluid())
                            && node.amount(tank) == recipe.amountMb()
                            && node.energy.stored() == 0,
                    "Processing " + recipe.fluid());
            if (!recipe.remainder().isEmpty()) {
                var left = node.item(tank == 0 ? 2 : 1);
                test(
                        left.is(WorkshopPlatform.itemStack(recipe.remainder(), 1).getItem())
                                && left.getCount() == recipe.count(),
                        "Remainder " + recipe.source());
            }
            if (recipe.type().equals("porridge")) {
                // The west liquid outlet must work even when item output on that face is blocked.
                test(
                        MachineAccess.set(
                                        node,
                                        MachineAccess.Channel.ITEM,
                                        3,
                                        MachineAccess.Mode.BLOCKED.ordinal())
                                && !MachineAccess.allowsOutput(node, Direction.WEST),
                        "Independent bowl outlet");
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOWL));
                player.setPos(site.getX() + .5, site.getY(), site.getZ() - .5);
                test(
                        MachineBlock.interact(
                                level, site, player, InteractionHand.MAIN_HAND, Direction.WEST),
                        "Bowl interaction");
                var bowl = player.getMainHandItem();
                test(
                        bowl.is(WorkshopPlatform.itemStack(recipe.filled(), 1).getItem())
                                && node.amount(1) == 250,
                        "Porridge portion");
                player.getFoodData().setFoodLevel(10);
                test(bowl.finishUsingItem(level, player).is(Items.BOWL), "Porridge bowl return");
            }
            count++;
        }
        var mill = machine(level, pos.south(), "food_processor");
        mill.mode = 1;
        mill.put(0, new ItemStack(Items.WHEAT));
        charge(mill, 2400);
        run(level, mill, 1, 100);
        test(mill.item(1).is(Content.item("wheat_flour")), "Wheat flour");
        var kegs = machine(level, pos.east(2), "iron_barrel");
        kegs.batches = 4;
        test(
                kegs.put(0, WorkshopPlatform.itemStack("cvera:grape", 17)).getCount() == 1,
                "Iron barrel input limit");
        test(kegs.put(1, new ItemStack(Items.APPLE)).getCount() == 1, "Mixed recipes");
        test(kegs.fill(0, WATER, 4100, false) == 4000, "Iron barrel water limit");
        test(kegs.put(3, new ItemStack(Items.GLASS_BOTTLE, 16)).isEmpty(), "Empty bottles");
        run(level, kegs, 1, 4500);
        test(
                kegs.item(5).getCount() == 16
                        && kegs.item(5)
                                .is(
                                        WorkshopPlatform.itemStack(
                                                        "cvera:bottle/wine/red_wine/young", 1)
                                                .getItem())
                        && kegs.item(3).isEmpty()
                        && !kegs.batch.busy(),
                "Four batches");
        player.getFoodData().setFoodLevel(20);
        var attack = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        var drink = WorkshopPlatform.itemStack("cvera:bottle/wine/red_wine/reserve", 1);
        test(
                drink.finishUsingItem(level, player).is(Items.GLASS_BOTTLE)
                        && Math.abs(player.getAttributeValue(Attributes.ATTACK_DAMAGE) - attack - 1)
                                < .001,
                "Wine attribute");
        var next = WorkshopPlatform.itemStack("cvera:bottle/wine/wheat_beer/young", 1);
        test(player.getCooldowns().isOnCooldown(next.getItem()), "Wine cooldown");
        player.removeAllEffects();
        test(
                Math.abs(player.getAttributeValue(Attributes.ATTACK_DAMAGE) - attack) < .001,
                "Stale modifier");
        LogUtils.getLogger()
                .info(
                        "CVERA PROCESS OK {} liquids, six bowl returns, dry mill, rich soil, {} distillations, {} rectifications, wine cooldown and modifiers",
                        count,
                        data.stills().size(),
                        com.cultivera.cvera.cellar.IndustrialBrewing.PASSES.size());
    }
}
