package com.cultivera.cvera.agriculture;

import com.cultivera.cvera.GameBindings;
import com.cultivera.cvera.GuideTriggers;
import com.machinera.mhera.api.crop.CropGenome;
import com.machinera.mhera.api.crop.CropLineage;
import com.machinera.mhera.api.crop.minecraft.CropAccess;
import com.machinera.mhera.api.crop.minecraft.CropSeedAccess;
import com.machinera.mhera.api.crop.minecraft.CropSeedAccess.Seed;
import com.machinera.mhera.industrial.WorkshopPlatform;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * All decisions and deductions run on the server. Clients only suppress the vanilla item action.
 */
final class FieldActions {
    private FieldActions() {}

    private static void tell(Player player, String key, Object... args) {
        GameBindings.overlay(player, FieldTool.message(key, args));
    }

    static boolean use(
            Level level, Player player, InteractionHand hand, BlockPos pos, Direction face) {
        if (player.isSpectator() || !player.mayBuild() || !level.mayInteract(player, pos))
            return false;
        var held = player.getItemInHand(hand);
        var state = level.getBlockState(pos);
        var block = state.getBlock();
        if (block instanceof HangingFruit
                && held.isEmpty()
                && state.getValue(HangingFruit.BERRIES) > 0) {
            if (level instanceof ServerLevel server
                    && HangingFruit.pick(server, pos, state)
                    && state.getValue(HangingFruit.BERRIES) == 1)
                GuideTriggers.award(player, "field/lights_out", "last_fruit");
            return true;
        }
        if (held.getItem() instanceof FieldTool tool && !tool.tape()) {
            if (level instanceof ServerLevel server)
                return brush(server, player, pos, state, held, tool);
            if (block instanceof FieldCrop || block instanceof WildPlant) return true;
            String id = FieldPlatform.name(block);
            return id.equals("mhera:crop_carrier")
                    || id.equals("mhera:crop_stick")
                    || id.startsWith("mhera:") && id.endsWith("_crop");
        }
        if (block instanceof FieldCrop crop) {
            BlockPos root = FieldCrop.root(pos, state);
            if (!level.mayInteract(player, root)) return false;
            var plant = level.getBlockState(root);
            if (!plant.is(crop) || plant.getValue(FieldCrop.TOP)) return false;
            boolean shears = held.is(Items.SHEARS);
            boolean analyze =
                    !held.isEmpty()
                            && held.is(
                                    WorkshopPlatform.itemStack("mhera:cropnalyzer", 1).getItem());
            boolean pick = held.isEmpty() && crop.isMaxAge(plant);
            if (!pick && !shears && !analyze) return false;
            if (level instanceof ServerLevel server) {
                if (analyze) inspect(server, root, plant, crop, player);
                else if (!crop.isMaxAge(plant)) tell(player, "wait");
                else if (!(shears
                        ? FieldHarvest.shear(server, root, plant, player)
                        : FieldHarvest.pick(server, root, plant, player)))
                    tell(player, "unavailable");
            }
            return true;
        }
        if (face != Direction.UP || !farmland(state)) return false;
        if (held.getItem() instanceof FieldTool tool && tool.tape()) {
            if (hand != InteractionHand.MAIN_HAND) return false;
            if (level instanceof ServerLevel server) tape(server, player, pos, held, tool);
            return true;
        }
        if (held.isEmpty()) return false;
        var bag = CropSeedAccess.read(held).orElse(null);
        if (bag == null || !FieldVarieties.field(bag.speciesId())) return false;
        if (level instanceof ServerLevel server) {
            if (!FieldRoot.available(bag)) tell(player, "unavailable");
            else if (!FieldRoot.stable(bag)) tell(player, "stable");
            else if (plant(server, player, pos, bag, held)) {
                if (!player.isCreative()) held.shrink(1);
                GuideTriggers.award(player, "field/return", "done");
            }
        }
        return true;
    }

    private static boolean farmland(BlockState state) {
        return state.is(Blocks.FARMLAND)
                || state.is(BlockTags.create(GameBindings.parse("cvera:rich_farmland")));
    }

