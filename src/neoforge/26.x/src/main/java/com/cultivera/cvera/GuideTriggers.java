package com.cultivera.cvera;

import com.machinera.mhera.world.MachineAutomation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;

/** Server-side advancement bridge. The vanilla player record owns all collection progress. */
public final class GuideTriggers {
    private GuideTriggers() {}

    /** Grant one loaded Cultivera criterion to the player who performed the action. */
    public static void award(Player player, String path, String criterion) {
        if (!(player instanceof ServerPlayer sp) || sp instanceof FakePlayer || sp.isSpectator())
            return;
        var server = sp.level().getServer();
        if (server == null) return;
        var entry = server.getAdvancements().get(GameBindings.parse("cvera:" + path));
        if (entry != null && entry.value().criteria().containsKey(criterion))
            sp.getAdvancements().award(entry, criterion);
    }

    /**
     * Read the player's native collection marks for the cellar journal, including after reloads.
     */
    public static java.util.Set<String> earned(ServerPlayer sp, String path) {
        if (sp instanceof FakePlayer) return java.util.Set.of();
        var server = sp.level().getServer();
        if (server == null) return java.util.Set.of();
        var entry = server.getAdvancements().get(GameBindings.parse("cvera:" + path));
        if (entry == null) return java.util.Set.of();
        var marks = new java.util.HashSet<String>();
        sp.getAdvancements().getOrStartProgress(entry).getCompletedCriteria().forEach(marks::add);
        return marks;
    }

    /** Invoked on successful extraction from an electric pot's served output. */
    public static void meal(Player player, ItemStack stack) {
        if (MachineAutomation.id(stack).equals("farmersdelight:tomato_sauce"))
            award(player, "first_meal", "meal");
    }
}
