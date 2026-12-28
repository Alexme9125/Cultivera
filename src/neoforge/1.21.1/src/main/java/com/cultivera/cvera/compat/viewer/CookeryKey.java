package com.cultivera.cvera.compat.viewer;

import com.github.ysbbbbbb.kaleidoscopecookery.compat.farmersdelight.FarmersDelightCompat;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotRecipe;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

final class CookeryKey {
    static Map<ResourceLocation, StockpotRecipe> converted() {
        var originals =
                new java.util.ArrayList<
                        net.minecraft.world.item.crafting.RecipeHolder<StockpotRecipe>>();
        FarmersDelightCompat.getTransformRecipeForJei(
                net.minecraft.client.Minecraft.getInstance().level, originals);
        var entries = new java.util.LinkedHashMap<ResourceLocation, StockpotRecipe>();
        for (var recipe : originals) entries.put(recipe.id(), recipe.value());
        return entries;
    }

    private CookeryKey() {}

    static String of(Object recipe) {
        return recipe instanceof net.minecraft.world.item.crafting.RecipeHolder<?> r
                ? r.id().toString()
                : "";
    }
}