    /** A mature plant remains a viable donor after bonemeal skipped the flowering stage. */
    static boolean brush(
            ServerLevel world,
            Player player,
            BlockPos pos,
            BlockState state,
            ItemStack held,
            FieldTool brush) {
        Seed sample = FieldTool.sample(held);
        Seed from;
        String wild = Fields.wild(state.getBlock());
        if (wild != null) {
            if (sample != null && !player.isShiftKeyDown()) {
                tell(player, "wild");
                return true;
            }
            from = FieldRoot.ordinary(wild);
        } else if (state.getBlock() instanceof FieldCrop crop) {
            BlockPos root = FieldCrop.root(pos, state);
            var plant = world.getBlockState(root);
            if (!plant.is(crop)
                    || plant.getValue(FieldCrop.TOP)
                    || !world.mayInteract(player, root)) return false;
            var data = FieldCrop.data(world, root);
            if (data == null) return false;
            if (plant.getValue(CropBlock.AGE) < 4) {
                tell(player, "flower");
                return true;
            }
            from = data.stock(crop.id());
            if (sample != null && !player.isShiftKeyDown()) {
                String hint = pollinate(world, root, plant, crop, data, from, sample);
                if (hint.equals("marked")) {
                    FieldTool.fill(held, sample, FieldTool.remaining(held) - 1);
                    tell(player, "stored", FieldTool.name(sample.speciesId()));
                } else tell(player, hint);
                return true;
            }
        } else {
            var plot = CropAccess.inspect(world, pos).orElse(null);
            if (plot == null) return false;
            var species =
                    plot.speciesId() == null
                            ? null
                            : CropSeedAccess.catalog().species(plot.speciesId());
            if (species == null || species.weed() || plot.age() < species.maxAge()) {
                tell(player, "flower");
                return true;
            }
            from = new Seed(plot.speciesId(), plot.genome(), plot.scan());
        }
        if (!FieldRoot.available(from)) {
            tell(player, "unavailable");
            return true;
        }
        FieldTool.fill(held, from, brush.capacity());
        GuideTriggers.award(player, "field/pollen", "done");
        tell(player, "pollen", FieldTool.name(from.speciesId()), brush.capacity());
        return true;
    }

    /** Freeze donor, branch and child once. Reopening a world cannot reroll an attached seed. */
    static String pollinate(
            ServerLevel world,
            BlockPos pos,
            BlockState plant,
            FieldCrop crop,
            FieldRoot data,
            Seed mother,
            Seed pollen) {
        if (!FieldRoot.available(mother) || !FieldRoot.available(pollen)) return "unavailable";
        if (data.pending() || plant.getValue(FieldCrop.MARK) == FieldRoot.PENDING) return "pending";
        if (plant.getValue(FieldCrop.MARK) == FieldRoot.PROTECTED
                || plant.getValue(FieldCrop.MARK) == FieldRoot.SEED) return "busy";
        var soil = world.getBlockState(pos.below(2));
        var roof = world.getBlockState(pos.above());
        if (roof.isAir()) roof = world.getBlockState(pos.above(2));
        var route =
                FieldVarieties.cross(
                        crop.id(),
                        pollen.speciesId(),
                        FieldPlatform.name(soil.getBlock()),
                        crop.hasFence(world, pos),
                        FieldPlatform.name(roof.getBlock()),
                        roof.is(BlockTags.LEAVES));
        if (!route.matched()) return route.hint();
        var child =
                offspring(
                        route.child(),
                        mother,
                        pollen,
                        world.getRandom()::nextInt,
                        FieldPlatform.name(soil.getBlock()));
        if (!FieldRoot.available(child)) return "unavailable";
        if (!crop.mark(world, pos, plant, FieldRoot.PENDING)) return "pending";
        data.pollinate(pollen, child, route.condition());
        return "marked";
    }

    private static Seed offspring(
            String target,
            Seed mother,
            Seed pollen,
            com.machinera.mhera.api.crop.CropRandom random,
            String substrate) {
        var genes =
                CropLineage.cross(
                        target,
                        mother.speciesId(),
                        mother.genome(),
                        pollen.speciesId(),
                        pollen.genome(),
                        random,
                        FieldVarieties.flavored(target) ? substrate : null);
        // Sexually produced field seed starts a candidate line. Only frame selection
        // advances its independent stabilization counters.
        var values = new TreeMap<>(genes.values());
        values.replaceAll(
                (key, value) -> key.startsWith("mhera:") && key.endsWith("_steps") ? "0" : value);
        return new Seed(target, new CropGenome(values), 0);
    }

