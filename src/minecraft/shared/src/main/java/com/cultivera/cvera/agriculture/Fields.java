package com.cultivera.cvera.agriculture;

import com.cultivera.cvera.Content;
import com.cultivera.cvera.GameBindings;
import com.cultivera.cvera.catalog.Catalogs;
import com.machinera.mhera.api.crop.minecraft.FieldAccess;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Schedules field crops, the five wild founders and field equipment. */
public final class Fields {
    private static final Set<String> EDIBLE =
            Set.of(
                    "grape",
                    "corn",
                    "juicy_grape",
                    "late_grape",
                    "waxy_corn",
                    "popping_corn",
                    "dewberry",
                    "lantern_fruit",
                    "moon_grape");
    private static final Map<String, Supplier<? extends Block>> PLANTS = new LinkedHashMap<>();
    private static final Map<Block, String> WILD = new java.util.IdentityHashMap<>();

    private Fields() {}

    /** Only founding species may produce world generators or common samples. */
    public static void install(
            BiConsumer<String, Supplier<Item>> items,
            BiFunction<String, Supplier<Block>, Supplier<? extends Block>> blocks) {
        for (var species :
                Stream.concat(FieldVarieties.FOUNDERS.stream(), FieldVarieties.HYBRIDS.stream())
                        .toList()) {
            String path = species + "_crop";
            String seed = Catalogs.fieldSeed("cvera:" + path).substring("cvera:".length());
            var crop = blocks.apply(path, () -> new FieldCrop(species, seed));
            PLANTS.put("cvera:" + species, crop);
            if (FieldVarieties.FOUNDERS.contains(species)) {
                String wild = "wild_" + species;
                blocks.apply(
                        wild,
                        () -> {
                            var plant =
                                    new WildPlant(
                                            GameBindings.block(wild, CropBody.properties(false)));
                            WILD.put(plant, "cvera:" + species);
                            return plant;
                        });
            }
            items.accept(seed, () -> GameBindings.seed(seed, crop.get()));
            if (!species.equals(seed)) product(items, species);
        }
        FieldVarieties.PRODUCTS.forEach(name -> product(items, name));
        for (String tool : List.of("pollination_brush", "silk_brush", "seed_tape"))
            items.accept(tool, () -> new FieldTool(tool));
        var lamp = blocks.apply(HangingFruit.ID, HangingFruit::new);
        items.accept(
                HangingFruit.ID,
                () -> new BlockItem(lamp.get(), GameBindings.item(HangingFruit.ID)));
        try {
            FieldAccess.register(FieldHarvest::plan);
            FieldAccess.registerFlavor(FieldHarvest::applyFlavor);
        } catch (NoClassDefFoundError | NoSuchMethodError missing) {
            throw new IllegalStateException(
                    "Cultivera requires a matching Machinera build with field breeding support. "
                            + "当前机电纪元缺少田间育种接口，请同时更新机电纪元和农厨纪元。",
                    missing);
        }
    }

    private static void product(BiConsumer<String, Supplier<Item>> items, String path) {
        items.accept(
                path,
                () ->
                        EDIBLE.contains(path)
                                ? Content.edible(path, 2, 1.2f)
                                : new Item(GameBindings.item(path)));
    }

    static Block[] crops() {
        return PLANTS.values().stream().map(Supplier::get).toArray(Block[]::new);
    }

    static FieldCrop plant(String id) {
        var supplier = PLANTS.get(id);
        return supplier == null ? null : (FieldCrop) supplier.get();
    }

    static Block wildPlant(String id) {
        return WILD.entrySet().stream()
                .filter(entry -> entry.getValue().equals(id))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    static String wild(Block block) {
        return WILD.get(block);
    }
}
