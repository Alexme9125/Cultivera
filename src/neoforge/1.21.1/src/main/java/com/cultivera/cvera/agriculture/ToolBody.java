package com.cultivera.cvera.agriculture;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;

abstract class ToolBody extends Item {
    ToolBody(Properties props) {
        super(props);
    }

    static CompoundTag read(ItemStack stack) {
        var root = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return root == null ? new CompoundTag() : root.getCompound("cvera_field").copy();
    }

    static void write(ItemStack stack, CompoundTag tag) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, t -> t.put("cvera_field", tag));
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            java.util.List<Component> lines,
            TooltipFlag flag) {
        FieldTool.describe(stack, lines::add);
    }
}
