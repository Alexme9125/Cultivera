package com.cultivera.cvera.agriculture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

abstract class RootBody extends BlockEntity {
    CompoundTag data = new CompoundTag();

    RootBody(BlockPos pos, BlockState state) {
        super(FieldPlatform.root.get(), pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registry) {
        super.saveAdditional(tag, registry);
        if (!data.isEmpty()) tag.put("field", data.copy());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registry) {
        super.loadAdditional(tag, registry);
        data = tag.getCompound("field").copy();
    }
}
