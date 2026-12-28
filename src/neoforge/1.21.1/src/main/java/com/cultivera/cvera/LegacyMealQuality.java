package com.cultivera.cvera;

import com.github.ysbbbbbb.kaleidoscopecookery.item.quality.Quality;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Cookery 1.8 removed its 1.7 item component. Decode old meals without granting extra servings. */
final class LegacyMealQuality {
    private LegacyMealQuality() {}

    static void register(IEventBus bus) {
        var id = ResourceLocation.parse("kaleidoscope_cookery:quality");
        bus.addListener(
                RegisterEvent.class,
                event -> {
                    if (!event.getRegistryKey().equals(Registries.DATA_COMPONENT_TYPE)
                            || event.getRegistry().containsKey(id)) return;
                    event.register(
                            Registries.DATA_COMPONENT_TYPE,
                            id,
                            () ->
                                    DataComponentType.<Quality>builder()
                                            .persistent(Quality.CODEC)
                                            .networkSynchronized(Quality.STREAM_CODEC)
                                            .build());
                });
    }
}
