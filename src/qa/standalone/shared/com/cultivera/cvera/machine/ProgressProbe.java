package com.cultivera.cvera.machine;

import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.level.ServerPlayer;

/** Inspect the server advancement manager without granting anything. */
public final class ProgressProbe {
    private ProgressProbe() {}

    private static AdvancementProgress read(ServerPlayer player, String id) {
        var progress = BaseTests.progress(player, id);
        FarmChecks.test(progress != null, "Missing advancement " + id);
        return progress;
    }

    /** Query completion, including all required groups. */
    public static boolean done(ServerPlayer player, String id) {
        return read(player, id).isDone();
    }

    /** Count distinct earned criteria. */
    public static int count(ServerPlayer player, String id) {
        int earned = 0;
        for (String ignored : read(player, id).getCompletedCriteria()) earned++;
        return earned;
    }

    /** Query a specific criterion in the player's own record. */
    public static boolean has(ServerPlayer player, String id, String criterion) {
        for (String name : read(player, id).getCompletedCriteria())
            if (criterion.equals(name)) return true;
        return false;
    }
}
