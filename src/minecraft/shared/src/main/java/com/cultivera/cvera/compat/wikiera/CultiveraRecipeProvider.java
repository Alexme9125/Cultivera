package com.cultivera.cvera.compat.wikiera;

import com.cultivera.cvera.catalog.Catalogs;
import com.cultivera.cvera.catalog.Profiles.Fluid;
import com.cultivera.cvera.cellar.IndustrialBrewing;
import com.cultivera.cvera.compat.viewer.RecipePages;
import com.cultivera.cvera.compat.viewer.RecipePages.Page;
import com.cultivera.cvera.compat.viewer.RecipePages.Part;
import com.machinera.mhera.industrial.WorkshopPlatform;
import com.machinera.mhera.logistics.CellFamily;
import com.wikiera.core.api.EraRecipeProvider;
import com.wikiera.core.model.WikiBlock;
import com.wikiera.core.model.WikiItemStack;
import com.wikiera.core.model.WikiMachineRecipe;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Wikiera SPI. A new lookup always sees the current catalog, including removed optional content.
 */
public final class CultiveraRecipeProvider implements EraRecipeProvider {
    @Override
    public String id() {
        return "cvera:machines";
    }

    @Override
    public List<WikiMachineRecipe> getRecipesForOutput(String id) {
        return query(id, false);
    }

    @Override
    public List<WikiMachineRecipe> getRecipesForInput(String id) {
        return query(id, true);
    }

    private static String fluidKey(String id) {
        String cell = CellFamily.fluidForNamedCell(id);
        if (cell != null) return cell;
        return switch (id) {
            case "minecraft:water_bucket" -> IndustrialBrewing.WATER;
            case "mhera:ethanol_bucket" -> IndustrialBrewing.ETHANOL;
            case "mhera:fertilizer_slurry_bucket" -> "mhera:fertilizer_slurry";
            case "ecera:culture_medium_bucket" -> IndustrialBrewing.MEDIUM;
            default -> id;
        };
    }

    private static boolean finish(String id) {
        return id.equals("minecraft:ice")
                || id.startsWith("cvera:toasted_")
                        && IndustrialBrewing.WOOD.stream()
                                .anyMatch(wood -> id.equals("cvera:toasted_" + wood + "_chips"));
    }

    private static List<WikiMachineRecipe> query(String key, boolean input) {
        if (key == null || key.isBlank()) return List.of();
        String id = key.trim().toLowerCase(Locale.ROOT);
        var bottle = Catalogs.active().containers().get(id);
        String fluid = bottle == null ? fluidKey(id) : bottle.fluid();
        boolean withFinish = input && finish(id);
        return RecipePages.active().stream()
                .filter(
                        page -> {
                            if (withFinish && page.key().startsWith("brew/"))
                                return id.equals("minecraft:ice")
                                        || !page.note().equals("grade.cvera.1");
                            var stacks = input ? page.inputs() : page.outputs();
                            var fluids = input ? page.drains() : page.fills();
                            return stacks.stream().anyMatch(part -> part.ids().contains(id))
                                    || fluids.stream()
                                            .anyMatch(
                                                    f ->
                                                            f.fluid().equals(fluid)
                                                                    && (!page.machine()
                                                                                    .startsWith(
                                                                                            "mhera:")
                                                                            || bottle == null));
                        })
                .map(page -> convert(page, id, withFinish && page.key().startsWith("brew/")))
                .toList();
    }

    private static WikiMachineRecipe convert(Page page, String focus, boolean withFinish) {
        String machine = page.machine().contains(":") ? page.machine() : "cvera:" + page.machine();
        String label = WorkshopPlatform.itemStack(machine, 1).getHoverName().getString();
        if (page.note().startsWith("viewer.cvera.")) label += " · " + page.details();
        var inputs = new ArrayList<WikiItemStack>();
        for (Part part : page.inputs()) inputs.add(stack(part, focus));
        // Only material-focused lookups need the optional finish. Never multiply the base recipes.
        if (withFinish) inputs.add(WikiItemStack.of(focus));
        return new WikiMachineRecipe(
                machine,
                label,
                inputs,
                page.outputs().stream().map(p -> stack(p, focus)).toList(),
                page.power(),
                page.ticks(),
                fluids(page.drains()),
                fluids(page.fills()),
                WikiBlock.ProgressStyle.ARROW,
                "FE");
    }

    private static WikiItemStack stack(Part part, String focus) {
        String id = part.ids().contains(focus) ? focus : part.ids().get(0);
        return part.retained()
                ? new WikiItemStack(
                        id,
                        part.count(),
                        "↻ " + WorkshopPlatform.itemStack(id, 1).getHoverName().getString(),
                        "")
                : WikiItemStack.of(id, part.count());
    }

    private static String fluids(List<Fluid> fluids) {
        return fluids.stream()
                .map(
                        f ->
                                f.amountMb()
                                        + " mB "
                                        + WorkshopPlatform.previewFluid(
                                                        WorkshopPlatform.previewFluidId(f.fluid()))
                                                .getString())
                .collect(Collectors.joining(" + "));
    }
}
