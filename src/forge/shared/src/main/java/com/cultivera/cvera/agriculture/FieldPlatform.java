package com.cultivera.cvera.agriculture;

import java.util.function.Supplier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Keeps crop-root registration and loader event wiring out of common field logic. */
public final class FieldPlatform {
    private FieldPlatform() {}

    static Supplier<BlockEntityType<FieldRoot>> root;

    /** Install only after the crop block suppliers have been registered. */
    public static void install(IEventBus bus) {
        DeferredRegister<BlockEntityType<?>> types =
                DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, "cvera");
        root =
                types.register(
                        "field_root",
                        () ->
                                BlockEntityType.Builder.of(FieldRoot::new, Fields.crops())
                                        .build(null));
        types.register(bus);
        MinecraftForge.EVENT_BUS.addListener(
                (ItemTooltipEvent event) ->
                        FieldHarvest.tooltip(event.getItemStack(), event.getToolTip()));
        MinecraftForge.EVENT_BUS.addListener(
                (PlayerInteractEvent.RightClickBlock event) -> {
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
        return String.valueOf(ForgeRegistries.BLOCKS.getKey(block));
    }
}
