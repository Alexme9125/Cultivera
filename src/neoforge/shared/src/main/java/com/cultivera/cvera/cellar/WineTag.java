package com.cultivera.cvera.cellar;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

final class WineTag {
    private WineTag() {}

    static CompoundTag read(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    static void write(ItemStack stack, CompoundTag tag) {
        if (tag.isEmpty()) stack.remove(DataComponents.CUSTOM_DATA);
        else stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    static boolean plain(ItemStack stack) {
        var patch = stack.getComponentsPatch();
        return patch.isEmpty() || patch.size() == 1 && stack.has(DataComponents.CUSTOM_DATA);
    }
}
