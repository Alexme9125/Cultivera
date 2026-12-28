package com.cultivera.cvera.agriculture;

import com.cultivera.cvera.Content;
import com.cultivera.cvera.GameBindings;
import com.machinera.mhera.api.crop.CropLineage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** One root handles all growth. Upper segments have no harvest loot of their own. */
final class FieldCrop extends CropBody implements EntityBlock {
    static final IntegerProperty MARK = IntegerProperty.create("mark", 0, 4);
    static final BooleanProperty TOP = BooleanProperty.create("top");
    private final String species, seed;
    final boolean tall, vine;

    FieldCrop(String species, String seed) {
        super(GameBindings.block(species + "_crop", CropBody.properties(true)));
        this.species = species;
        this.seed = seed;
        tall = FieldVarieties.tall(id() + "_crop");
        vine = FieldVarieties.vine(id() + "_crop");
        registerDefaultState(defaultBlockState().setValue(TOP, false).setValue(MARK, 0));
    }

    String id() {
        return "cvera:" + species;
    }

    @Override
    public FieldRoot newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(TOP) ? null : new FieldRoot(pos, state);
    }

    static BlockPos root(BlockPos pos, BlockState state) {
        return state.getValue(TOP) ? pos.below() : pos;
    }

    static FieldRoot data(BlockGetter level, BlockPos root) {
        return level.getBlockEntity(root) instanceof FieldRoot data ? data : null;
    }

    private int stat(LevelReader level, BlockPos root, String trait) {
        var data = data(level, root);
        if (data == null || !data.bredOrPending()) return 1;
        var stock = data.stock(id());
        return stock == null ? 1 : Math.max(0, Math.min(31, stock.genome().integer(trait, 1)));
    }

    boolean hasFence(LevelReader level, BlockPos root) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            var beside = root.relative(dir);
            if (level.hasChunkAt(beside) && level.getBlockState(beside).is(BlockTags.WOODEN_FENCES))
                return true;
        }
        return false;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(TOP, MARK);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return Content.item(seed);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        var floor = world.getBlockState(pos.below());
        if (state.getValue(TOP))
            return floor.is(this) && !floor.getValue(TOP) && getAge(floor) >= 4;
        return floor.is(Blocks.FARMLAND)
                || floor.is(BlockTags.create(GameBindings.parse("cvera:rich_farmland")));
    }

    private boolean supported(LevelReader level, BlockPos root) {
        var above = level.getBlockState(root.above());
        if (tall)
            return !level.isOutsideBuildHeight(root.above())
                    && (above.isAir() || above.is(this) && above.getValue(TOP));
        if (!vine || above.is(BlockTags.create(GameBindings.parse("cvera:trellises")))) return true;
        return hasFence(level, root);
    }

    boolean fertile(LevelReader level, BlockPos pos, BlockState state) {
        BlockPos root = state.getValue(TOP) ? pos.below() : pos;
        var plant = level.getBlockState(root);
        return plant.is(this)
                && !plant.getValue(TOP)
                && !isMaxAge(plant)
                && level.getRawBrightness(root, 0) >= 9 - stat(level, root, "mhera:resistance") / 10
                && (getAge(plant) < 3 || supported(level, root));
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return !state.getValue(TOP) && !isMaxAge(state);
    }

    @Override
    public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        super.tick(state, world, pos, random);
        if (isMaxAge(state)
                && species.equals("grape")
                && world.getBlockState(pos) == state
                && state.getValue(MARK) == FieldRoot.PRODUCTION) {
            var root = data(world, pos);
            int delay = root == null ? -1 : root.lateDelay(world.getGameTime());
            if (delay == 0) world.setBlockAndUpdate(pos, state.setValue(MARK, FieldRoot.LATE));
            else if (delay > 0) world.scheduleTick(pos, this, delay);
        }
    }

    @Override
    public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (state.getValue(TOP) || !fertile(world, pos, state)) return;
        float speed =
                growth(world, pos, state)
                        * (1f + Math.max(0, stat(world, pos, "mhera:growth") - 1) / 20f);
        boolean roll = random.nextInt((int) (25f / speed) + 1) == 0;
        // A growth listener may replace the crop or change its surroundings.
        if (CropGrowth.allow(world, pos, state, roll)
                && world.getBlockState(pos) == state
                && advance(world, pos, state, 1)) {
            CropGrowth.after(world, pos, state);
        }
    }

    @Override
    public void performBonemeal(
            ServerLevel world, RandomSource random, BlockPos pos, BlockState state) {
        advance(world, pos, state, 2 + random.nextInt(3));
    }

    @Override
    public void growCrops(Level level, BlockPos pos, BlockState state) {
        if (level instanceof ServerLevel server)
            advance(server, pos, state, 2 + server.getRandom().nextInt(3));
    }

    private boolean advance(ServerLevel level, BlockPos pos, BlockState observed, int steps) {
        if (!fertile(level, pos, observed)) return false;
        BlockPos root = observed.getValue(TOP) ? pos.below() : pos;
        var plant = level.getBlockState(root);
        int next = Math.min(getMaxAge(), getAge(plant) + steps);
        if (next >= 4 && !supported(level, root)) next = 3;
        if (next <= getAge(plant)) return false;
        var grown = plant.setValue(AGE, next);
        if (!level.setBlock(root, grown, Block.UPDATE_CLIENTS)) return false;
        if (tall && next >= 4)
            level.setBlock(root.above(), grown.setValue(TOP, true), Block.UPDATE_CLIENTS);
        if (next == getMaxAge() && species.equals("grape")) {
            var data = data(level, root);
            var stock = data == null ? null : data.stock(id());
            if (stock != null && CropLineage.form(id(), stock.genome()) == 2) {
                data.mature(level.getGameTime());
                level.scheduleTick(root, this, (int) FieldRoot.LATE_TICKS);
            }
        }
        return true;
    }

    void removed(BlockState state, Level level, BlockPos pos) {
        if (tall && level instanceof ServerLevel) {
            if (state.getValue(TOP)
                    && level.getBlockState(pos.below()).is(this)
                    && getAge(level.getBlockState(pos.below())) >= 4)
                level.destroyBlock(pos.below(), true);
            else if (!state.getValue(TOP)
                    && level.getBlockState(pos.above()).is(this)
                    && level.getBlockState(pos.above()).getValue(TOP))
                level.removeBlock(pos.above(), false);
        }
    }

    boolean mark(ServerLevel world, BlockPos root, BlockState observed, int mark) {
        if (world.getBlockState(root) != observed) return false;
        var data = data(world, root);
        if (mark == FieldRoot.PRODUCTION && data != null && data.late(world.getGameTime()))
            mark = FieldRoot.LATE;
        var changed = observed.setValue(MARK, mark);
        if (!world.setBlock(root, changed, Block.UPDATE_CLIENTS)) return false;
        // Even a round-trip through the same marker invalidates a queued harvest.
        if (data != null) data.changed();
        if (tall && world.getBlockState(root.above()).is(this))
            world.setBlock(root.above(), changed.setValue(TOP, true), Block.UPDATE_CLIENTS);
        return true;
    }

    boolean replant(ServerLevel level, BlockPos pos, BlockState state, FieldRoot data, int age) {
        if (age < 0
                || age >= getMaxAge()
                || level.getBlockState(pos) != state
                || data != data(level, pos)) return false;
        int mode = state.getValue(MARK);
        if (mode == FieldRoot.PENDING || mode == FieldRoot.LATE) mode = FieldRoot.PRODUCTION;
        var next = state.setValue(AGE, age).setValue(MARK, mode);
        if (!level.setBlock(pos, next, Block.UPDATE_CLIENTS)) return false;
        data.collected();
        if (tall && level.getBlockState(pos.above()).is(this)) {
            if (age < 4) level.removeBlock(pos.above(), false);
            else level.setBlock(pos.above(), next.setValue(TOP, true), Block.UPDATE_CLIENTS);
        }
        return true;
    }

    InteractionResult pick(Level level, BlockPos pos, BlockState state) {
        if (!vine || !isMaxAge(state) || state.getValue(MARK) == FieldRoot.PENDING)
            return InteractionResult.PASS;
        if (level instanceof ServerLevel server && !FieldHarvest.pick(server, pos, state, null))
            return InteractionResult.PASS;
        return GameBindings.success(level);
    }
}
