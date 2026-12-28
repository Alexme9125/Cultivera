package com.cultivera.cvera.agriculture;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

abstract class RootBody extends BlockEntity {
    CompoundTag data = new CompoundTag();

    RootBody(BlockPos pos, BlockState state) {
        super(FieldPlatform.root.get(), pos, state);
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.store("field", CompoundTag.CODEC, data);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        data = in.read("field", CompoundTag.CODEC).orElseGet(CompoundTag::new);
    }
}
