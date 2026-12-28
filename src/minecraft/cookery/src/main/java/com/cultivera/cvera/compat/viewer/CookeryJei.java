package com.cultivera.cvera.compat.viewer;

import com.cultivera.cvera.catalog.CatalogEvents;
import com.cultivera.cvera.machine.MachineMenu;
import com.cultivera.cvera.machine.Machines;
import com.github.ysbbbbbb.kaleidoscopecookery.compat.jei.category.*;
import java.util.Optional;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;

final class CookeryJei {
    private CookeryJei() {}

    static void stations(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(
                CultiveraJei.icon("electric_pot"),
                StockpotRecipeCategory.TYPE,
                FlexStockpotRecipeCategory.TYPE);
        registration.addRecipeCatalyst(
                CultiveraJei.icon("electric_skillet"),
                PotRecipeCategory.TYPE,
                FlexPotRecipeCategory.TYPE);
        registration.addRecipeCatalyst(
                CultiveraJei.icon("electric_board"), ChoppingBoardRecipeCategory.TYPE);
        registration.addRecipeCatalyst(
                CultiveraJei.icon("kitchen_base"),
                StockpotRecipeCategory.TYPE,
                FlexStockpotRecipeCategory.TYPE,
                PotRecipeCategory.TYPE,
                FlexPotRecipeCategory.TYPE,
                ChoppingBoardRecipeCategory.TYPE);
    }

    static void transfers(IRecipeTransferRegistration registration) {
        transfer(registration, StockpotRecipeCategory.TYPE, "electric_pot");
        transfer(registration, FlexStockpotRecipeCategory.TYPE, "electric_pot");
        transfer(registration, PotRecipeCategory.TYPE, "electric_skillet");
        transfer(registration, FlexPotRecipeCategory.TYPE, "electric_skillet");
        transfer(registration, ChoppingBoardRecipeCategory.TYPE, "electric_board");
    }

    private static <R> void transfer(
            IRecipeTransferRegistration registration, RecipeType<R> type, String path) {
        var unavailable = registration.getTransferHelper().createInternalError();
        registration.addRecipeTransferHandler(
                new IRecipeTransferHandler<MachineMenu, R>() {
                    @Override
                    public Class<? extends MachineMenu> getContainerClass() {
                        return MachineMenu.class;
                    }

                    @Override
                    public Optional<MenuType<MachineMenu>> getMenuType() {
                        return Optional.of(Machines.menu());
                    }

                    @Override
                    public RecipeType<R> getRecipeType() {
                        return type;
                    }

                    @Override
                    public IRecipeTransferError transferRecipe(
                            MachineMenu menu,
                            R recipe,
                            IRecipeSlotsView slots,
                            Player player,
                            boolean maxTransfer,
                            boolean doTransfer) {
                        if (!RecipeTransfer.accepts(menu, path, null)
                                || menu.value(MachineMenu.Field.FILTER) != 0) return unavailable;
                        String id = CookeryKey.of(recipe);
                        if (id.isEmpty()) return unavailable;
                        if (doTransfer) CatalogEvents.requestKitchen(menu.containerId, id);
                        return null;
                    }
                },
                type);
    }
}
