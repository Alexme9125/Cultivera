package com.cultivera.cvera.food;

import static com.cultivera.cvera.SaveTags.*;

import com.cultivera.cvera.GameBindings;
import com.cultivera.cvera.GuideTriggers;
import com.cultivera.cvera.catalog.Profiles.Wine;
import com.cultivera.cvera.cellar.WineAlcohol;
import com.cultivera.cvera.cellar.WineData;
import com.cultivera.cvera.cellar.WineFlavor;
import com.machinera.mhera.world.MachineAutomation;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The player owns one bottle's ongoing benefits and a separate online-only alcohol clock. */
final class WineSession {
    private static final String KEY = "cvera_cellar";
    private static final Map<Player, Item> HELD = new WeakHashMap<>();

    private WineSession() {}

    private static CompoundTag state(Player player) {
        return getCompound(player.getPersistentData(), KEY);
    }

    private static WineAlcohol alcohol(CompoundTag data) {
        return new WineAlcohol(
                getInt(data, "points"), getInt(data, "elapsed"), getInt(data, "pace"));
    }

    private static void save(Player p, CompoundTag data, WineAlcohol a, boolean reset) {
        data.putInt("points", a.points());
        data.putInt("elapsed", a.elapsed());
        data.putInt("pace", a.pace());
        MealPlatform.indicator(p, true, a.points(), a.remaining(), reset);
    }

    static int points(Player player) {
        return player instanceof ServerPlayer
                ? getInt(state(player), "points")
                : MealPlatform.indicator(player, true);
    }

    static boolean canDrink(Player player) {
        if (points(player) < 7) return true;
        if (player instanceof ServerPlayer sp && sp.connection != null)
            GameBindings.overlay(
                    player,
                    Component.translatable("message.cvera.drunk").withStyle(ChatFormatting.RED));
        return false;
    }

    static int juiceSeconds(String id) {
        if (!id.endsWith("dewberry") && !id.endsWith("dewberry_punch")) return 0;
        int pace = new WineAlcohol(1, 0, 400).juice(id).pace();
        return pace == 400 ? 0 : pace / 20;
    }

    private static Component stage(WineAlcohol a) {
        return Component.translatable("cvera.alcohol." + a.stage());
    }

    static void tooltip(Player player, ItemStack stack, List<Component> lines) {
        if (!(stack.getItem() instanceof Serving serving)) {
            String id = MachineAutomation.id(stack);
            if (id.startsWith("cvera:bottle/mash/")) {
                int grade = id.endsWith("/reserve") ? 3 : id.endsWith("/aged") ? 2 : 1;
                WineData.describe(lines, WineData.flavor(stack), WineData.wood(stack), grade);
                lines.add(
                        Component.translatable("cvera.guide.mash").withStyle(ChatFormatting.GRAY));
            }
            return;
        }
        if (player == null) return;
        var wine = serving.wine();
        if (wine == null) return;
        var before = new WineAlcohol(points(player), 0, 400);
        var after = before.drink(wine.recipe());
        lines.add(
                before.drunk()
                        ? Component.translatable("message.cvera.drunk")
                                .withStyle(ChatFormatting.RED)
                        : Component.translatable(
                                        "tooltip.cvera.preview",
                                        before.points(),
                                        after.points(),
                                        stage(after))
                                .withStyle(
                                        after.drunk() ? ChatFormatting.RED : ChatFormatting.GRAY));
    }

    private static void show(Player p, WineAlcohol a) {
        if (p instanceof ServerPlayer sp && sp.connection != null)
            GameBindings.overlay(
                    p,
                    Component.translatable(
                                    "message.cvera.alcohol",
                                    stage(a),
                                    a.points(),
                                    (a.remaining() + 19) / 20)
                            .withStyle(
                                    a.drunk()
                                            ? ChatFormatting.RED
                                            : a.points() > 3
                                                    ? ChatFormatting.GOLD
                                                    : ChatFormatting.GREEN));
    }

    static void drink(Player p, Wine wine, ItemStack bottle) {
        CompoundTag data = state(p);
        var old = getCompound(data, "sip");
        if (!old.isEmpty()) WineBenefits.end(p, old);
        var a = alcohol(data).drink(wine.recipe());
        save(p, data, a, true);
        var sip = new CompoundTag();
        com.cultivera.cvera.cellar.WineGuide.record(p, bottle);
        String note = WineData.flavor(bottle);
        String wood = WineData.wood(bottle);
        sip.putString("buff", wine.buff());
        sip.putInt("length", wine.duration());
        sip.putString("note", note);
        sip.putBoolean("cold", wood.equals("cold"));
        sip.putBoolean("blend", WineFlavor.blend(note, wood, wine.grade()));
        sip.putString("meals", WineFlavor.pairings(note, wood, wine.grade()));
        sip.putBoolean("paired", wood.equals("cold") || matching(data, sip));
        data.put("sip", sip);
        p.getPersistentData().put(KEY, data);
        WineBenefits.start(p, sip);
        WineBenefits.update(p, sip, a.drunk());
        if (!note.isEmpty()) {
            if (wood.equals("cold")) GuideTriggers.award(p, "brew/cold", "done");
            else if (getBoolean(sip, "paired")) paired(p, sip);
            if (wine.recipe().equals("cvera:wine/dewberry_ale")
                    && switch (note) {
                        case "green_citrus", "green_peach", "orange", "honey_peach" -> true;
                        default -> false;
                    }) GuideTriggers.award(p, "brew/flights", note);
        }
        show(p, a);
    }

    private static void paired(Player player, CompoundTag sip) {
        String note = getString(sip, "note");
        if (note.isEmpty()) return;
        GuideTriggers.award(player, "brew/paired", "done");
        if (getBoolean(sip, "blend")) GuideTriggers.award(player, "brew/cellar_book", note);
    }

