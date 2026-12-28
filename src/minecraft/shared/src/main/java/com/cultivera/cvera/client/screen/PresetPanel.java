package com.cultivera.cvera.client.screen;

import static com.cultivera.cvera.client.screen.MachinePanel.*;

import com.cultivera.cvera.machine.MachineLayout.Area;
import com.cultivera.cvera.machine.MachineMenu;
import com.cultivera.cvera.machine.MachineMenu.Field;
import com.cultivera.cvera.machine.PresetPage;
import com.machinera.mhera.gui.PanelCanvas;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Menu-local, non-inventory recipe cells. No stack can be taken from the preview. */
final class PresetPanel {
    private final MachineMenu menu;
    private final Area zone;
    private final List<Area> choices;

    PresetPanel(MachineMenu menu, Area zone) {
        this.menu = menu;
        this.zone = zone;
        choices =
                java.util.stream.IntStream.range(0, PresetPage.SIZE)
                        .mapToObj(
                                i ->
                                        new Area(
                                                "recipe",
                                                zone.x() + 20 * (i % 4),
                                                zone.y() + 20 * (i / 4),
                                                20,
                                                20))
                        .toList();
    }

    private static Component t(String key) {
        return Component.translatable("gui.cvera.machine." + key);
    }

    void controls(List<Area> list) {
        list.addAll(choices);
        list.add(new Area("previous", zone.x(), zone.y() + 82, 18, 15));
        list.add(new Area("next", zone.x() + 62, zone.y() + 82, 18, 15));
        list.add(new Area("free", zone.x(), zone.y() + 173, 80, 17));
    }

    private int selected() {
        return menu.value(Field.PRESET);
    }

    private int page() {
        return menu.value(Field.PAGE);
    }

    private Area ingredient(int i) {
        return new Area("part", zone.x() + 1 + i % 3 * 18, zone.y() + 116 + i / 3 * 18, 18, 18);
    }

    private Area dish() {
        return new Area("dish", zone.x() + 61, zone.y() + 152, 18, 18);
    }

    private Area extra() {
        return new Area("extra", zone.x() + 61, zone.y() + 116, 18, 18);
    }

    int ratioAction(int x, int y, int button) {
        for (int i = 0; i < Math.min(9, menu.value(Field.FLEXIBLE)); i++) {
            if (ingredient(i).contains(x, y))
                return (button == 0 ? PresetPage.MORE : PresetPage.LESS) + i;
        }
        return -1;
    }

    void paint(PanelCanvas c) {
        int x = zone.x(), y = zone.y(), mid = x + 40;
        if (menu.layout().path().equals("electric_board")) {
            c.fittedText(t("ingredient"), 44, 18, 45, INK);
            c.fittedText(t("tool"), 44, 75, 45, INK);
            c.fittedText(t("output"), 122, 75, 45, INK);
        } else {
            c.fittedText(t("remainder"), 32, 92, 15, INK);
            if (menu.layout().path().equals("electric_skillet")) {
                c.fittedText(t("oil"), 112, 62, 20, INK);
                c.fittedText(t("holding"), 112, 25, 20, INK);
            } else c.fittedText(t("soup"), 134, 68, 24, INK);
        }
        c.fill(x - 5, 6, x - 4, y + zone.h(), 0xff788590);
        c.fill(x - 4, 6, x - 3, y + zone.h(), LIGHT);
        c.fittedText(t("presets"), mid, 6, 78, INK);
        lcd(c, x + 19, y + 82, 42, 15);
        c.fittedText(
                Component.literal((page() + 1) + " / " + Math.max(1, menu.value(Field.PAGES))),
                mid,
                y + 86,
                40,
                LCD);
        lcd(c, x, y + 99, 80, 15);
        var product = menu.book().icon(PresetPage.RESULT);
        c.fittedText(
                selected() < 0
                        ? t("invalid")
                        : product.isEmpty()
                                ? t("pick")
                                : product.getHoverName()
                                        .copy()
                                        .append(
                                                product.getCount() > 1
                                                        ? " ×" + product.getCount()
                                                        : ""),
                mid,
                y + 103,
                76,
                selected() < 0 ? GOLD : LCD);
        c.slot(extra().x() + 1, extra().y() + 1);
        c.fittedText(
                t(menu.value(Field.FLEXIBLE) > 0 ? "flex" : "per_batch"), x + 69, y + 139, 22, INK);
        for (int i = 0; i < 9; i++) {
            var a = ingredient(i);
            c.slot(a.x() + 1, a.y() + 1);
        }
        var dish = dish();
        c.slot(dish.x() + 1, dish.y() + 1);
        if (menu.book().icon(PresetPage.VESSEL).isEmpty())
            c.fill(dish.x() + 6, dish.y() + 8, dish.x() + 12, dish.y() + 10, INK);
    }

