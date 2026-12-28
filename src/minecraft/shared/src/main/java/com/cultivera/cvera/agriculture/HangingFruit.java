package com.cultivera.cvera.agriculture;

import com.cultivera.cvera.Content;
import com.cultivera.cvera.GameBindings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Removing a berry consumes the same state unit that would otherwise drop on breaking. */
final class HangingFruit extends FruitBody {
    static final String ID = "hanging_lantern_fruit";
    static final IntegerProperty BERRIES = IntegerProperty.create("berries", 0, 4);

    HangingFruit() {
        super(
                GameBindings.block(
                        ID,
                        CropBody.properties(false)
                                .lightLevel(state -> state.getValue(BERRIES) * 3)));
        registerDefaultState(defaultBlockState().setValue(BERRIES, 4));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BERRIES);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.above()).isFaceSturdy(level, pos.above(), Direction.DOWN);
    }

    @Override
    public VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Block.box(4, 3, 4, 12, 16, 12);
    }

    static boolean pick(ServerLevel level, BlockPos pos, BlockState state) {
        int left = state.getValue(BERRIES);
        if (left > 0
                && level.getBlockState(pos) == state
                && level.setBlockAndUpdate(pos, state.setValue(BERRIES, left - 1))) {
            Block.popResource(level, pos, new ItemStack(Content.item("lantern_fruit")));
            return true;
        }
        return false;
    }
}
