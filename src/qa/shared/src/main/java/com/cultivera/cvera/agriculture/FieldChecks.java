package com.cultivera.cvera.agriculture;

import com.cultivera.cvera.Content;
import com.cultivera.cvera.cellar.WineData;
import com.machinera.mhera.api.crop.CropLineage;
import com.machinera.mhera.api.crop.minecraft.CropAccess;
import com.machinera.mhera.api.crop.minecraft.CropFrameAccess;
import com.machinera.mhera.api.crop.minecraft.CropSeedAccess;
import com.machinera.mhera.api.crop.minecraft.CropSeedAccess.Seed;
import com.machinera.mhera.api.crop.minecraft.FieldAccess;
import com.mojang.logging.LogUtils;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.AABB;

/**
 * Exercises live crop blocks, seed-bag transfers and the host's ordinary-field machine callback.
 */
public final class FieldChecks {
    private FieldChecks() {}

    private record Case(String mother, String donor, Block floor, Block roof, String child) {}

    /** Shared by the five base installations and the optional-kitchen server fixture. */
    public static void run(ServerLevel world, BlockPos at, Player player) {
        var hand = player.getMainHandItem();
        var off = player.getOffhandItem();
        boolean sneak = player.isShiftKeyDown();
        player.setShiftKeyDown(false);
        try {
            var cases =
                    List.of(
                            new Case("corn", "cvera:sorghum", Blocks.CLAY, null, "pearl_millet"),
                            new Case(
                                    "sorghum",
                                    "cvera:corn",
                                    Blocks.SANDSTONE,
                                    null,
                                    "honey_sorghum"),
                            new Case(
                                    "grape",
                                    "cvera:hops",
                                    Blocks.DIRT,
                                    Blocks.OAK_LEAVES,
                                    "dewberry"),
                            new Case(
                                    "grape",
                                    "cvera:hops",
                                    Blocks.DIRT,
                                    Blocks.GLASS,
                                    "golden_hops"),
                            new Case("flax", "mhera:flax", Blocks.HONEY_BLOCK, null, "honey_flax"),
                            new Case("flax", "mhera:flax", Blocks.HAY_BLOCK, null, "long_flax"),
                            new Case("grape", "mhera:shining", Blocks.GLASS, null, "lantern_fruit"),
                            new Case(
                                    "grape",
                                    "mhera:shining",
                                    Blocks.AMETHYST_BLOCK,
                                    null,
                                    "moon_grape"));
            for (var scenario : cases) branch(world, at, player, scenario);
            for (String name : FieldVarieties.FOUNDERS) {
                var scenario = new Case(name, "cvera:" + name, Blocks.DIRT, null, name);
                branch(world, at, player, scenario);
            }
            ordinaryHarvest(world, at);
            flavorSelection(world, at);
            wildPollen(world, at, player);
            selections(world, at, player);
            tape(world, at, player);
            lamp(world, at, player);
            LogUtils.getLogger()
                    .info(
                            "CVERA FIELD OK 13 crops, 8 crosses, 4 frame donors, 39 generations, root NBT, tape and hanging fruit");
        } finally {
            player.setItemInHand(InteractionHand.MAIN_HAND, hand);
            player.setItemInHand(InteractionHand.OFF_HAND, off);
            player.setShiftKeyDown(sneak);
            clear(world, at);
            clear(world, at.east(3));
        }
    }

    private static void check(boolean ok, String details) {
        if (!ok) throw new IllegalStateException("Field breeding: " + details);
    }

    private static void clear(ServerLevel world, BlockPos pos) {
        world.removeBlock(pos, false);
        world.removeBlock(pos.above(), false);
        world.removeBlock(pos.above(2), false);
        world.removeBlock(pos.north(), false);
        world.removeBlock(pos.below(), false);
        world.removeBlock(pos.below(2), false);
        drops(world, pos);
    }

