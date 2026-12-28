package com.cultivera.cvera.machine;

import static com.cultivera.cvera.machine.FarmChecks.test;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

import com.machinera.mhera.api.crop.CropGenome;
import com.machinera.mhera.api.crop.CropLineage;
import com.machinera.mhera.api.crop.PlotSnapshot;
import com.machinera.mhera.api.crop.minecraft.CropAccess;
import com.machinera.mhera.api.crop.minecraft.CropFrameAccess;
import com.machinera.mhera.api.crop.minecraft.CropSeedAccess;
import com.machinera.mhera.api.crop.minecraft.CropSeedAccess.Seed;
import com.machinera.mhera.industrial.WorkshopPlatform;
import com.machinera.mhera.power.FeItems;
import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Exercise native frame, hand and menu actions against the server's advancement records. */
final class FrameProgressChecks {
    private static final String ROOT = "mhera:industry/crops/";
    private static final String FRAME = "mhera:crop_stick";
    private static final Set<String> METALS =
            Set.of(
                    "mhera:cyprium",
                    "mhera:stagnium",
                    "mhera:ferru",
                    "mhera:plumbiscus",
                    "mhera:aurelia");
    private final ServerLevel world;
    private final BlockPos center;
    private final ServerPlayer player;

    private FrameProgressChecks(ServerLevel world, BlockPos center, ServerPlayer player) {
        this.world = world;
        this.center = center;
        this.player = player;
    }

    static void run(ServerLevel world, BlockPos pos, ServerPlayer player) {
        var checks = new FrameProgressChecks(world, pos.above(32), player);
        var inventory = player.getInventory();
        var original = new ItemStack[inventory.getContainerSize()];
        for (int i = 0; i < original.length; i++) original[i] = inventory.getItem(i).copy();
        var start = player.position();
        boolean sneaking = player.isShiftKeyDown();
        try {
            inventory.clearContent();
            player.setShiftKeyDown(false);
            player.setPos(pos.getX() + .5, checks.center.getY(), pos.getZ() + 2.5);
            checks.discover();
            checks.producer(checks.select());
            checks.harvest();
            LogUtils.getLogger()
                    .info(
                            "CVERA FRAME PROGRESS OK 33 discoveries, 5 metals, selection, shear, scan, producer pickup, diamond forms and stored tears");
        } finally {
            checks.clear();
            for (int i = 0; i < original.length; i++) inventory.setItem(i, original[i]);
            player.setShiftKeyDown(sneaking);
            player.setPos(start.x, start.y, start.z);
        }
    }

    private void expect(String path, int count, int required) {
        var seen = ProgressProbe.count(player, ROOT + path);
        boolean done = ProgressProbe.done(player, ROOT + path);
        test(
                seen == count && done == (count == required),
                "Frame progress "
                        + path
                        + " expected "
                        + count
                        + "/"
                        + required
                        + ", saw "
                        + seen
                        + " done="
                        + done);
    }

    private void single(String path, boolean complete) {
        expect(path, complete ? 1 : 0, 1);
    }

    private void clear() {
        for (var at : List.of(center, center.west(), center.east())) {
            for (int dy = 1; dy >= -2; dy--) world.removeBlock(at.above(dy), false);
        }
        drops().forEach(ItemEntity::discard);
    }

    private List<ItemEntity> drops() {
        return world.getEntitiesOfClass(ItemEntity.class, new AABB(center).inflate(1));
    }

    private static ItemStack item(String id) {
        var stack = WorkshopPlatform.itemStack(id, 1);
        test(!stack.isEmpty(), "Missing frame fixture item " + id);
        return stack;
    }

    private static Block block(String id) {
        return ((BlockItem) item(id).getItem()).getBlock();
    }

    private void click(ItemStack held) {
        player.setItemInHand(MAIN_HAND, held);
        var hit =
                new BlockHitResult(
                        Vec3.atCenterOf(center).add(0, .5, 0), Direction.UP, center, false);
        player.gameMode.useItemOn(player, world, held, MAIN_HAND, hit);
    }

