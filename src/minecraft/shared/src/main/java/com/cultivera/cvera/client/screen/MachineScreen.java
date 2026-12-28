package com.cultivera.cvera.client.screen;

import static com.cultivera.cvera.client.screen.MachinePanel.*;

import com.cultivera.cvera.catalog.Catalogs;
import com.cultivera.cvera.machine.MachineLayout;
import com.cultivera.cvera.machine.MachineLayout.Area;
import com.cultivera.cvera.machine.MachineMenu;
import com.cultivera.cvera.machine.MachineMenu.Field;
import com.cultivera.cvera.machine.MachineStatus;
import com.cultivera.cvera.ports.FaceRoutes;
import com.cultivera.cvera.ports.FaceRoutes.Channel;
import com.machinera.mhera.gui.PanelCanvas;
import com.machinera.mhera.industrial.WorkshopPlatform;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;

/** Shared native panel. All mutations are container intents, never local inventory writes. */
final class MachineScreen extends MachineKeys {
    private static final Field[] AMOUNT = {Field.AMOUNT0, Field.AMOUNT1, Field.AMOUNT2};
    private static final Field[] FLUID = {Field.ID0, Field.ID1, Field.ID2};
    private static final Field[] DOSE = {Field.DOSE0, Field.DOSE1, Field.DOSE2};
    private final MachineLayout layout;
    private final FaceRoutes routes;
    private final Area status;
    private final List<Area> main, ports;
    private final Area readout;
    private final PresetPanel presets;
    private final boolean industrial, cultureSlot;
    private boolean sides;
    private int confirmingGrade = -1;
    private long confirmUntil;
    private int face;
    private int focus = -1;

    MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, menu.layout().width(), menu.layout().height());
        layout = menu.layout();
        industrial = layout.path().equals("industrial_brewer");
        cultureSlot = industrial && Catalogs.modules().enabled("ecera");
        routes = new FaceRoutes(layout);
        status = gauge("status");
        var header = new ArrayList<Area>();
        header.add(new Area("ports", 153, 4, 14, 12));
        header.add(new Area("signal", 138, 4, 14, 12));
        header.add(new Area("lock", 9, 4, 14, 12));
        if (!layout.passive()) header.add(new Area("cancel", 24, 4, 14, 12));
        presets = layout.hasPresets() ? new PresetPanel(menu, gauge("presets")) : null;
        if (presets != null) presets.controls(header);
        ports = portControls(header);
        int x = status.x();
        if (layout.modes() > 1) {
            int width = layout.passive() ? 51 : 41;
            header.add(new Area("mode", x, status.y(), width, status.h()));
            x += width + 1;
        }
        if (layout.path().equals("iron_barrel")) {
            header.add(new Area("batches", x, status.y(), 41, status.h()));
            x += 42;
        }
        readout = new Area("readout", x, status.y(), status.x() + status.w() - x, status.h());
        if (layout.passive()) {
            var rounds = gauge("rounds");
            header.add(new Area("valve", rounds.x(), rounds.y() + rounds.h() - 16, rounds.w(), 16));
        }
        main = List.copyOf(header);
    }

    private Area gauge(String name) {
        return layout.gauges().stream()
                .filter(a -> a.role().equals(name))
                .findFirst()
                .orElseThrow();
    }

    private List<Area> portControls(List<Area> header) {
        var controls = new ArrayList<>(header);
        var channels =
                Arrays.stream(Channel.values()).filter(c -> routes.options(c).size() > 1).toList();
        int x = status.x() + 25;
        controls.add(new Area("side", status.x(), status.y(), 24, status.h()));
        int span = status.w() - 24;
        for (int i = 0; i < channels.size(); i++) {
            int end = status.x() + 24 + span * (i + 1) / channels.size();
            controls.add(new Area(channels.get(i).name(), x, status.y(), end - x, status.h()));
            x = end + 1;
        }
        return List.copyOf(controls);
    }

    private List<Area> controls() {
        if (sides) return ports;
        if (layout.passive() && (read(Field.DURATION) <= 0 || read(Field.OPENED) != 0)) {
            confirmingGrade = -1;
            return main.subList(0, main.size() - 1);
        }
        return main;
    }

    private boolean confirming() {
        return confirmingGrade == read(Field.GRADE) && System.nanoTime() < confirmUntil;
    }

    private int tankIndex(Area area) {
        for (int i = 0; i < layout.tanks().size(); i++) {
            if (layout.tanks().get(i).area().equals(area)) return i;
        }
        throw new IllegalStateException("Missing tank for " + area.role());
    }

    private static Component t(String key, Object... args) {
        return Component.translatable("gui.cvera.machine." + key, args);
    }

    private int read(Field field) {
        return menu.value(field);
    }

    private MachineStatus reason() {
        var states = MachineStatus.values();
        int index = read(Field.STATUS);
        return index >= 0 && index < states.length ? states[index] : MachineStatus.INVALID;
    }

    private Component statusLabel(MachineStatus reason) {
        if (layout.passive() && confirming() && confirmingGrade == 0) return t("discard");
        if (reason == MachineStatus.IDLE && read(Field.PRESET) > 0) return t("waiting_ingredients");
        var label = t(reason.name().toLowerCase(Locale.ROOT)).copy();
        if (industrial && read(Field.DOSE2) > 0)
            return label.append(" · " + read(Field.DOSE2) + " mB");
        if (layout.path().equals("distiller") && read(Field.YIELD) > 0)
            return label.append(" ").append(t("distilled", read(Field.YIELD), read(Field.YIELD)));
        if (read(Field.YIELD) > 0) label.append(" ").append(t("net", read(Field.YIELD)));
        return label;
    }

    private String route(Channel channel) {
        int value =
                read(
                        switch (channel) {
                            case ITEM -> Field.ITEM;
                            case FLUID -> Field.FLUID;
                            case POWER -> Field.FE;
                        });
        int option = (value >>> (4 * face)) & 15;
        var choices = routes.options(channel);
        return choices.get(option < choices.size() ? option : 0);
    }

    private Component mode() {
        if (layout.passive())
            return Component.translatable("grade.cvera." + (read(Field.MODE) + 1));
        return t(
                switch (layout.path()) {
                            case "food_processor" -> "grind.";
                            case "porridge_cooker" -> "steam.";
                            case "rectifier" -> "rectify.";
                            default -> "mode.";
                        }
                        + read(Field.MODE));
    }

    @Override
    protected void paint(PanelCanvas c) {
        paint(c, -1, -1);
    }

    @Override
    protected void paint(PanelCanvas c, int mouseX, int mouseY) {
        chassis(c, menu);
        c.fittedText(title, 88, 6, 96, INK);
        for (var a : layout.gauges()) {
            switch (a.role()) {
                case "presets" -> presets.paint(c);
                case "energy" ->
                        power(c, a, menu.valueLong(Field.ENERGY), menu.valueLong(Field.CAPACITY));
                case "progress" ->
                        progress(c, a, layout.path(), read(Field.PROGRESS), read(Field.DURATION));
                case "dock" -> {
                    lcd(c, a.x(), a.y(), a.w(), a.h());
                    int center = a.x() + a.w() / 2;
                    int x = center - 32;
                    for (String tool : List.of("pot", "board", "skillet")) {
                        c.blit(
                                "cvera:textures/block/electric_" + tool,
                                x,
                                a.y() + 7,
                                0,
                                0,
                                16,
                                16,
                                16,
                                16);
                        x += 24;
                    }
                    c.fittedText(t("dock"), center, a.y() + 31, a.w() - 8, LCD);
                }
                case "rounds" -> rounds(c, a);
                case "status" -> {
                    if (sides) continue;
                    var r = readout;
                    lcd(c, r.x(), r.y(), r.w(), r.h());
                    var reason = reason();
                    int ink =
                            switch (reason) {
                                case RUNNING -> LCD;
                                case READY -> 0xff91ed97;
                                case IDLE -> LIGHT;
                                default -> GOLD;
                            };
                    c.fittedText(statusLabel(reason), r.x() + r.w() / 2, r.y() + 5, r.w() - 6, ink);
                }
                default -> {
                    if (industrial && !cultureSlot && a.role().equals("booster")) continue;
                    int index = tankIndex(a);
                    tank(c, layout.tanks().get(index), read(AMOUNT[index]), read(FLUID[index]));
                }
            }
        }
        if (cultureSlot && read(Field.DOSE1) > 0) {
            lcd(c, 75, 59, 48, 14);
            c.fittedText(Component.literal("+20%"), 99, 62, 44, 0xff91ed97);
        }
        var controls = controls();
        for (int i = 0; i < controls.size(); i++) {
            var a = controls.get(i);
            paintControl(c, a, a.contains(mouseX, mouseY) || i == focus);
            if (i == focus)
                c.fill(a.x() + 1, a.y() + a.h() - 2, a.x() + a.w() - 1, a.y() + a.h() - 1, GOLD);
        }
    }

    private void rounds(PanelCanvas c, Area a) {
        int x = a.x(), y = a.y();
        int current = read(Field.GRADE), target = read(Field.MODE) + 1;
        lcd(c, x, y, a.w(), 33);
        for (int rank = 1; rank <= 3; rank++) {
            int top = y + 3 + (rank - 1) * 10;
            int ink = rank <= current ? GOLD : rank == target ? LCD : 0xff95a6b5;
            c.fill(x + 4, top + 2, x + 8, top + 6, ink);
            if (rank > current) c.fill(x + 5, top + 3, x + 7, top + 5, INK);
            c.fittedText(
                    Component.translatable("grade.cvera." + rank),
                    x + (a.w() + 8) / 2,
                    top,
                    a.w() - 13,
                    ink);
        }
        lcd(c, x, y + 34, a.w(), 7);
        int done = pixels(read(Field.PROGRESS), read(Field.DURATION), a.w() - 4);
        if (done > 0) {
            c.fill(x + 2, y + 36, x + 2 + done, y + 39, 0xff1390ac);
            c.fill(x + 2, y + 36, x + 2 + done, y + 37, LCD);
        }
    }

    private void paintControl(PanelCanvas c, Area a, boolean hover) {
        if (a.role().equals("recipe")
                || a.role().equals("previous")
                || a.role().equals("next")
                || a.role().equals("free")) {
            presets.drawControl(c, a, hover);
            return;
        }
        boolean down =
                switch (a.role()) {
                    case "ports" -> sides;
                    case "signal" -> read(Field.REDSTONE) != 0;
                    case "lock" -> read(Field.FILTER) != 0;
                    case "valve" -> confirming();
                    case "side" -> true;
                    case "ITEM", "FLUID", "POWER" ->
                            !route(Channel.valueOf(a.role())).equals("off");
                    default -> false;
                };
        button(c, a, down, hover);
        switch (a.role()) {
            case "ports", "signal", "lock", "cancel" -> icon(c, a, down, read(Field.REDSTONE));
            case "ITEM", "FLUID", "POWER" -> {
                var channel = Channel.valueOf(a.role());
                channel(c, a, channel, t(route(channel)), down);
            }
            default -> {
                Component text =
                        switch (a.role()) {
                            case "mode" -> mode();
                            case "side" -> t("face." + face);
                            case "batches" -> t("batch", read(Field.BATCHES));
                            case "valve" ->
                                    read(Field.GRADE) == 0
                                            ? t(down ? "confirm_abort" : "abort")
                                            : t(down ? "confirm" : "open");
                            default -> throw new IllegalStateException(a.role());
                        };
                c.fittedText(
                        text,
                        a.x() + a.w() / 2,
                        a.y() + (a.h() - 8) / 2,
                        a.w() - 5,
                        down && a.role().equals("valve") && confirmingGrade == 0
                                ? GOLD
                                : down ? LCD : INK);
            }
        }
    }

    @Override
    boolean machineKey(int key, int modifiers) {
        boolean previous = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
        if (key == GLFW.GLFW_KEY_TAB) {
            int count = controls().size();
            focus =
                    focus < 0
                            ? (previous ? count - 1 : 0)
                            : Math.floorMod(focus + (previous ? -1 : 1), count);
            return true;
        }
        if (focus >= 0
                && (key == GLFW.GLFW_KEY_ENTER
                        || key == GLFW.GLFW_KEY_KP_ENTER
                        || key == GLFW.GLFW_KEY_SPACE)) {
            var controls = controls();
            if (focus >= controls.size()) focus = 0;
            var area = controls.get(focus);
            int action =
                    actionAt(area.x() + area.w() / 2, area.y() + area.h() / 2, previous ? 1 : 0);
            if (action >= 0 && minecraft != null && minecraft.gameMode != null)
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action);
            return true;
        }
        return false;
    }

    @Override
    void drawIcons(PresetPanel.Painter painter) {
        if (presets != null) presets.icons(painter);
    }

    @Override
    protected Component tooltipAt(int x, int y) {
        if (presets != null && gauge("presets").contains(x, y)) return presets.tooltip(x, y);
        for (var control : controls()) {
            if (!control.contains(x, y)) continue;
            return switch (control.role()) {
                case "ports" -> t("configure");
                case "signal" -> t("control." + read(Field.REDSTONE));
                case "lock" -> t(read(Field.FILTER) == 1 ? "unlock" : "lock");
                case "cancel" -> t("cancel");
                case "side" -> t("alternate");
                case "mode" ->
                        layout.passive()
                                ? t("grade", mode())
                                : layout.path().equals("rectifier")
                                        ? t("rectify_hint." + read(Field.MODE))
                                        : null;
                case "valve" ->
                        read(Field.GRADE) == 0
                                ? t("abort_warn")
                                : t(confirming() ? "warn" : "valve");
                case "ITEM", "FLUID", "POWER" ->
                        t(control.role().toLowerCase(Locale.ROOT))
                                .copy()
                                .append(" ")
                                .append(t(route(Channel.valueOf(control.role()))));
                default -> null;
            };
        }
        for (int i = 0; i < layout.size(); i++) {
            var s = layout.slots().get(i);
            if (x < s.x() || x >= s.x() + 16 || y < s.y() || y >= s.y() + 16) continue;
            if (layout.path().equals("distiller"))
                return switch (i) {
                    case 0 -> t("distill_input");
                    case 1 -> t("spirit");
                    case 2 -> t("returned_bottles");
                    default -> t(s.role());
                };
            if (industrial && s.role().equals("ingredient")) return t("feedstock");
            if (s.role().equals("bottle") || s.role().equals("chip")) return t(s.role() + "_hint");
            var result =
                    t(read(Field.PRESET) != 0 && s.role().equals("ingredient")
                                    ? "buffer"
                                    : s.role())
                            .copy();
            if (menu.locked(i)) result.append(" · ").append(t("locked"));
            else if (s.role().equals("sample") || s.role().equals("soil_kept"))
                result.append(" · ").append(t("manual"));
            return result;
        }
        for (var a : layout.gauges()) {
            if (!a.contains(x, y)) continue;
            return switch (a.role()) {
                case "energy" ->
                        t(
                                "cost",
                                menu.valueLong(Field.ENERGY),
                                menu.valueLong(Field.CAPACITY),
                                menu.valueLong(Field.INPUT_LIMIT),
                                menu.valueLong(Field.POWER),
                                Math.multiplyExact(
                                        menu.valueLong(Field.POWER), read(Field.DURATION)));
                case "rounds", "progress" ->
                        t(
                                "elapsed",
                                read(Field.PROGRESS),
                                read(Field.DURATION),
                                menu.valueLong(Field.POWER));
                case "dock" -> t("dock");
                case "status" -> null;
                default -> {
                    boolean booster = industrial && a.role().equals("booster");
                    if (booster && !cultureSlot) yield null;
                    int index = tankIndex(a);
                    Component label =
                            booster
                                    ? t("culture")
                                    : layout.path().equals("rectifier")
                                                    && read(Field.MODE) == 1
                                                    && index == 1
                                            ? t("industrial_spirit")
                                            : t(a.role());
                    yield t(
                            "tank",
                            label,
                            WorkshopPlatform.previewFluid(read(FLUID[index])),
                            read(AMOUNT[index]),
                            layout.tanks().get(index).capacity(),
                            read(DOSE[index]));
                }
            };
        }
        return null;
    }

    @Override
    protected int actionAt(int x, int y, int button) {
        if (button != 0 && button != 1) return -1;
        if (presets != null) {
            int ratio = presets.ratioAction(x, y, button);
            if (ratio >= 0) return ratio;
        }
        for (var control : controls()) {
            if (!control.contains(x, y)) continue;
            if (!control.role().equals("valve")) confirmingGrade = -1;
            return switch (control.role()) {
                case "ports" -> {
                    sides = !sides;
                    yield -1;
                }
                case "signal" -> 1;
                case "lock" -> 2;
                case "cancel" -> 3;
                case "mode" -> 0;
                case "batches" -> 4;
                case "recipe", "previous", "next", "free" -> presets.action(control);
                case "valve" -> {
                    if (confirming()) {
                        confirmingGrade = -1;
                        yield 5;
                    }
                    confirmingGrade = read(Field.GRADE);
                    confirmUntil = System.nanoTime() + 4_000_000_000L;
                    yield -1;
                }
                case "side" -> {
                    face = Math.floorMod(face + (button == 0 ? 1 : -1), 6);
                    yield -1;
                }
                case "ITEM", "FLUID", "POWER" ->
                        (button == 0 ? 10 : 28)
                                + Channel.valueOf(control.role()).ordinal() * 6
                                + face;
                default -> -1;
            };
        }
        confirmingGrade = -1;
        return -1;
    }
}
