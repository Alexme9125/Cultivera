package com.cultivera.cvera.agriculture;

import net.minecraft.server.level.ServerLevel;

/** Exercise the real loader serializer in a fresh block entity, without a full chunk unload. */
final class FieldStateProbe {
    private FieldStateProbe() {}

    static FieldRoot reload(ServerLevel world, FieldRoot original) {
        var pos = original.getBlockPos();
        var target = new FieldRoot(pos, world.getBlockState(pos));
        var lookup = world.registryAccess();
        target.loadCustomOnly(
                net.minecraft.world.level.storage.TagValueInput.create(
                        net.minecraft.util.ProblemReporter.DISCARDING,
                        lookup,
                        original.saveWithoutMetadata(lookup)));
        world.setBlockEntity(target);
        return target;
    }
}