    private void frame(BlockPos at, boolean crossed) {
        world.setBlockAndUpdate(
                at.below(),
                Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7));
        test(CropFrameAccess.place(world, at, FRAME, crossed), "Frame at " + at);
    }

    private void plant(BlockPos at, ItemStack seed) {
        frame(at, false);
        test(
                CropAccess.planPlant(world, at, seed).orElseThrow().commit() && seed.isEmpty(),
                "Plant seed at " + at);
    }

    // Only the supporting parents start ripe. The child always comes from a real crossing tick.
    private void parent(BlockPos at, ItemStack seed) {
        String id = CropSeedAccess.read(seed).orElseThrow().speciesId();
        plant(at, seed);
        int max = CropSeedAccess.catalog().species(id).maxAge();
        world.setBlockAndUpdate(
                at, world.getBlockState(at).setValue(BlockStateProperties.AGE_7, max));
        test(CropAccess.inspect(world, at).orElseThrow().age() == max, "Parent " + id);
    }

    private PlotSnapshot plot() {
        return CropAccess.inspect(world, center).orElseThrow();
    }

    private PlotSnapshot sprout(String species) {
        world.getBlockState(center).randomTick(world, center, RandomSource.create(8L));
        var child = plot();
        test(species.equals(child.speciesId()), "Expected " + species + ", saw " + child);
        // A fixture player may be outside the online player list. Use the normal return visit.
        click(ItemStack.EMPTY);
        return child;
    }

    private void discover() {
        clear();
        parent(center.west(), CropSeedAccess.create("mhera:red_wheat"));
        parent(center.east(), CropSeedAccess.create("mhera:dandelion"));
        world.setBlockAndUpdate(
                center.below(2), block("minecraft:copper_block").defaultBlockState());
        frame(center, true);
        sprout("mhera:cyprium");
        single("crossing", false);
        single("first_hybrid", false);
        expect("catalogue", 0, 33);
        world.removeBlock(center, false);
        world.setBlockAndUpdate(center.below(2), Blocks.STONE.defaultBlockState());
        frame(center, false);
        click(item(FRAME));
        single("crossing", true);
        world.getBlockState(center).randomTick(world, center, RandomSource.create(8L));
        test(plot().speciesId() == null, "Cross succeeded on the wrong substrate");
        single("first_hybrid", false);
        int entries = 0, metals = 0;
        for (var target : CropSeedAccess.catalog().species().values()) {
            if (!target.id().startsWith("mhera:")
                    || !(target.data().get("cross") instanceof Map<?, ?> cross)) continue;
            var pair = (List<?>) cross.get("parents");
            String condition = (String) cross.get("condition");
            for (int repeat = 0;
                    repeat <= (target.id().equals("mhera:cyprium") ? 1 : 0);
                    repeat++) {
                clear();
                parent(center.west(), CropSeedAccess.create((String) pair.get(0)));
                parent(center.east(), CropSeedAccess.create((String) pair.get(1)));
                if (condition.equals("mhera:leaves"))
                    world.setBlockAndUpdate(center.above(), Blocks.OAK_LEAVES.defaultBlockState());
                else if (!condition.equals("mhera:daylight"))
                    world.setBlockAndUpdate(center.below(2), block(condition).defaultBlockState());
                frame(center, false);
                click(item(FRAME));
                if (target.id().equals("mhera:blazereed")) {
                    world.getBlockState(center).randomTick(world, center, RandomSource.create(8L));
                    test(plot().speciesId() == null, "Blazereed before powder");
                    click(new ItemStack(Items.BLAZE_POWDER));
                }
                sprout(target.id());
                if (repeat == 0) {
                    entries++;
                    if (METALS.contains(target.id())) metals++;
                }
                single("first_hybrid", true);
                expect("catalogue", entries, 33);
                expect("five_metals", metals, 5);
            }
        }
        expect("catalogue", 33, 33);
        expect("five_metals", 5, 5);
        single("stable_line", false);
    }

    private void grow() {
        var random = RandomSource.create(1905L);
        int max = CropSeedAccess.catalog().species(plot().speciesId()).maxAge();
        for (int i = 0; i < 400 && plot().age() < max; i++)
            world.getBlockState(center).randomTick(world, center, random);
        test(plot().age() == max, "Frame did not ripen " + plot());
    }

    private ItemStack select() {
        String id = "mhera:sticky_reed";
        var seed = CropSeedAccess.create(id);
        // The same shears and analyzer can process an add-on crop without awarding native goals.
        clear();
        String corn = "cvera:corn";
        var foreign = new Seed(corn, CropSeedAccess.catalog().defaultGenome(corn), 3);
        plant(center, CropSeedAccess.create(foreign));
        grow();
        click(new ItemStack(Items.SHEARS));
        test(plot().age() == 0, "Add-on seed saving did not complete");
        single("save_seed", false);
        var analyzer = item("mhera:cropnalyzer");
        for (int i = 0; i < 12; i++) FeItems.charge(analyzer, 512);
        player.setItemInHand(MAIN_HAND, analyzer);
        player.setItemInHand(OFF_HAND, takeSeed(foreign));
        player.gameMode.useItem(player, world, analyzer, MAIN_HAND);
        test(
                CropSeedAccess.read(player.getOffhandItem()).orElseThrow().scan() == 4,
                "Add-on bag did not scan");
        single("analysis", false);
        player.setItemInHand(OFF_HAND, ItemStack.EMPTY);
        clear();
        plant(center, seed.copy());
        click(new ItemStack(Items.SHEARS));
        single("save_seed", false);
        grow();
        player.setShiftKeyDown(true);
        click(new ItemStack(Items.SHEARS));
        player.setShiftKeyDown(false);
        test(plot().speciesId() == null, "Transplant left its plant behind");
        single("save_seed", false);
        player.getInventory().clearContent();
        for (int step = 1; step <= CropLineage.GENERATIONS; step++) {
            clear();
            parent(center.west(), seed.copy());
            parent(center.east(), seed.copy());
            frame(center, false);
            click(item(FRAME));
            var child = sprout(id);
            boolean stable = step == CropLineage.GENERATIONS;
            test(
                    CropLineage.stable(id, child.genome()) == stable,
                    "Selection " + step + " " + child);
            single("stable_line", stable);
            grow();
            click(new ItemStack(Items.SHEARS));
            single("save_seed", true);
            test(
                    id.equals(plot().speciesId()) && plot().age() == 0,
                    "Seed harvest removed a plant");
            seed = takeSeed(new Seed(id, child.genome(), 0));
        }
        click(analyzer);
        single("analysis", false);
        player.setItemInHand(OFF_HAND, seed);
        for (int i = 1; i <= 5; i++) {
            player.gameMode.useItem(player, world, analyzer, MAIN_HAND);
            test(
                    CropSeedAccess.read(player.getOffhandItem()).orElseThrow().scan()
                            == Math.min(i, 4),
                    "Handheld scan stage " + i);
            single("analysis", i >= 4);
        }
        return player.getOffhandItem().copy();
    }

    private ItemStack takeSeed(Seed expected) {
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (CropSeedAccess.read(inventory.getItem(slot)).filter(expected::equals).isPresent())
                return inventory.removeItem(slot, 1);
        }
        throw new IllegalStateException("Missing saved seed " + expected);
    }

    private void producer(ItemStack stable) {
        clear();
        world.setBlockAndUpdate(center, block("mhera:seed_producer").defaultBlockState());
        var machine = (MenuProvider) world.getBlockEntity(center);
        var menu = machine.createMenu(7, player.getInventory(), player);
        menu.getSlot(0).set(stable.copy());
        test(!menu.quickMoveStack(player, 0).isEmpty(), "Return producer sample");
        single("multiply", false);
        // Start with completed output in the native menu. Only a player taking it qualifies.
        menu.getSlot(3).set(CropSeedAccess.create("mhera:sticky_reed"));
        test(!menu.quickMoveStack(player, 3).isEmpty(), "Unstable output pickup");
        single("multiply", false);
        stable.setCount(4);
        menu.getSlot(3).set(stable);
        single("multiply", false);
        test(
                menu.quickMoveStack(player, 3).getCount() == 4 && !menu.getSlot(3).hasItem(),
                "Stable output quick move");
        single("multiply", true);
    }

    private void cultivar(String id, int form) {
        clear();
        var genes = new HashMap<>(CropSeedAccess.catalog().defaultGenome(id).values());
        genes.put("mhera:growth", "31");
        genes.put(CropLineage.FORM, Integer.toString(form));
        if (id.equals("mhera:diareed"))
            world.setBlockAndUpdate(center.below(2), Blocks.DIAMOND_BLOCK.defaultBlockState());
        plant(center, CropSeedAccess.create(new Seed(id, new CropGenome(genes), 0)));
        if (id.equals("mhera:diareed") && form == 2) {
            click(new ItemStack(Items.WATER_BUCKET));
            click(item("mhera:fertilizer"));
            test(plot().hydration() > 0 && plot().nutrients() > 0, "Crystal cane supplies");
        }
        grow();
    }

    private void pick(Item product, int amount) {
        click(ItemStack.EMPTY);
        var entities = drops();
        int total =
                entities.stream()
                        .map(ItemEntity::getItem)
                        .filter(s -> s.is(product))
                        .mapToInt(ItemStack::getCount)
                        .sum();
        test(total == amount, "Hand harvest " + product + " expected " + amount + ", saw " + total);
        entities.forEach(ItemEntity::discard);
    }

    private void harvest() {
        cultivar("mhera:diareed", 1);
        var machine = CropAccess.planHarvest(world, center).orElseThrow();
        test(machine.commit() && !machine.commit(), "Machine harvest");
        expect("diamond_harvest", 0, 2);
        for (int i = 0; i < 2; i++) {
            grow();
            pick(item("mhera:small_diamond_dust").getItem(), 1);
            expect("diamond_harvest", 1, 2);
        }
        cultivar("mhera:diareed", 2);
        pick(Items.DIAMOND, 1);
        expect("diamond_harvest", 2, 2);
        cultivar("mhera:tearstalks", 2);
        var random = RandomSource.create(92L);
        for (int ticks : List.of(23, 24)) {
            grow();
            for (int i = 0; i < ticks; i++)
                world.getBlockState(center).randomTick(world, center, random);
            pick(Items.GHAST_TEAR, 1 + ticks / 8);
            single("full_tears", ticks == 24);
        }
    }
}
