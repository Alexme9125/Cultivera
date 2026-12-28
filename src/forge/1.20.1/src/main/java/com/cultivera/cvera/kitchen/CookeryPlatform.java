package com.cultivera.cvera.kitchen;

import com.cultivera.cvera.machine.MachineRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.StockpotContainer;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModEnchantments;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

final class CookeryPlatform {
    private CookeryPlatform() {}

    static Map<String, MachineRecipe> recipes() {
        return CookeryRecipes.create();
    }

    static SimpleContainer wok(List<ItemStack> stacks) {
        return new SimpleContainer(stacks.toArray(ItemStack[]::new));
    }

    static StockpotContainer soup(List<ItemStack> stacks, ResourceLocation base) {
        return new StockpotContainer(stacks, base);
    }

    static int quick(Level level, ItemStack tool) {
        return tool.getEnchantmentLevel(ModEnchantments.QUICK_KNIFE.get());
    }
}