    void drawControl(PanelCanvas c, Area a, boolean hover) {
        if (a.role().equals("recipe")) {
            int i = choices.indexOf(a);
            boolean active = selected() == page() * PresetPage.SIZE + i + 1;
            c.fill(
                    a.x(),
                    a.y(),
                    a.x() + 20,
                    a.y() + 20,
                    active ? 0xff058c91 : hover ? GOLD : 0xffb2b9c4);
            c.slot(a.x() + 2, a.y() + 2);
            int kind = menu.book().kind(i);
            if (kind > 0)
                c.fill(a.x() + 1, a.y() + 1, a.x() + 5, a.y() + 4, kind == 2 ? GOLD : 0xff05786a);
            return;
        }
        boolean free = a.role().equals("free") && selected() == 0 && menu.value(Field.FILTER) == 0;
        button(c, a, free, hover);
        c.fittedText(
                switch (a.role()) {
                    case "previous" -> Component.literal("<");
                    case "next" -> Component.literal(">");
                    default -> t("free");
                },
                a.x() + a.w() / 2,
                a.y() + 4,
                a.w() - 4,
                free ? LCD : INK);
    }

    int action(Area a) {
        return switch (a.role()) {
            case "previous" -> PresetPage.PREVIOUS;
            case "next" -> PresetPage.NEXT;
            case "free" -> PresetPage.CLEAR;
            default -> PresetPage.choice(page(), choices.indexOf(a));
        };
    }

    Component tooltip(int x, int y) {
        for (int i = 0; i < choices.size(); i++) {
            if (!choices.get(i).contains(x, y)) continue;
            var stack = menu.book().icon(i);
            if (stack.isEmpty()) return null;
            return stack.getHoverName()
                    .copy()
                    .append(" ×" + stack.getCount())
                    .append(
                            menu.book().kind(i) == 0
                                    ? Component.empty()
                                    : Component.literal(" · ")
                                            .append(
                                                    t(
                                                            menu.book().kind(i) == 2
                                                                    ? "flex"
                                                                    : "cookery")))
                    .append(" · ")
                    .append(
                            t(
                                    menu.value(Field.LOCKS) != 0 || hasMeal()
                                            ? "finish_first"
                                            : "select"));
        }
        for (int i = 0; i < 9; i++)
            if (ingredient(i).contains(x, y)) {
                var stack = menu.book().icon(PresetPage.SIZE + i);
                if (stack.isEmpty()) return null;
                var label = stack.getHoverName().copy().append(" ×" + stack.getCount());
                if (menu.value(Field.FLEXIBLE) > 0) label.append(" · ").append(t("ratio"));
                return label;
            }
        if (extra().contains(x, y)) {
            var stack = menu.book().icon(PresetPage.ACCESSORY);
            if (stack.isEmpty()) return null;
            var hint = stack.getHoverName().copy();
            if (menu.layout().path().equals("electric_pot")
                    && (stack.is(net.minecraft.world.item.Items.WATER_BUCKET)
                            || stack.is(net.minecraft.world.item.Items.LAVA_BUCKET)
                            || stack.is(net.minecraft.world.item.Items.MILK_BUCKET)))
                hint.append(" · ").append(t("base_hint"));
            return hint;
        }
        if (dish().contains(x, y)) {
            var stack = menu.book().icon(PresetPage.VESSEL);
            return stack.isEmpty()
                    ? null
                    : stack.getHoverName()
                            .copy()
                            .append(" ×" + menu.book().icon(PresetPage.RESULT).getCount());
        }
        if (y >= zone.y() + 173) return t("free_hint");
        return null;
    }

    private boolean hasMeal() {
        return menu.layout().group("holding").stream().anyMatch(i -> menu.getSlot(i).hasItem());
    }

    interface Painter {
        void draw(ItemStack stack, int x, int y);
    }

    void icons(Painter painter) {
        var supply = menu.book().icon(PresetPage.ACCESSORY);
        if (!supply.isEmpty()) painter.draw(supply, extra().x() + 1, extra().y() + 1);
        for (int i = 0; i <= PresetPage.VESSEL; i++) {
            var stack = menu.book().icon(i);
            if (stack.isEmpty()) continue;
            var a =
                    i < choices.size()
                            ? choices.get(i)
                            : i == PresetPage.VESSEL ? dish() : ingredient(i - PresetPage.SIZE);
            int padding = (a.w() - 16) / 2;
            painter.draw(stack, a.x() + padding, a.y() + padding);
        }
    }
}
