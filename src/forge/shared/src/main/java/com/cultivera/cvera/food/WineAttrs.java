package com.cultivera.cvera.food;

import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

final class WineAttrs {
    private WineAttrs() {}

    // Only the five modifier names below ever reach apply. Do not rehash them each player tick.
    private static final java.util.Map<String, java.util.UUID> IDS = new java.util.HashMap<>();

    static void update(
            Player player,
            double speed,
            double attack,
            double knockback,
            double swim,
            boolean drunk) {
        apply(player.getAttribute(Attributes.MOVEMENT_SPEED), "motion", speed, true);
        apply(player.getAttribute(Attributes.MOVEMENT_SPEED), "drunk", drunk ? -.10 : 0, true);
        apply(player.getAttribute(Attributes.ATTACK_SPEED), "attack_speed", attack, true);
        apply(player.getAttribute(Attributes.KNOCKBACK_RESISTANCE), "resistance", knockback, false);
        apply(
                player.getAttribute(net.minecraftforge.common.ForgeMod.SWIM_SPEED.get()),
                "swim",
                swim,
                true);
    }

    static void absorption(Player player, int max) {
        // Forge 1.19 and 1.20 do not cap absorption by an attribute.
    }

    static boolean food(ItemStack stack) {
        return stack.isEdible();
    }

    private static void apply(
            AttributeInstance attribute, String key, double value, boolean multiply) {
        if (attribute == null) return;
        var id =
                IDS.computeIfAbsent(
                        key,
                        name ->
                                java.util.UUID.nameUUIDFromBytes(
                                        ("cvera:tasting/" + name)
                                                .getBytes(
                                                        java.nio.charset.StandardCharsets.UTF_8)));
        var previous = attribute.getModifier(id);
        if (previous != null) {
            if (previous.getAmount() == value) return;
            attribute.removeModifier(id);
        }
        if (value != 0)
            attribute.addTransientModifier(
                    new AttributeModifier(
                            id,
                            "cvera:tasting/" + key,
                            value,
                            multiply
                                    ? AttributeModifier.Operation.MULTIPLY_TOTAL
                                    : AttributeModifier.Operation.ADDITION));
    }
}
