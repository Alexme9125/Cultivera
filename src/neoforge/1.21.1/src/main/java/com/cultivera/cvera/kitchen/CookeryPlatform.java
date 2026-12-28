package com.cultivera.cvera.kitchen;

import com.cultivera.cvera.machine.MachineRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.SimpleInput;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.StockpotInput;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModEnchantments;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

final class CookeryPlatform {
    private CookeryPlatform() {}

    static Map<String, MachineRecipe> recipes() {
        return CookeryRecipes.create();
    }

    static SimpleInput wok(List<ItemStack> stacks) {
        return new SimpleInput(stacks);
    }

    static StockpotInput soup(List<ItemStack> stacks, ResourceLocation base) {
        return new StockpotInput(stacks, base);
    }

    static int quick(Level level, ItemStack tool) {
        return level.registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT)
                .getHolder(ModEnchantments.QUICK_KNIFE)
                .map(tool::getEnchantmentLevel)
                .orElse(0);
    }
}
