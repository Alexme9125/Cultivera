package com.cultivera.cvera.food;

import com.cultivera.cvera.GameBindings;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

final class WineAttrs {
    private WineAttrs() {}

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
                player.getAttribute(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED),
                "swim",
                swim,
                true);
    }

    static void absorption(Player player, int max) {
        apply(player.getAttribute(Attributes.MAX_ABSORPTION), "absorption", max, false);
    }

    static boolean food(ItemStack stack) {
        return stack.has(net.minecraft.core.component.DataComponents.FOOD);
    }

    private static void apply(
            AttributeInstance attribute, String key, double value, boolean multiply) {
        if (attribute == null) return;
        var id = GameBindings.parse("cvera:tasting/" + key);
        var previous = attribute.getModifier(id);
        if (previous != null) {
            if (previous.amount() == value) return;
            attribute.removeModifier(id);
        }
        if (value != 0)
            attribute.addTransientModifier(
                    new AttributeModifier(
                            id,
                            value,
                            multiply
                                    ? AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                                    : AttributeModifier.Operation.ADD_VALUE));
    }
}
