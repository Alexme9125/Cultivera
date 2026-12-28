package com.cultivera.cvera.agriculture;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

abstract class ToolBody extends Item {
    ToolBody(Properties props) {
        super(props);
    }

    static CompoundTag read(ItemStack stack) {
        var root = stack.getTag();
        return root == null ? new CompoundTag() : root.getCompound("cvera_field").copy();
    }

    static void write(ItemStack stack, CompoundTag tag) {
        stack.getOrCreateTag().put("cvera_field", tag);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            net.minecraft.world.level.Level world,
            java.util.List<Component> lines,
            TooltipFlag flag) {
        FieldTool.describe(stack, lines::add);
    }
}
