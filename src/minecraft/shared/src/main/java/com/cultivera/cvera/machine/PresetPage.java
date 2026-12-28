package com.cultivera.cvera.machine;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** A small server-owned window into the recipe list. Preview icons are never inventory slots. */
public final class PresetPage {
    /** Four rows of results with recipe source, nine ingredients, vessel and auxiliary input. */
    public static final int SIZE = 16,
            VESSEL = SIZE + 9,
            RESULT = VESSEL + 1,
            ACCESSORY = RESULT + 1;

    /** An ingredient icon may raise or lower its saved ratio. */
    public static final int MORE = 80, LESS = 89;

    private static final int FLAGS = ACCESSORY + 1;
    private int[] ratios = new int[0];

    /**
     * Vanilla container intents. Selection includes the current page parity to reject late clicks.
     */
    public static final int PREVIOUS = 6, NEXT = 7, CLEAR = 8;

    private static final int FIRST = 48;
    private final Map<String, MachinePreset> recipes;
    private final List<String> ids;
    private final int[] icons = new int[FLAGS + SIZE];
    private int page;
    private String current;
    private int selected;

    PresetPage(MachineNode node) {
        recipes = node == null ? Map.of() : node.presets();
        ids = List.copyOf(recipes.keySet());
        if (node != null) {
            page = Math.max(0, ids.indexOf(node.presetId())) / SIZE;
            update(node);
        }
    }

    boolean valid(MachineNode node) {
        return recipes == node.presets();
    }

    int update(MachineNode node) {
        if (node.presetId().equals(current) && java.util.Arrays.equals(node.ratios, ratios))
            return selected;
        ratios = node.ratios.clone();
        current = node.presetId();
        selected = current.isEmpty() ? 0 : ids.indexOf(current) + 1;
        if (!current.isEmpty() && selected == 0) selected = -1;
        java.util.Arrays.fill(icons, 0);
        for (int i = 0; i < SIZE && page * SIZE + i < ids.size(); i++) {
            var entry = recipes.get(ids.get(page * SIZE + i));
            icons[i] = encode(entry.result());
            icons[FLAGS + i] =
                    entry.flexible()
                            ? 2
                            : entry.accessory() != null
                                                    && !node.layout.path().equals("electric_board")
                                            || ids.get(page * SIZE + i)
                                                    .startsWith("kaleidoscope_cookery:")
                                    ? 1
                                    : 0;
        }
        var recipe = recipes.get(current);
        if (recipe != null) {
            for (int i = 0; i < recipe.parts().size(); i++) {
                var part = recipe.parts().get(i).example();
                if (recipe.flexible() && ratios.length == recipe.parts().size())
                    part.setCount(ratios[i]);
                icons[SIZE + i] = encode(part);
            }
            if (recipe.accessory() != null) icons[ACCESSORY] = encode(recipe.accessory().example());
            icons[VESSEL] = encode(recipe.vessel());
            icons[RESULT] = encode(recipe.result());
        }
        return selected;
    }

    void focus(String id) {
        page = Math.max(0, ids.indexOf(id)) / SIZE;
        current = null;
    }

    int page() {
        return page;
    }

    int pages() {
        return Math.max(1, (ids.size() + SIZE - 1) / SIZE);
    }

    /** Button number for one cell on a visible page. */
    public static int choice(int page, int cell) {
        return FIRST + (page & 1) * SIZE + cell;
    }

    boolean click(MachineNode node, int button) {
        if (button == PREVIOUS || button == NEXT) {
            page = Math.floorMod(page + (button == NEXT ? 1 : -1), pages());
            current = null;
            return true;
        }
        if (button >= MORE && button < LESS + 9)
            return node.adjustIngredient((button - MORE) % 9, button < LESS ? 1 : -1);
        if (button == CLEAR) return node.selectPreset("");
        int cell = button - choice(page, 0);
        int index = page * SIZE + cell;
        return cell >= 0 && cell < SIZE && index < ids.size() && node.selectPreset(ids.get(index));
    }

    // Only item registry IDs and result counts cross the wire. The registered recipe assembles
    // the actual component-bearing stacks on the server.
    private static int encode(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        return Item.getId(stack.getItem()) | Math.min(255, stack.getCount()) << 24;
    }

    /** Distinguishes ordinary, Cookery and adjustable recipes in the menu. */
    public int kind(int cell) {
        return icons[FLAGS + cell];
    }

    /** Reconstructs a display-only icon from the server's preview. */
    public ItemStack icon(int index) {
        int code = icons[index];
        return code == 0 ? ItemStack.EMPTY : new ItemStack(Item.byId(code & 0xffffff), code >>> 24);
    }

    void bind(Consumer<DataSlot> add) {
        for (int i = 0; i < icons.length; i++) {
            add.accept(word(i, 0));
            add.accept(word(i, 16));
        }
    }

    private DataSlot word(int i, int shift) {
        return new DataSlot() {
            @Override
            public int get() {
                return (short) (icons[i] >>> shift);
            }

            @Override
            public void set(int value) {
                icons[i] = (icons[i] & ~(65535 << shift)) | ((value & 65535) << shift);
            }
        };
    }
}
