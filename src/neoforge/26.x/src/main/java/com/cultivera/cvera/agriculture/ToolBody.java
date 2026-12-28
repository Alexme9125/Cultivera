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
        return root == null ? new CompoundTag() : root.getCompoundOrEmpty("cvera_field").copy();
    }

    static void write(ItemStack stack, CompoundTag tag) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, t -> t.put("cvera_field", tag));
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            net.minecraft.world.item.component.TooltipDisplay display,
            java.util.function.Consumer<Component> sink,
            TooltipFlag flag) {
        FieldTool.describe(stack, sink);
    }
}