    private static List<ItemStack> drops(ServerLevel world, BlockPos pos) {
        var entities = world.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(0.8));
        var items = entities.stream().map(e -> e.getItem().copy()).toList();
        entities.forEach(ItemEntity::discard);
        return items;
    }

    private static void place(ServerLevel world, BlockPos pos, String id, int age) {
        clear(world, pos);
        world.setBlockAndUpdate(pos.below(), Blocks.FARMLAND.defaultBlockState());
        var crop = Fields.plant(id);
        world.setBlockAndUpdate(pos, crop.defaultBlockState().setValue(CropBlock.AGE, age));
        if (crop.vine) world.setBlockAndUpdate(pos.north(), Blocks.OAK_FENCE.defaultBlockState());
        if (crop.tall && age >= 4)
            world.setBlockAndUpdate(
                    pos.above(), world.getBlockState(pos).setValue(FieldCrop.TOP, true));
    }

    private static void frame(ServerLevel world, BlockPos pos, ItemStack bag, Seed expected) {
        clear(world, pos);
        world.setBlockAndUpdate(pos.below(), Blocks.FARMLAND.defaultBlockState());
        check(CropFrameAccess.place(world, pos, "mhera:crop_stick", false), "frame placement");
        var plan = CropAccess.planPlant(world, pos, bag).orElseThrow();
        check(plan.commit() && bag.isEmpty() && !plan.commit(), "frame transfer " + expected);
        var plot = CropAccess.inspect(world, pos).orElseThrow();
        check(
                plot.speciesId().equals(expected.speciesId())
                        && plot.genome().equals(expected.genome())
                        && plot.scan() == expected.scan(),
                "lost frame genes " + expected);
    }

    private static void click(ServerLevel world, BlockPos pos, Player player, ItemStack held) {
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        check(
                FieldActions.use(world, player, InteractionHand.MAIN_HAND, pos, Direction.UP),
                "missed interaction with " + world.getBlockState(pos) + " holding " + held);
    }

    private static void ordinaryHarvest(ServerLevel world, BlockPos at) {
        for (String name : FieldVarieties.FOUNDERS) {
            String id = "cvera:" + name;
            place(world, at, id, 7);
            var crop = Fields.plant(id);
            var products = FieldAccess.planHarvest(world, at).orElseThrow();
            var output = products.outputs();
            var profile = com.cultivera.cvera.catalog.Catalogs.server().crops().get(id + "_crop");
            var total =
                    output.stream()
                            .filter(stack -> stack.is(Content.item(name)))
                            .mapToInt(ItemStack::getCount)
                            .sum();
            int retained = profile.produce().equals(profile.seed()) && !crop.vine ? 1 : 0;
            check(
                    total >= profile.min() - retained && total <= profile.max() - retained,
                    "plain crop replant cost " + name);
            if (!crop.vine && retained == 0) {
                int seeds =
                        output.stream()
                                .filter(
                                        stack ->
                                                stack.is(Content.item(profile.seed().substring(6))))
                                .mapToInt(ItemStack::getCount)
                                .sum();
                check(
                        seeds >= profile.seedMin() - 1 && seeds <= profile.seedMax() - 1,
                        "plain seed reserve " + name);
            }
            check(
                    products.costFe() == 124 && products.commit() && !products.commit(),
                    "plain crop single commit " + name);
            check(
                    world.getBlockState(at).getValue(CropBlock.AGE) == (crop.vine ? 4 : 0),
                    "plain regrowth " + name);
            if (crop.tall) check(world.isEmptyBlock(at.above()), "plain upper segment " + name);
        }
    }

    private static void flavorSelection(ServerLevel world, BlockPos pos) {
        for (String name :
                java.util.stream.Stream.concat(
                                FieldVarieties.FOUNDERS.stream(), FieldVarieties.HYBRIDS.stream())
                        .toList()) {
            String id = "cvera:" + name;
            if (!FieldVarieties.flavored(id)) continue;
            var plain = FieldRoot.ordinary(id);
            for (int branch : List.of(1, 2)) {
                place(world, pos, id, 7);
                world.setBlockAndUpdate(
                        pos.below(2),
                        (branch == 1 ? Blocks.MOSS_BLOCK : Blocks.HONEY_BLOCK).defaultBlockState());
                var field = FieldCrop.data(world, pos);
                check(
                        "marked"
                                .equals(
                                        FieldActions.pollinate(
                                                world,
                                                pos,
                                                world.getBlockState(pos),
                                                Fields.plant(id),
                                                field,
                                                plain,
                                                plain)),
                        "same-species pollination " + name);
                var selected = FieldRoot.decode(field.value("child"));
                check(
                        selected != null
                                && CropLineage.flavor(selected.genome()) == branch
                                && CropLineage.progress(selected.genome(), CropLineage.FLAVOR) == 0,
                        "flavor selection " + name + " " + branch);
                clear(world, pos);
            }
        }
    }

    private static void wildPollen(ServerLevel world, BlockPos at, Player player) {
        var brush = new ItemStack(Content.item("silk_brush"));
        for (var name : FieldVarieties.FOUNDERS) {
            clear(world, at);
            world.setBlockAndUpdate(at.below(), Blocks.DIRT.defaultBlockState());
            var wild = Fields.wildPlant("cvera:" + name);
            world.setBlockAndUpdate(at, wild.defaultBlockState());
            player.setShiftKeyDown(true);
            click(world, at, player, brush);
            player.setShiftKeyDown(false);
            check(
                    FieldTool.sample(brush).speciesId().equals("cvera:" + name)
                            && FieldTool.remaining(brush) == 4
                            && world.getBlockState(at).is(wild),
                    "wild pollen " + name);
            click(world, at, player, brush);
            check(FieldTool.remaining(brush) == 4, "wild plant accepted pollen");
        }
        for (var name : FieldVarieties.HYBRIDS)
            check(Fields.wildPlant("cvera:" + name) == null, "wild hybrid " + name);
        for (int n = 3; n >= 0; n--) {
            place(world, at, "cvera:corn", 7);
            click(world, at, player, brush);
            check(
                    FieldTool.remaining(brush) == n && FieldCrop.data(world, at).pending(),
                    "upgraded brush did not spend one dose");
        }
    }

    private static void matureFrame(ServerLevel world, BlockPos at) {
        var plot = CropAccess.inspect(world, at).orElseThrow();
        int max = CropSeedAccess.catalog().species(plot.speciesId()).maxAge();
        var random = RandomSource.create(1905L);
        for (int n = 0; n < 400 && plot.age() < max; n++) {
            world.getBlockState(at).randomTick(world, at, random);
            plot = CropAccess.inspect(world, at).orElseThrow();
        }
        check(plot.age() == max, "unripe frame " + plot.speciesId());
    }

    private static Seed select(ServerLevel world, BlockPos a, Seed stock) {
        var middle = a.west();
        var b = a.west(2);
        for (int stage = 1; stage <= CropLineage.GENERATIONS; stage++) {
            // A second, identical parent represents a backup. It must carry no extra progress.
            frame(world, b, CropSeedAccess.create(stock), stock);
            matureFrame(world, a);
            matureFrame(world, b);
            clear(world, middle);
            world.setBlockAndUpdate(middle.below(), Blocks.FARMLAND.defaultBlockState());
            check(CropFrameAccess.place(world, middle, "mhera:crop_stick", true), "crossing frame");
            // A reproducible roll with no negative mutation tests a continuous selected line.
            world.getBlockState(middle).randomTick(world, middle, RandomSource.create(8L));
            var child = CropAccess.inspect(world, middle).orElseThrow();
            check(
                    stock.speciesId().equals(child.speciesId())
                            && CropLineage.progress(child.genome(), CropLineage.FORM) == stage,
                    "selection on the frame " + child);
            if (FieldVarieties.flavored(stock.speciesId())) {
                check(
                        CropLineage.progress(child.genome(), CropLineage.FLAVOR) == stage,
                        "frame flavor stability " + child);
            }
            matureFrame(world, middle);
            world.destroyBlock(middle, true);
            var harvest = drops(world, middle);
            if (FieldVarieties.flavored(stock.speciesId())) {
                var note =
                        FieldVarieties.flavor(
                                stock.speciesId(), CropLineage.flavor(child.genome()));
                check(
                        !note.isEmpty()
                                && harvest.stream().anyMatch(s -> note.equals(WineData.flavor(s))),
                        "frame product flavor " + child);
            }
            var bags =
                    harvest.stream().filter(item -> CropSeedAccess.read(item).isPresent()).toList();
            check(bags.size() == 1, "frame returned " + bags.size() + " seed bags");
            stock = CropSeedAccess.read(bags.get(0)).orElseThrow();
            check(stock.genome().equals(child.genome()), "harvest lost frame genes");
            clear(world, a);
            clear(world, b);
            clear(world, middle);
            if (stage < CropLineage.GENERATIONS) frame(world, a, bags.get(0), stock);
        }
        return stock;
    }

    private static void branch(ServerLevel world, BlockPos at, Player player, Case scenario) {
        var donor = at.east(3);
        String id = "cvera:" + scenario.mother();
        var crop = Fields.plant(id);
        place(world, at, id, 7);
        if (scenario.donor().startsWith("mhera:")) {
            var base = FieldRoot.ordinary(scenario.donor());
            frame(world, donor, CropSeedAccess.create(base), base);
            matureFrame(world, donor);
        } else place(world, donor, scenario.donor(), 7);
        var brush = new ItemStack(Content.item("pollination_brush"));
        click(world, donor, player, brush);
        check(FieldTool.remaining(brush) == 1, "empty brush " + scenario);
        var point = crop.tall ? at.above() : at;
        if (!scenario.donor().equals(id)) {
            player.setItemInHand(InteractionHand.OFF_HAND, brush);
            click(
                    world,
                    point,
                    player,
                    com.machinera.mhera.industrial.WorkshopPlatform.itemStack(
                            "mhera:cropnalyzer", 1));
            check(
                    FieldTool.remaining(brush) == 1 && !FieldCrop.data(world, at).pending(),
                    "hint spent pollen");
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            click(world, point, player, brush);
            check(
                    FieldTool.remaining(brush) == 1 && !FieldCrop.data(world, at).pending(),
                    "bad environment spent pollen");
        }
        world.setBlockAndUpdate(at.below(2), scenario.floor().defaultBlockState());
        if (scenario.roof() != null) {
            world.setBlockAndUpdate(at.above(2), scenario.roof().defaultBlockState());
            world.removeBlock(at.north(), false);
            click(world, point, player, brush);
            check(
                    FieldTool.remaining(brush) == 1 && !FieldCrop.data(world, at).pending(),
                    "missing fence spent pollen");
            world.setBlockAndUpdate(at.north(), Blocks.OAK_FENCE.defaultBlockState());
        }
        click(world, point, player, brush);
        var root = FieldCrop.data(world, at);
        var child = FieldRoot.decode(root.value("child"));
        String recorded = root.value("condition");
        check(
                root.pending()
                        && FieldTool.remaining(brush) == 0
                        && child != null
                        && child.speciesId().equals("cvera:" + scenario.child())
                        && CropLineage.progress(child.genome(), CropLineage.FORM) == 0,
                "wrong branch " + scenario);
        check(FieldAccess.planHarvest(world, at).isEmpty(), "machine stole a marked mother");
        click(world, donor, player, brush);
        click(world, point, player, brush);
        check(
                FieldTool.remaining(brush) == 1
                        && child.equals(FieldRoot.decode(root.value("child"))),
                "second pollination overwrote the reserved child");
        FieldStateProbe.reload(world, root);
        check(
                FieldRoot.decode(FieldCrop.data(world, at).value("child")).equals(child),
                "rerolled pending child");
        click(world, point, player, ItemStack.EMPTY);
        var items = drops(world, at);
        check(
                items.size() == 1 && CropSeedAccess.read(items.get(0)).orElseThrow().equals(child),
                "pollinated crop must give one seed, got " + items);
        check(
                world.getBlockState(at).getValue(CropBlock.AGE) == (crop.vine ? 4 : 0)
                        && (!crop.tall || world.isEmptyBlock(at.above())),
                "orphan top or uprooted vine " + scenario);
        frame(world, donor, items.get(0), child);
        var chosen = select(world, donor, child);
        check(FieldRoot.stable(chosen), "selection failed " + scenario);
        String target = chosen.speciesId();
        clear(world, at);
        world.setBlockAndUpdate(at.below(), Blocks.FARMLAND.defaultBlockState());
        var rejected = CropSeedAccess.create(child);
        click(world, at.below(), player, rejected);
        check(!rejected.isEmpty() && world.isEmptyBlock(at), "unstable bag bypassed selection");
        click(world, at.below(), player, CropSeedAccess.create(chosen));
        var field = Fields.plant(target);
        var data = FieldStateProbe.reload(world, FieldCrop.data(world, at));
        check(
                data != null && data.stock(target).equals(chosen),
                "stock changed on return " + scenario);
        if (field.vine) world.setBlockAndUpdate(at.north(), Blocks.OAK_FENCE.defaultBlockState());
        grow(world, at, field);
        if (field.tall)
            check(FieldAccess.planHarvest(world, at.above()).isEmpty(), "upper-half duplication");
        click(world, at, player, new ItemStack(Items.SHEARS));
        var backup = drops(world, at);
        if (target.equals("cvera:lantern_fruit")) {
            check(
                    backup.size() == 1 && backup.get(0).is(Content.item(HangingFruit.ID)),
                    "failed to shear whole bunch");
        } else
            check(
                    backup.size() == 1
                            && CropSeedAccess.read(backup.get(0)).orElseThrow().equals(chosen),
                    "backup altered the mother " + scenario);
        check(data.stock(target).equals(chosen), "mother consumed by backup");
        grow(world, at, field);
        if (target.equals("cvera:grape") && CropLineage.form(target, chosen.genome()) == 2)
            data.mature(world.getGameTime() - FieldRoot.LATE_TICKS);
        var preview = FieldAccess.planHarvest(world, at).orElseThrow();
        var duplicate = FieldAccess.planHarvest(world, at).orElseThrow();
        check(preview.costFe() == 124 && duplicate.costFe() == 124, "incorrect harvesting charge");
        var first = preview.outputs().get(0);
        int form = CropLineage.form(target, chosen.genome());
        String expected = FieldVarieties.product(target, form, true, target);
        String note = FieldVarieties.flavor(target, CropLineage.flavor(chosen.genome()));
        check(
                note.equals(WineData.flavor(first)) && WineData.wood(first).isEmpty(),
                "field harvest lost selected flavor " + target);
        check(
                first.is(Content.item(expected.substring(6))),
                "wrong field product " + target + " " + first);
        check(
                first.getCount() == duplicate.outputs().get(0).getCount()
                        && field.isMaxAge(world.getBlockState(at)),
                "a full machine rerolled or committed a preview");
        check(
                preview.commit()
                        && !duplicate.commit()
                        && !preview.commit()
                        && data.stock(target).equals(chosen),
                "machine did not reserve the same stock");
        check(FieldAccess.planHarvest(world, at).isEmpty(), "double harvest");
        var restored = FieldStateProbe.reload(world, data);
        check(
                restored.harvests() == 2 && restored.stock(target).equals(chosen),
                "harvest count or stable stock changed on load");
        grow(world, at, field);
        world.destroyBlock(field.tall ? at.above() : at, true);
        var broken = drops(world, at);
        check(
                world.isEmptyBlock(at)
                        && broken.stream()
                                        .filter(item -> CropSeedAccess.read(item).isPresent())
                                        .count()
                                == 1
                        && broken.stream()
                                .anyMatch(
                                        item ->
                                                CropSeedAccess.read(item)
                                                        .orElse(child)
                                                        .equals(chosen)),
                "break lost the mother or duplicated it " + broken);
        LogUtils.getLogger()
                .info(
                        "CVERA LINE OK mother={} pollen={} condition={} child={} form={} generations={} produce={} count={} costFe={}",
                        id,
                        scenario.donor(),
                        recorded.isEmpty() ? "same" : recorded,
                        target,
                        form,
                        CropLineage.GENERATIONS,
                        expected,
                        first.getCount(),
                        preview.costFe());
    }

    private static void grow(ServerLevel world, BlockPos pos, FieldCrop crop) {
        for (int j = 0; j < 5; j++)
            crop.performBonemeal(world, world.getRandom(), pos, world.getBlockState(pos));
        check(crop.isMaxAge(world.getBlockState(pos)), "bonemeal failed " + crop.id());
    }

    private static Seed stable(String id, int form) {
        var genes = new java.util.TreeMap<>(FieldRoot.ordinary(id).genome().values());
        genes.put(CropLineage.FORM, "" + form);
        for (String trait : List.of("growth", "resistance", "gain", "form"))
            genes.put("mhera:" + trait + "_steps", "" + CropLineage.GENERATIONS);
        return new Seed(id, new com.machinera.mhera.api.crop.CropGenome(genes), 4);
    }

    private static void selections(ServerLevel world, BlockPos at, Player player) {
        for (String name : FieldVarieties.FOUNDERS) {
            String id = "cvera:" + name;
            for (int form : List.of(1, 2)) {
                place(world, at, id, 7);
                var stock = stable(id, form);
                var root = FieldCrop.data(world, at);
                root.plant(stock);
                if (name.equals("grape") && form == 2) {
                    root.mature(world.getGameTime());
                    check(
                            FieldAccess.planHarvest(world, at).isEmpty(),
                            "machine picked late grapes too early");
                    root.mature(world.getGameTime() - FieldRoot.LATE_TICKS);
                }
                var plan = FieldAccess.planHarvest(world, at).orElseThrow();
                var key = FieldVarieties.product(id, form, true, id);
                var item = plan.outputs().get(0);
                check(
                        item.is(Content.item(key.substring(6)))
                                && CropSeedAccess.read(item).isEmpty(),
                        "wrong food identity " + item);
                var crop = Fields.plant(id);
                var delayed = FieldAccess.planHarvest(world, at).orElseThrow();
                check(
                        crop.mark(world, at, world.getBlockState(at), FieldRoot.PROTECTED),
                        "could not protect");
                check(
                        !plan.commit() && FieldAccess.planHarvest(world, at).isEmpty(),
                        "protected parent consumed");
                check(
                        crop.mark(world, at, world.getBlockState(at), FieldRoot.PRODUCTION)
                                && !delayed.commit(),
                        "old reservation survived a role change");
                check(
                        crop.mark(world, at, world.getBlockState(at), FieldRoot.SEED),
                        "could not mark for seed");
                var seedPlan = FieldAccess.planHarvest(world, at).orElseThrow();
                check(
                        seedPlan.costFe() == 124
                                && seedPlan.outputs().size() == FieldVarieties.seeds(id, form)
                                && seedPlan.outputs().stream()
                                        .allMatch(
                                                s ->
                                                        CropSeedAccess.read(s)
                                                                .orElseThrow()
                                                                .equals(stock))
                                && seedPlan.commit()
                                && !seedPlan.commit(),
                        "batch changed stock " + id);
                check(FieldCrop.data(world, at).stock(id).equals(stock), "missing mother");
            }
        }
    }

    private static void tape(ServerLevel world, BlockPos pos, Player player) {
        var seed = stable("cvera:long_flax", 1);
        var tool = new ItemStack(Content.item("seed_tape"));
        var direction = player.getDirection();
        for (int i = 0; i < 3; i++) {
            var site = pos.relative(direction, i);
            clear(world, site);
            world.setBlockAndUpdate(site.below(), Blocks.FARMLAND.defaultBlockState());
        }
        player.setShiftKeyDown(true);
        for (int i = 0; i < 3; i++) {
            player.setItemInHand(InteractionHand.OFF_HAND, CropSeedAccess.create(seed));
            click(world, pos.below(), player, tool);
        }
        var foreign = CropSeedAccess.create(stable("cvera:long_flax", 2));
        player.setItemInHand(InteractionHand.OFF_HAND, foreign);
        click(world, pos.below(), player, tool);
        check(!foreign.isEmpty() && FieldTool.remaining(tool) == 3, "tape mixed seed lines");
        player.setShiftKeyDown(false);
        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        world.setBlockAndUpdate(pos.relative(direction), Blocks.STONE.defaultBlockState());
        click(world, pos.below(), player, tool);
        check(
                FieldTool.remaining(tool) == 1
                        && world.getBlockState(pos.relative(direction)).is(Blocks.STONE)
                        && FieldCrop.data(world, pos.relative(direction, 2))
                                .stock(seed.speciesId())
                                .equals(seed),
                "tape charged for an occupied site");
        for (int i = 0; i < 3; i++) clear(world, pos.relative(direction, i));
    }

    /** Plant one complete row and leave the same space free for a repeat check. */
    public static void fullRow(ServerLevel world, BlockPos pos, Player player) {
        var tool = new ItemStack(Content.item("seed_tape"));
        FieldTool.fill(tool, stable("cvera:long_flax", 1), 16);
        var direction = player.getDirection();
        var held = player.getMainHandItem();
        boolean sneak = player.isShiftKeyDown();
        try {
            player.setShiftKeyDown(false);
            for (int i = 0; i < 16; i++) {
                var site = pos.relative(direction, i);
                world.setBlockAndUpdate(site, Blocks.AIR.defaultBlockState());
                world.setBlockAndUpdate(site.below(), Blocks.FARMLAND.defaultBlockState());
            }
            click(world, pos.below(), player, tool);
            check(FieldTool.remaining(tool) == 0, "Full tape was not spent");
            for (int i = 0; i < 16; i++)
                check(
                        FieldCrop.data(world, pos.relative(direction, i)) != null,
                        "Missing plant " + i);
        } finally {
            player.setShiftKeyDown(sneak);
            player.setItemInHand(InteractionHand.MAIN_HAND, held);
            for (int i = 0; i < 16; i++) {
                var site = pos.relative(direction, i);
                world.removeBlock(site, false);
                world.removeBlock(site.below(), false);
            }
        }
    }

    private static void lamp(ServerLevel world, BlockPos pos, Player player) {
        var block = ((net.minecraft.world.item.BlockItem) Content.item(HangingFruit.ID)).getBlock();
        world.setBlockAndUpdate(pos.above(), Blocks.STONE.defaultBlockState());
        world.setBlockAndUpdate(pos, block.defaultBlockState());
        for (int n = 4; n > 0; n--) {
            click(world, pos, player, ItemStack.EMPTY);
            var state = world.getBlockState(pos);
            check(
                    state.getValue(HangingFruit.BERRIES) == n - 1
                            && Block.getDrops(state, world, pos, null).stream()
                                            .mapToInt(ItemStack::getCount)
                                            .sum()
                                    == n - 1,
                    "hanging fruit duplication");
        }
        check(drops(world, pos).stream().mapToInt(ItemStack::getCount).sum() == 4, "fruit count");
        world.removeBlock(pos.above(), false);
        check(world.getBlockState(pos).isAir(), "unsupported fruit");
    }
}
