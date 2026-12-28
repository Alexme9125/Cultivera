package com.cultivera.cvera.agriculture;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;

abstract class CropBody extends CropBlock {
    CropBody(Properties p) {
        super(p);
    }

    static Properties properties(boolean cultivated) {
        return BlockBehaviour.Properties.copy(cultivated ? Blocks.WHEAT : Blocks.DANDELION);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootContext.Builder loot) {
        var entity = loot.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (!state.getValue(FieldCrop.TOP)
                && entity instanceof FieldRoot root
                && root.bredOrPending())
            return FieldHarvest.breakDrops((FieldCrop) this, state, root);
        return super.getDrops(state, loot);
    }

    float growth(Level level, BlockPos pos, BlockState state) {
        return getGrowthSpeed(this, level, pos);
    }

    @Override
    public boolean isValidBonemealTarget(
            net.minecraft.world.level.BlockGetter level,
            BlockPos pos,
            BlockState state,
            boolean client) {
        return level instanceof LevelReader reader
                && ((FieldCrop) this).fertile(reader, pos, state);
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        return ((FieldCrop) this).pick(level, pos, state);
    }

    @Override
    public void onRemove(
            BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!next.is(this)) ((FieldCrop) this).removed(state, level, pos);
        super.onRemove(state, level, pos, next, moving);
    }
}