    private static void inspect(
            ServerLevel world, BlockPos pos, BlockState plant, FieldCrop crop, Player player) {
        var root = FieldCrop.data(world, pos);
        if (root == null) return;
        var stock = root.stock(crop.id());
        if (!FieldRoot.available(stock)) {
            tell(player, "unavailable");
            return;
        }
        int mode = plant.getValue(FieldCrop.MARK);
        if (player.isShiftKeyDown() && mode != FieldRoot.PENDING) {
            int next =
                    switch (mode) {
                        case FieldRoot.PROTECTED ->
                                FieldRoot.stable(stock) ? FieldRoot.SEED : FieldRoot.PRODUCTION;
                        case FieldRoot.SEED -> FieldRoot.PRODUCTION;
                        default -> FieldRoot.PROTECTED;
                    };
            if (crop.mark(world, pos, plant, next)) mode = next;
        }
        String status =
                switch (mode) {
                    case FieldRoot.PENDING -> "pending";
                    case FieldRoot.PROTECTED -> "protected";
                    case FieldRoot.SEED -> "seed";
                    case FieldRoot.LATE -> "late";
                    default -> root.late(world.getGameTime()) ? "late" : "normal";
                };
        tell(
                player,
                "status",
                FieldTool.name(crop.id()),
                plant.getValue(CropBlock.AGE),
                FieldTool.message(status));
        if (player.isShiftKeyDown()) return;
        player.sendSystemMessage(
                FieldTool.message(
                        "stats",
                        stock.genome().integer("mhera:growth", 1),
                        stock.genome().integer("mhera:gain", 1),
                        stock.genome().integer("mhera:resistance", 1)));
        int form = CropLineage.form(crop.id(), stock.genome());
        if (form != 0)
            player.sendSystemMessage(
                    FieldTool.message(
                            "line",
                            Component.translatable(
                                    "crop." + crop.id().replace(':', '.') + ".form." + form),
                            CropLineage.progress(stock.genome(), CropLineage.FORM)));
        if (FieldVarieties.flavored(crop.id())) {
            int flavor = CropLineage.flavor(stock.genome());
            if (flavor != 0) {
                player.sendSystemMessage(
                        FieldTool.message(
                                "flavor",
                                Component.translatable(
                                        "crop."
                                                + crop.id().replace(':', '.')
                                                + ".flavor."
                                                + flavor),
                                CropLineage.progress(stock.genome(), CropLineage.FLAVOR)));
            } else {
                player.sendSystemMessage(
                        FieldTool.message(
                                "guide_flavor",
                                Component.translatable(
                                        "crop." + crop.id().replace(':', '.') + ".flavor.1"),
                                Component.translatable(
                                        "crop." + crop.id().replace(':', '.') + ".flavor.2")));
            }
        }
        if (root.pending()) {
            var donor = FieldRoot.decode(root.value("pollen"));
            if (donor != null)
                player.sendSystemMessage(
                        FieldTool.message("donor", FieldTool.name(donor.speciesId())));
            return;
        }
        ItemStack tool = player.getOffhandItem();
        if (tool.getItem() instanceof FieldTool brush && !brush.tape()) {
            var pollen = FieldTool.sample(tool);
            if (pollen != null) {
                if (!FieldRoot.available(pollen)) {
                    tell(player, "unavailable");
                    return;
                }
                var conditions = FieldVarieties.conditions(crop.id(), pollen.speciesId());
                if (!conditions.isEmpty()) {
                    for (String id : conditions) {
                        String key =
                                id.startsWith("cvera:")
                                        ? "crop.cvera.condition." + id.substring(6)
                                        : "block." + id.replace(':', '.');
                        player.sendSystemMessage(
                                Component.translatable(
                                        "crop.mhera.hint.exact", Component.translatable(key)));
                    }
                    return;
                }
                if (!crop.id().equals(pollen.speciesId())) {
                    player.sendSystemMessage(FieldTool.message("pair"));
                    return;
                }
            }
        }
        String guide =
                switch (crop.id()) {
                    case "cvera:grape" ->
                            form == 2
                                    ? "guide_late"
                                    : crop.hasFence(world, pos)
                                                    && (world.getBlockState(pos.above())
                                                                    .is(BlockTags.LEAVES)
                                                            || world.getBlockState(pos.above(2))
                                                                    .is(BlockTags.LEAVES)
                                                            || world.getBlockState(pos.above())
                                                                    .is(Blocks.GLASS)
                                                            || world.getBlockState(pos.above(2))
                                                                    .is(Blocks.GLASS))
                                            ? "guide_glow"
                                            : "guide_grape";
                    case "cvera:hops" -> "guide_grape";
                    case "cvera:corn", "cvera:sorghum" -> "guide_grain";
                    case "cvera:flax" -> "guide_flax";
                    case "cvera:lantern_fruit" -> "guide_lamp";
                    default -> "guide_line";
                };
        player.sendSystemMessage(FieldTool.message(guide));
    }

