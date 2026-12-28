package com.cultivera.cvera.compat.viewer;

import com.cultivera.cvera.catalog.Catalogs;
import com.github.ysbbbbbb.kaleidoscopecookery.compat.emi.category.*;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.SoupBaseManager;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

final class CookeryEmi {
    private CookeryEmi() {}

    static void register(EmiRegistry registry) {
        CultiveraEmi.kitchen(registry, EmiPotRecipe.CATEGORY, "electric_skillet");
        CultiveraEmi.kitchen(registry, EmiFlexPotRecipe.CATEGORY, "electric_skillet");
        CultiveraEmi.kitchen(registry, EmiStockpotRecipe.CATEGORY, "electric_pot");
        CultiveraEmi.kitchen(registry, EmiFlexStockpotRecipe.CATEGORY, "electric_pot");
        CultiveraEmi.kitchen(registry, EmiChoppingBoardRecipe.CATEGORY, "electric_board");
        if (!Catalogs.modules().enabled("farmersdelight")) return;
        // Cookery also projects Farmer's Delight meals onto its soup page with their
        // original IDs. Give just these display copies independent, synthetic EMI keys.
        var converted = CookeryKey.converted();
        var replaced = new java.util.HashSet<ResourceLocation>();
        converted.forEach(
                (key, meal) -> {
                    var base = SoupBaseManager.getSoupBase(meal.soupBase());
                    if (base == null) return;
                    var uid =
                            ResourceLocation.tryParse(
                                    CultiveraEmi.STOCKPOT_VIEW
                                            + key.getNamespace()
                                            + "/"
                                            + key.getPath());
                    var vessel =
                            meal.carrier().isEmpty()
                                    ? List.<EmiIngredient>of()
                                    : List.of(EmiIngredient.of(meal.carrier()));
                    registry.addRecipe(
                            new EmiStockpotRecipe(
                                    uid,
                                    meal.getIngredients().stream().map(EmiIngredient::of).toList(),
                                    List.of(EmiStack.of(meal.result())),
                                    vessel,
                                    EmiStack.of(base.getDisplayStack())));
                    replaced.add(key);
                });
        registry.removeRecipes(r -> r instanceof EmiStockpotRecipe && replaced.contains(r.getId()));
    }
}
