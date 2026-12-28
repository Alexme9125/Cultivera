package com.cultivera.cvera.agriculture;

import com.cultivera.cvera.Content;
import com.cultivera.cvera.GuideTriggers;
import com.cultivera.cvera.KitchenSounds;
import com.cultivera.cvera.api.CropAdapter;
import com.cultivera.cvera.catalog.Catalogs;
import com.cultivera.cvera.cellar.WineData;
import com.machinera.mhera.api.crop.CropLineage;
import com.machinera.mhera.api.crop.minecraft.CropAccess;
import com.machinera.mhera.api.crop.minecraft.CropSeedAccess;
import com.machinera.mhera.api.crop.minecraft.CropSeedAccess.Seed;
import com.machinera.mhera.api.crop.minecraft.FieldAccess;
import com.machinera.mhera.industrial.WorkshopPlatform;
import com.machinera.mhera.world.MachineAutomation;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** One root, one output batch, one commit. A blocked machine never rerolls its harvest. */
final class FieldHarvest {
    private FieldHarvest() {}

    private enum Kind {
        MACHINE,
        HAND,
        BACKUP,
        BUNCH
    }

    private record Batch(int regrow, List<ItemStack> items) {}

    static Optional<CropAccess.Plan> plan(ServerLevel world, BlockPos pos) {
        if (!world.hasChunkAt(pos)) return Optional.empty();
        var state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof FieldCrop) || state.getValue(FieldCrop.TOP))
            return Optional.empty();
        return Optional.ofNullable(prepare(world, pos.immutable(), state, Kind.MACHINE));
    }

    private static CropAccess.Plan prepare(
            ServerLevel world, BlockPos pos, BlockState observed, Kind kind) {
        if (!(observed.getBlock() instanceof FieldCrop crop)
                || observed.getValue(FieldCrop.TOP)
                || !crop.isMaxAge(observed)
                || world.getBlockState(pos) != observed) return null;
        var root = FieldCrop.data(world, pos);
        if (root == null) return null;
        int mark = observed.getValue(FieldCrop.MARK);
        boolean machine = kind == Kind.MACHINE;
        if (machine && (mark == FieldRoot.PROTECTED || mark == FieldRoot.PENDING || root.pending()))
            return null;
        var stock = root.stock(crop.id());
        if (stock == null || root.bredOrPending() && !FieldRoot.available(stock)) return null;
        boolean late = root.late(world.getGameTime());
        if (machine
                && crop.id().equals("cvera:grape")
                && mark != FieldRoot.SEED
                && CropLineage.form(crop.id(), stock.genome()) == 2
                && !late) return null;
        int regrow = crop.vine ? 4 : 0;
        Batch batch;
        if (kind == Kind.BACKUP) {
            if (!FieldRoot.available(stock)) return null;
            batch = new Batch(regrow, bags(stock, 1));
        } else if (root.pending() || mark == FieldRoot.PENDING) {
            Seed child = FieldRoot.decode(root.value("child"));
            if (!FieldRoot.available(child) || !FieldVarieties.field(child.speciesId()))
                return null;
            batch = new Batch(regrow, bags(child, 1));
        } else if (mark == FieldRoot.SEED) {
            if (!FieldRoot.stable(stock)) return null;
            int copies =
                    FieldVarieties.seeds(crop.id(), CropLineage.form(crop.id(), stock.genome()));
            batch = new Batch(regrow, bags(stock, copies));
        } else if (kind == Kind.BUNCH && crop.id().equals("cvera:lantern_fruit")) {
            batch = new Batch(regrow, List.of(new ItemStack(Content.item(HangingFruit.ID))));
        } else {
            batch = products(world, pos, crop, root, stock, late);
        }
        if (batch == null || batch.items().isEmpty()) return null;
        long time = world.getGameTime();
        long revision = root.revision();
        var catalog = Catalogs.server();
        var genetics = CropSeedAccess.catalog();
        var top = crop.tall ? world.getBlockState(pos.above()) : null;
        return new CropAccess.Plan() {
            private boolean spent;

            @Override
            public CropAccess.Action action() {
                return CropAccess.Action.HARVEST;
            }

            @Override
            public List<ItemStack> outputs() {
                return batch.items().stream().map(ItemStack::copy).toList();
            }

            @Override
            public long costFe() {
                return 124;
            }

            @Override
            public int inputCount() {
                return 0;
            }

            @Override
            public boolean commit() {
                if (spent) return false;
                spent = true;
                return world.getServer().isSameThread()
                        && world.getGameTime() == time
                        && world.hasChunkAt(pos)
                        && world.getBlockState(pos) == observed
                        && (!crop.tall || world.getBlockState(pos.above()) == top)
                        && FieldCrop.data(world, pos) == root
                        && root.revision() == revision
                        && Catalogs.server() == catalog
                        && CropSeedAccess.catalog() == genetics
                        && crop.replant(world, pos, observed, root, batch.regrow());
            }
        };
    }

    static void applyFlavor(String speciesId, int branch, ItemStack product) {
        if (!FieldVarieties.flavored(speciesId)
                || branch == 0
                || !speciesId.equals(FieldVarieties.sourceSpecies(MachineAutomation.id(product))))
            return;
        String flavor = FieldVarieties.flavor(speciesId, branch);
        if (!flavor.isEmpty()) WineData.apply(product, flavor, "");
    }

    static void tooltip(ItemStack product, List<Component> lines) {
        if (product.isEmpty()) return;
        String id = MachineAutomation.id(product);
        if (FieldVarieties.sourceSpecies(id).isEmpty()) return;
        String flavor = WineData.flavor(product);
        if (FieldVarieties.acceptsFlavor(id, flavor)) {
            lines.add(
                    Component.translatable(
                            "tooltip.cvera.flavor",
                            Component.translatable("cvera.flavor." + flavor)));
        }
    }

    private static List<ItemStack> bags(Seed stock, int count) {
        return java.util.stream.IntStream.range(0, count)
                .mapToObj(i -> CropSeedAccess.create(stock))
                .toList();
    }

    private static Batch products(
            ServerLevel world,
            BlockPos pos,
            FieldCrop crop,
            FieldRoot root,
            Seed stock,
            boolean late) {
        var profile = Catalogs.server().crops().get(crop.id() + "_crop");
        if (profile == null) return null;
        var adapter = Catalogs.extensions().crops().get(profile.profile());
        if (adapter == null) return null;
        var cell =
                new CropAdapter.Cell(
                        pos.getX(), pos.getY(), pos.getZ(), profile.block(), crop.getMaxAge());
        if (!adapter.mature(cell, profile)) return null;
        var leave = adapter.replant(cell, profile);
        if (leave.age() < 0 || leave.age() >= crop.getMaxAge()) return null;
        var random =
                new Random(
                        world.getSeed() ^ pos.asLong() ^ (root.harvests() * 0x9e3779b97f4a7c15L));
        var drops = adapter.harvest(cell, profile, random);
        var batch = new ArrayList<ItemStack>();
        int form = CropLineage.form(crop.id(), stock.genome());
        // Bred annuals return the same seed bag straight to the furrow. No untyped
        // seed is issued. Plain annuals spend one physical grain on replanting.
        boolean inPlace = root.bredOrPending() || FieldVarieties.hybridBlock(profile.block());
        boolean reserved = crop.vine || inPlace;
        for (var drop : drops) {
            if (drop.tag() || drop.count() < 1 || drop.count() > 64) return null;
            String key = drop.key();
            int count = drop.count();
            if (key.equals(profile.seed()) && !reserved) {
                reserved = true;
                count--;
            } else if (inPlace && key.equals(profile.seed()) && !key.equals(profile.produce())) {
                continue;
            }
            if (count <= 0) continue;
            if (key.equals(profile.produce())) {
                key = FieldVarieties.product(crop.id(), form, late, key);
                count =
                        FieldVarieties.yieldCount(
                                crop.id(),
                                form,
                                stock.genome().integer("mhera:gain", 1),
                                count,
                                late);
            }
            var item = WorkshopPlatform.itemStack(key, count);
            if (item.isEmpty() || item.getCount() > item.getMaxStackSize()) return null;
            applyFlavor(crop.id(), CropLineage.flavor(stock.genome()), item);
            batch.add(item);
        }
        return reserved ? new Batch(leave.age(), batch) : null;
    }

    static boolean pick(ServerLevel world, BlockPos pos, BlockState state, Player player) {
        return take(world, pos, state, player, Kind.HAND);
    }

    static boolean shear(ServerLevel world, BlockPos pos, BlockState state, Player player) {
        var crop = (FieldCrop) state.getBlock();
        boolean bunch =
                crop.id().equals("cvera:lantern_fruit")
                        && !player.isShiftKeyDown()
                        && state.getValue(FieldCrop.MARK) == FieldRoot.PRODUCTION;
        return take(world, pos, state, player, bunch ? Kind.BUNCH : Kind.BACKUP);
    }

    private static boolean take(
            ServerLevel world, BlockPos pos, BlockState state, Player player, Kind kind) {
        var plan = prepare(world, pos, state, kind);
        if (plan == null) return false;
        var root = FieldCrop.data(world, pos);
        var child = FieldRoot.decode(root.value("child"));
        var pollen = FieldRoot.decode(root.value("pollen"));
        String condition = root.value("condition");
        if (child != null && player == null) return false;
        if (!plan.commit()) return false;
        for (var stack : plan.outputs()) Block.popResource(world, pos, stack);
        if (kind == Kind.BUNCH
                && plan.outputs().stream().anyMatch(s -> s.is(Content.item(HangingFruit.ID))))
            GuideTriggers.award(player, "field/lights_out", "shear");
        if (kind == Kind.HAND && child != null && pollen != null && player != null) {
            String mother = ((FieldCrop) state.getBlock()).id();
            FieldAccess.record(player, mother, pollen.speciesId(), condition, child.speciesId());
            if (!mother.equals(pollen.speciesId())
                    && child.speciesId().startsWith("cvera:")
                    && FieldVarieties.hybridBlock(child.speciesId() + "_crop")) {
                String variety = child.speciesId().substring(6);
                GuideTriggers.award(player, "field/offspring", "done");
                GuideTriggers.award(player, "field/herbarium", variety);
                if (variety.equals("dewberry") || variety.equals("golden_hops"))
                    GuideTriggers.award(player, "brew/flights", variety);
            }
        }
        KitchenSounds.play(world, pos, "harvest");
        return true;
    }

    /** Destruction returns the existing mother once and settles only the current ripe crop. */
    static List<ItemStack> breakDrops(FieldCrop crop, BlockState state, FieldRoot root) {
        var stock = root.stock(crop.id());
        if (stock == null) return List.of();
        var items = new ArrayList<ItemStack>(bags(stock, 1));
        if (!crop.isMaxAge(state)) return items;
        if (root.pending()) {
            var child = FieldRoot.decode(root.value("child"));
            if (child != null) items.add(CropSeedAccess.create(child));
        } else if (root.getLevel() instanceof ServerLevel world && FieldRoot.available(stock)) {
            var batch =
                    products(
                            world,
                            root.getBlockPos(),
                            crop,
                            root,
                            stock,
                            root.late(world.getGameTime()));
            if (batch != null) items.addAll(batch.items());
        }
        return items;
    }
}
