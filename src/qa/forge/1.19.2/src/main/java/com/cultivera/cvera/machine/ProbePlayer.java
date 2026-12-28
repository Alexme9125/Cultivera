package com.cultivera.cvera.machine;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

final class ProbePlayer {
    private ProbePlayer() {}

    static ServerPlayer create(ServerLevel world, GameProfile profile) {
        return new ServerPlayer(world.getServer(), world, profile, null);
    }
}
