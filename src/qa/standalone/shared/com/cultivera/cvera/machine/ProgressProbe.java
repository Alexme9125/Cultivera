package com.cultivera.cvera.machine;

import com.cultivera.cvera.SaveTags;
import com.mojang.logging.LogUtils;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.level.ServerPlayer;

/** Inspect the server advancement manager without granting anything. */
public final class ProgressProbe {
    private ProgressProbe() {}

    private static Set<String> discoveries(ServerPlayer player) {
        return SaveTags.keys(player.getPersistentData()).stream()
                .filter(
                        key ->
                                key.startsWith("mhera.breeding/")
                                        && SaveTags.getBoolean(player.getPersistentData(), key))
                .collect(Collectors.toSet());
    }

    static void respawn(ServerPlayer actor, Supplier<ServerPlayer> spawn) {
        var expected = discoveries(actor);
        var species =
                expected.stream()
                        .map(k -> k.substring(k.lastIndexOf('|') + 1))
                        .collect(Collectors.toSet());
        FarmChecks.test(
                expected.size() == 41
                        && species.stream().filter(id -> id.startsWith("mhera:")).count() == 33
                        && species.stream().filter(id -> id.startsWith("cvera:")).count() == 8,
                "Initial frame and field journal: " + expected.size());
        actor.getPersistentData().putBoolean("cvera_qa_scratch", true);
        for (boolean keepEverything : new boolean[] {false, true}) {
            var replacement = spawn.get();
            replacement.restoreFrom(actor, keepEverything);
            var actual = discoveries(replacement);
            FarmChecks.test(
                    expected.equals(actual),
                    "Lost breeding journal on "
                            + (keepEverything ? "End return" : "death")
                            + ": "
                            + actual.size());
            FarmChecks.test(
                    replacement.getPersistentData().contains("cvera_cellar_book"),
                    "Lost wine journal");
            if (!keepEverything)
                FarmChecks.test(
                        !replacement.getPersistentData().contains("cvera_qa_scratch"),
                        "Unrelated data copied on death");
            actor = replacement;
        }
        LogUtils.getLogger()
                .info(
                        "CVERA RESPAWN OK 41 discoveries and wine journal after death and End return");
    }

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
