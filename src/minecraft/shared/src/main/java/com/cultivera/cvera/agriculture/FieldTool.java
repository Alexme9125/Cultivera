package com.cultivera.cvera.agriculture;

import com.cultivera.cvera.GameBindings;
import com.cultivera.cvera.SaveTags;
import com.machinera.mhera.api.crop.minecraft.CropSeedAccess.Seed;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** The brush stores a bounded, single-source pollen sample. A tape holds one exact lineage. */
final class FieldTool extends ToolBody {
    private final String type;

    FieldTool(String type) {
        super(GameBindings.item(type).stacksTo(1));
        this.type = type;
    }

    boolean tape() {
        return type.equals("seed_tape");
    }

    int capacity() {
        return tape() ? 16 : type.equals("silk_brush") ? 4 : 1;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return remaining(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return (13 * remaining(stack) + capacity() - 1) / capacity();
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return tape() ? 0x60b86a : 0xe7b73a;
    }

    static Component name(String id) {
        return Component.translatable("block." + id.replace(':', '.') + "_crop");
    }

    static Component message(String key, Object... args) {
        return Component.translatable("message.cvera.field." + key, args);
    }

    static void describe(ItemStack stack, Consumer<Component> lines) {
        boolean tape = ((FieldTool) stack.getItem()).tape();
        var from = sample(stack);
        if (from != null) {
            lines.accept(
                    message(
                            tape ? "tape_load" : "pollen",
                            name(from.speciesId()),
                            remaining(stack)));
        } else if (remaining(stack) > 0) lines.accept(message("unavailable"));
        lines.accept(message(tape ? "load" : "brush"));
        lines.accept(message(tape ? "guide_tape" : "guide_brush"));
    }

    static int remaining(ItemStack stack) {
        return (int)
                Math.max(
                        0L,
                        Math.min(
                                ((FieldTool) stack.getItem()).capacity(),
                                SaveTags.getLong(read(stack), "uses")));
    }

    static Seed sample(ItemStack stack) {
        return remaining(stack) <= 0
                ? null
                : FieldRoot.decode(SaveTags.getString(read(stack), "sample"));
    }

    static void fill(ItemStack tool, Seed from, int uses) {
        var tag = new CompoundTag();
        if (uses > 0) {
            tag.putString("sample", FieldRoot.encode(from));
            tag.putLong("uses", Math.min(((FieldTool) tool.getItem()).capacity(), uses));
        }
        write(tool, tag);
    }
}
