package com.cultivera.cvera.cellar;

import static com.cultivera.cvera.SaveTags.*;

import com.cultivera.cvera.GuideTriggers;
import com.cultivera.cvera.agriculture.FieldVarieties;
import com.cultivera.cvera.catalog.Catalogs;
import com.machinera.mhera.world.MachineAutomation;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** A per-player catalog of tasted notes. A plain book turns pages without being consumed. */
public final class WineGuide {
    private WineGuide() {}

    private static final String KEY = "cvera_cellar_book";
    private static final List<String> CROPS =
            java.util.stream.Stream.concat(
                            FieldVarieties.FOUNDERS.stream(), FieldVarieties.HYBRIDS.stream())
                    .filter(name -> FieldVarieties.flavored("cvera:" + name))
                    .toList();

    /** Check just the two barrel blocks when a sneaking book holder bypasses a normal use. */
    public static boolean sneaking(Level level, BlockPos pos, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()
                || hand != InteractionHand.MAIN_HAND
                || !player.getItemInHand(hand).is(Items.BOOK)) return false;
        var item = level.getBlockState(pos).getBlock().asItem();
        String id = MachineAutomation.id(item.getDefaultInstance());
        return id.equals("cvera:barrel") || id.equals("cvera:iron_barrel");
    }

    /** Preserve journal pages across both End transitions and player respawns. */
    public static void copy(Player from, Player to) {
        if (from.getPersistentData().contains(KEY))
            to.getPersistentData().put(KEY, getCompound(from.getPersistentData(), KEY).copy());
    }

    /** Unlock only the specific observed note and its completed grade. */
    public static void record(Player player, ItemStack stack) {
        if (!(player instanceof ServerPlayer sp) || stack.isEmpty()) return;
        String note = WineData.flavor(stack);
        if (note.isEmpty()) return;
        String item = MachineAutomation.id(stack);
        var wine =
                Catalogs.active().wines().values().stream()
                        .filter(w -> w.bottle().equals(item))
                        .findFirst()
                        .orElse(null);
        if (wine == null) return;
        String wood = WineData.wood(stack);
        int rank =
                WineFlavor.blend(note, wood, wine.grade())
                        ? 3
                        : wine.grade() >= 2 && !wood.isEmpty() && !wood.equals("cold") ? 2 : 1;
        var data = getCompound(sp.getPersistentData(), KEY);
        if (getInt(data, note) >= rank) return;
        data.putInt(note, rank);
        sp.getPersistentData().put(KEY, data);
        if (sp.connection != null && (rank == 3 || WineFlavor.match(note).isEmpty()))
            sp.sendSystemMessage(
                    line(
                                    "discovered",
                                    Component.translatable(
                                            (rank == 3 ? "cvera.blend." : "cvera.flavor.") + note))
                            .withStyle(ChatFormatting.GOLD));
    }

    private static net.minecraft.network.chat.MutableComponent line(String key, Object... args) {
        return Component.translatable("cvera.guide." + key, args);
    }

    /** Show one translated page, advancing or reversing on subsequent uses. */
    public static void read(ServerPlayer player) {
        var data = getCompound(player.getPersistentData(), KEY);
        int pages = CROPS.size() + 3;
        int page =
                data.contains("page")
                        ? Math.floorMod(
                                getInt(data, "page") + (player.isShiftKeyDown() ? -1 : 1), pages)
                        : 0;
        data.putInt("page", page);
        player.getPersistentData().put(KEY, data);
        var notes =
                WineFlavor.flavors().stream()
                        .filter(name -> !WineFlavor.match(name).isEmpty())
                        .toList();
        long known = notes.stream().filter(name -> getInt(data, name) == 3).count();
        String crop = page > 1 && page < pages - 1 ? CROPS.get(page - 2) : "";
        var title =
                crop.isEmpty()
                        ? line(page == 0 ? "basics" : page == 1 ? "food" : "hybrid")
                        : Component.translatable("item.cvera." + crop);
        var msg =
                line("header", page + 1, pages, title, known, notes.size())
                        .withStyle(ChatFormatting.GOLD);
        Set<String> paired = GuideTriggers.earned(player, "brew/cellar_book");
        if (page == 0) {
            for (var key : List.of("start", "rounds", "chips", "loss"))
                msg.append("\n").append(line(key).withStyle(ChatFormatting.WHITE));
        } else if (page == 1) {
            for (var key : List.of("serving", "alcohol", "sober", "mash"))
                msg.append("\n").append(line(key).withStyle(ChatFormatting.WHITE));
            msg.append("\n")
                    .append(
                            line("pair_count", paired.size(), notes.size())
                                    .withStyle(ChatFormatting.AQUA));
        } else if (page == pages - 1) {
            var flight = GuideTriggers.earned(player, "brew/flights");
            for (String id : List.of("dewberry", "golden_hops")) {
                boolean saved = flight.contains(id);
                msg.append("\n")
                        .append(
                                line(
                                                saved ? "seed_saved" : "seed_missing",
                                                Component.translatable("item.cvera." + id))
                                        .withStyle(
                                                saved
                                                        ? ChatFormatting.GREEN
                                                        : ChatFormatting.GRAY));
            }
            msg.append("\n").append(line("mixed").withStyle(ChatFormatting.WHITE));
            mixed(msg, data, flight, "tart", "citrus", "green_citrus");
            mixed(msg, data, flight, "tart", "peach", "green_peach");
            mixed(msg, data, flight, "fresh", "citrus", "orange");
            mixed(msg, data, flight, "fresh", "peach", "honey_peach");
        } else {
            for (int branch = 1; branch <= 2; branch++) {
                String note = FieldVarieties.flavor("cvera:" + crop, branch);
                String wood = WineFlavor.match(note);
                var name = Component.translatable("cvera.flavor." + note);
                int rank = getInt(data, note);
                msg.append("\n");
                if (rank == 0) msg.append(line("hint", name).withStyle(ChatFormatting.GRAY));
                else if (rank < 3) {
                    var hint =
                            rank == 1
                                    ? line("hint." + wood)
                                    : line(
                                            "finish",
                                            Component.translatable(
                                                    "item.cvera.toasted_" + wood + "_chips"));
                    msg.append(line("try", name, hint).withStyle(ChatFormatting.YELLOW));
                    if (rank == 1)
                        msg.append(" ").append(line("refine").withStyle(ChatFormatting.GRAY));
                } else {
                    msg.append(
                            line(
                                            "recipe",
                                            name,
                                            Component.translatable(
                                                    "item.cvera.toasted_" + wood + "_chips"),
                                            Component.translatable("cvera.blend." + note))
                                    .withStyle(ChatFormatting.GREEN));
                    boolean served = paired.contains(note);
                    msg.append(" ")
                            .append(
                                    line(served ? "served" : "serve")
                                            .withStyle(
                                                    served
                                                            ? ChatFormatting.AQUA
                                                            : ChatFormatting.YELLOW));
                    msg.append("\n")
                            .append(
                                    Component.translatable("cvera.blend_effect." + note)
                                            .withStyle(ChatFormatting.WHITE));
                }
            }
        }
        msg.append("\n").append(line("more").withStyle(ChatFormatting.GRAY));
        if (player.connection != null) player.sendSystemMessage(msg);
    }

    private static void mixed(
            net.minecraft.network.chat.MutableComponent msg,
            CompoundTag data,
            Set<String> flight,
            String fruit,
            String hops,
            String result) {
        boolean known = getInt(data, result) > 0;
        msg.append("\n")
                .append(
                        line(
                                        "recipe",
                                        Component.translatable("cvera.flavor." + fruit),
                                        Component.translatable("cvera.flavor." + hops),
                                        known
                                                ? Component.translatable("cvera.flavor." + result)
                                                : line("unknown"))
                                .withStyle(known ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        if (known) {
            boolean tasted = flight.contains(result);
            msg.append(" ")
                    .append(
                            line(tasted ? "tasted" : "taste")
                                    .withStyle(
                                            tasted ? ChatFormatting.AQUA : ChatFormatting.YELLOW));
        }
    }
}