    // Finishes of our own items are recorded directly, including calls outside the use event.
    static void finish(ServerPlayer player, ItemStack stack) {
        if (stack.getItem() instanceof Serving) return;
        if (stack.is(Items.MILK_BUCKET)) {
            var data = state(player);
            if (!data.isEmpty()) stop(player, data, alcohol(data).drunk());
        } else if (WineAttrs.food(stack) || stack.is(Items.HONEY_BOTTLE)) {
            meal(player, MachineAutomation.id(stack));
        }
    }

    private static boolean matching(CompoundTag data, CompoundTag sip) {
        String meals = getString(sip, "meals");
        if (meals.isEmpty()) return false;
        int time = getInt(data, "clock");
        for (String name : meals.split(" ")) if (getInt(data, "meal_" + name) > time) return true;
        return false;
    }

    static void meal(Player p, String food) {
        var data = state(p);
        var before = alcohol(data);
        var after = before.juice(food);
        if (!before.equals(after)) {
            save(p, data, after, true);
            if (before.points() >= 4 && after.pace() == 200)
                GuideTriggers.award(p, "brew/clear_head", "done");
            show(p, after);
        }
        String meals = WineFlavor.meal(food);
        if (!meals.isEmpty()) {
            int until = getInt(data, "clock") + 600;
            for (String name : meals.split(" ")) data.putInt("meal_" + name, until);
            data.putInt("lastMeal", until);
            var sip = getCompound(data, "sip");
            if (!sip.isEmpty()
                    && !getBoolean(sip, "paired")
                    && getInt(sip, "age") < getInt(sip, "length")
                    && matching(data, sip)) {
                sip.putBoolean("paired", true);
                WineBenefits.pair(p, sip);
                paired(p, sip);
                WineBenefits.update(p, sip, after.drunk());
                if (p instanceof ServerPlayer sp && sp.connection != null)
                    GameBindings.overlay(
                            p,
                            Component.translatable(
                                    "message.cvera.paired",
                                    Component.translatable(
                                            "cvera.flavor." + getString(sip, "note"))));
            }
        }
        if (!data.isEmpty()) p.getPersistentData().put(KEY, data);
    }

    private static void stop(Player p, CompoundTag data, boolean drunk) {
        var sip = getCompound(data, "sip");
        if (!sip.isEmpty()) WineBenefits.end(p, sip);
        data.remove("sip");
        WineAttrs.update(p, 0, 0, 0, 0, drunk);
        MealPlatform.indicator(p, false, 0, 0, false);
    }

    static void cloned(Player from, Player to, boolean death) {
        com.cultivera.cvera.cellar.WineGuide.copy(from, to);
        if (death) to.getPersistentData().remove(KEY);
        else if (from.getPersistentData().contains(KEY))
            to.getPersistentData().put(KEY, state(from).copy());
    }

    static void clear(ServerPlayer p) {
        var data = state(p);
        if (data.isEmpty()) return;
        stop(p, data, false);
        MealPlatform.indicator(p, true, 0, 0, false);
        p.getPersistentData().remove(KEY);
        HELD.remove(p);
    }

    static void tick(ServerPlayer p) {
        if (!p.isAlive()) {
            clear(p);
            return;
        }
        if (!p.getPersistentData().contains(KEY)) return;
        CompoundTag data = state(p);
        int time = getInt(data, "clock") + 1;
        data.putInt("clock", time);
        var before = alcohol(data);
        var a = before.tick();
        if (before.points() > 0) {
            save(p, data, a, false);
            Item held = p.getMainHandItem().getItem();
            if (!(held instanceof Serving)) held = p.getOffhandItem().getItem();
            boolean selected =
                    HELD.put(p, held) != held && held instanceof Serving s && s.wine() != null;
            if (selected || !before.stage().equals(a.stage())) show(p, a);
            if (a.points() == 0) HELD.remove(p);
        }
        var sip = getCompound(data, "sip");
        if (!sip.isEmpty()) {
            int age = getInt(sip, "age") + 1;
            sip.putInt("age", age);
            // Some notes may outlast the base wine, but milk/clearing early ends the whole dose.
            boolean removed =
                    age + 1 < getInt(sip, "length")
                            && !MealPlatform.active(p, getString(sip, "buff"));
            if (removed || age >= Math.max(getInt(sip, "length"), getInt(sip, "until")))
                stop(p, data, a.drunk());
            else WineBenefits.update(p, sip, a.drunk());
        } else if (a.drunk() || before.drunk()) WineAttrs.update(p, 0, 0, 0, 0, a.drunk());
        if (a.points() == 0 && !data.contains("sip") && time >= getInt(data, "lastMeal"))
            p.getPersistentData().remove(KEY);
    }

    static void mined(Player player) {
        if (player instanceof ServerPlayer p
                && !p.isCreative()
                && p.getPersistentData().contains(KEY))
            WineBenefits.mined(p, getCompound(state(p), "sip"));
    }

    static float damage(LivingEntity target, DamageSource source, float amount) {
        if (amount <= 0) return amount;
        boolean melee =
                source.getDirectEntity() instanceof LivingEntity
                        && source.getEntity() == source.getDirectEntity();
        if (melee
                && target.isOnFire()
                && source.getEntity() instanceof ServerPlayer attacker
                && attacker.getPersistentData().contains(KEY)) {
            if (WineBenefits.flame(attacker, target, getCompound(state(attacker), "sip")))
                amount += 1;
        }
        if (target instanceof ServerPlayer player && player.getPersistentData().contains(KEY))
            amount *= WineBenefits.factor(player, getCompound(state(player), "sip"), source, melee);
        return amount;
    }
}
