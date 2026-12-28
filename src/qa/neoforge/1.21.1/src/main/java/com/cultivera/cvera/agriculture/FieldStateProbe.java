package com.cultivera.cvera.agriculture;

import net.minecraft.server.level.ServerLevel;

/** Exercise the real loader serializer in a fresh block entity, without a full chunk unload. */
final class FieldStateProbe {
    private FieldStateProbe() {}

    static FieldRoot reload(ServerLevel world, FieldRoot original) {
        var pos = original.getBlockPos();
        var target = new FieldRoot(pos, world.getBlockState(pos));
        var lookup = world.registryAccess();
        target.loadWithComponents(original.saveWithFullMetadata(lookup), lookup);
        world.setBlockEntity(target);
        return target;
    }
}