    static boolean plant(
            ServerLevel world, Player player, BlockPos soil, Seed stock, ItemStack held) {
        var crop = Fields.plant(stock.speciesId());
        var pos = soil.above();
        if (crop == null
                || !FieldRoot.stable(stock)
                || !world.hasChunkAt(soil)
                || world.isOutsideBuildHeight(pos)
                || !farmland(world.getBlockState(soil))
                || !world.getBlockState(pos).isAir()
                || !world.mayInteract(player, soil)
                || !world.mayInteract(player, pos)
                || !player.mayUseItemAt(pos, Direction.UP, held)
                || !crop.defaultBlockState().canSurvive(world, pos)) return false;
        if (!world.setBlockAndUpdate(pos, crop.defaultBlockState())) return false;
        var root = FieldCrop.data(world, pos);
        if (root == null || !world.getBlockState(pos).is(crop)) {
            if (world.getBlockState(pos).is(crop)) world.removeBlock(pos, false);
            return false;
        }
        root.plant(stock);
        return true;
    }

    private static void tape(
            ServerLevel world, Player player, BlockPos start, ItemStack tape, FieldTool tool) {
        ItemStack offhand = player.getOffhandItem();
        var stored = FieldTool.sample(tape);
        int loaded = FieldTool.remaining(tape);
        var supplied = CropSeedAccess.read(offhand).orElse(null);
        if (loaded > 0 && stored == null) {
            tell(player, "unavailable");
            return;
        }
        if (player.isShiftKeyDown()) {
            if (stored != null && offhand.isEmpty()) {
                int left = loaded;
                while (left > 0 && player.getInventory().add(CropSeedAccess.create(stored))) left--;
                FieldTool.fill(tape, stored, left);
                return;
            }
            if (supplied == null
                    || !FieldVarieties.field(supplied.speciesId())
                    || !FieldRoot.stable(supplied)) {
                tell(player, "load");
                return;
            }
            if (stored != null && !stored.equals(supplied)) {
                tell(player, "tape_mix");
                return;
            }
            int count = Math.min(tool.capacity() - loaded, offhand.getCount());
            FieldTool.fill(tape, supplied, loaded + count);
            if (!player.isCreative()) offhand.shrink(count);
            tell(player, "tape_load", FieldTool.name(supplied.speciesId()), loaded + count);
            return;
        }
        var seed = stored == null ? supplied : stored;
        if (seed == null || !FieldVarieties.field(seed.speciesId()) || !FieldRoot.stable(seed)) {
            tell(player, "load");
            return;
        }
        int available = stored == null ? offhand.getCount() : loaded;
        int count = 0;
        for (int i = 0; i < tool.capacity() && count < available; i++) {
            var soil = start.relative(player.getDirection(), i);
            if (!world.hasChunkAt(soil) || !farmland(world.getBlockState(soil))) break;
            if (plant(world, player, soil, seed, tape)) {
                count++;
                if (stored != null) FieldTool.fill(tape, seed, loaded - count);
                else if (!player.isCreative()) offhand.shrink(1);
            }
        }
        if (count > 0) GuideTriggers.award(player, "field/return", "done");
        if (count == 16) GuideTriggers.award(player, "field/full_row", "done");
        tell(player, "tape", count);
    }
}
