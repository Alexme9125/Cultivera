package com.cultivera.cvera.cellar;

import com.cultivera.cvera.SaveTags;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** A finite stamp, compatible with otherwise unmodified ingredient and bottle stacks. */
public final class WineData {
    private static final String FLAVOR = "cvera_flavor";
    private static final String WOOD = "cvera_wood";

    private WineData() {}

    /** Read a known raw or co-fermented flavor. */
    public static String flavor(ItemStack stack) {
        String note = SaveTags.getString(WineTag.read(stack), FLAVOR);
        return WineFlavor.flavors().contains(note) ? note : "";
    }

    /** Read a known cask wood or cold steep marker. */
    public static String wood(ItemStack stack) {
        String wood = SaveTags.getString(WineTag.read(stack), WOOD);
        return WineFlavor.wood(wood) ? wood : "";
    }

    /** Set the stamp in place. Empty values erase only this module's own keys. */
    public static ItemStack apply(ItemStack stack, String flavor, String wood) {
        if (!flavor.isEmpty() && !WineFlavor.flavors().contains(flavor)
                || !wood.isEmpty() && !WineFlavor.wood(wood))
            throw new IllegalArgumentException("Unknown cellar stamp: " + flavor + "/" + wood);
        var data = WineTag.read(stack);
        if (flavor.isEmpty()) data.remove(FLAVOR);
        else data.putString(FLAVOR, flavor);
        if (wood.isEmpty()) data.remove(WOOD);
        else data.putString(WOOD, wood);
        WineTag.write(stack, data);
        return stack;
    }

    /** Reject unknown metadata, invalid types and any additional component changes. */
    public static boolean clean(ItemStack stack) {
        if (stack.isEmpty() || !WineTag.plain(stack)) return false;
        var data = WineTag.read(stack);
        for (String key : SaveTags.keys(data)) {
            if (key.equals(FLAVOR)) {
                if (!WineFlavor.flavors().contains(SaveTags.getString(data, key))) return false;
            } else if (key.equals(WOOD)) {
                if (!WineFlavor.wood(SaveTags.getString(data, key))) return false;
            } else return false;
        }
        return true;
    }

    /** Tasting notes for the current bottle or an output preview. */
    public static void describe(List<Component> lines, String flavor, String wood, int grade) {
        if (!WineFlavor.flavors().contains(flavor)) flavor = "";
        if (!flavor.isEmpty())
            lines.add(
                    Component.translatable(
                            "tooltip.cvera.flavor",
                            Component.translatable("cvera.flavor." + flavor)));
        if (WineFlavor.wood(wood) && (grade >= 2 || wood.equals("cold")))
            lines.add(
                    Component.translatable(
                            "tooltip.cvera.wood", Component.translatable("cvera.wood." + wood)));
        if (flavor.isEmpty()) return;
        if (WineFlavor.blend(flavor, wood, grade)) {
            lines.add(
                    Component.translatable("cvera.blend." + flavor)
                            .withStyle(net.minecraft.ChatFormatting.GOLD));
            lines.add(Component.translatable("cvera.blend_effect." + flavor));
        }
        lines.add(Component.translatable("cvera.note." + flavor));
        if (wood.equals("cold")) {
            lines.add(Component.translatable("tooltip.cvera.cold"));
        } else {
            var meals = Component.empty();
            for (String family : WineFlavor.pairings(flavor, wood, grade).split(" ")) {
                if (!meals.getSiblings().isEmpty()) meals.append(" / ");
                meals.append(Component.translatable("cvera.meal." + family));
            }
            lines.add(Component.translatable("tooltip.cvera.pairing", meals));
        }
    }
}
