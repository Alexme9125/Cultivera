package com.cultivera.cvera.cellar;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

final class WineTag {
    private WineTag() {}

    static CompoundTag read(ItemStack stack) {
        var tag = stack.getTag();
        return tag == null ? new CompoundTag() : tag.copy();
    }

    static void write(ItemStack stack, CompoundTag tag) {
        stack.setTag(tag.isEmpty() ? null : tag);
    }

    static boolean plain(ItemStack stack) {
        return stack.areCapsCompatible(new ItemStack(stack.getItem()));
    }
}
