package com.cultivera.cvera.agriculture;

import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Keeps crop-root registration and loader event wiring out of common field logic. */
public final class FieldPlatform {
    private FieldPlatform() {}

    static Supplier<BlockEntityType<FieldRoot>> root;

    /** Install only after the crop block suppliers have been registered. */
    public static void install(IEventBus bus) {
        DeferredRegister<BlockEntityType<?>> types =
                DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "cvera");
        root =
                types.register(
                        "field_root",
                        () ->
                                BlockEntityType.Builder.of(FieldRoot::new, Fields.crops())
                                        .build(null));
        types.register(bus);
        NeoForge.EVENT_BUS.addListener(
                ItemTooltipEvent.class,
                event -> FieldHarvest.tooltip(event.getItemStack(), event.getToolTip()));
        NeoForge.EVENT_BUS.addListener(
                PlayerInteractEvent.RightClickBlock.class,
                event -> {
                    if (FieldActions.use(
                            event.getLevel(),
                            event.getEntity(),
                            event.getHand(),
                            event.getPos(),
                            event.getHitVec().getDirection())) {
                        event.setCancellationResult(InteractionResult.SUCCESS);
                        event.setCanceled(true);
                    }
                });
    }

    static String name(Block block) {
        return String.valueOf(BuiltInRegistries.BLOCK.getKey(block));
    }
}
