package com.cultivera.cvera.food;

import com.cultivera.cvera.Content;
import com.cultivera.cvera.GameBindings;
import com.cultivera.cvera.catalog.CatalogSnapshot;
import com.cultivera.cvera.catalog.Catalogs;
import com.cultivera.cvera.catalog.Profiles;
import com.cultivera.cvera.cellar.WineData;
import com.cultivera.cvera.cellar.WineFlavor;
import com.machinera.mhera.industrial.WorkshopPlatform;
import java.util.List;
import java.util.Objects;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

/**
 * Fixed portions expose native nutrition and containers. The catalog owns effects and availability.
 */
public final class Serving extends ServingUse {
    /** Packaging determines hunger gating, animation and the exact returned container. */
    public enum Kind {
        CAN,
        BOTTLE,
        BOWL,
        NOODLES,
        WINE;

        Item shell() {
            return switch (this) {
                case CAN -> Content.item("empty_can");
                case BOWL, NOODLES -> Items.BOWL;
                case BOTTLE, WINE -> Items.GLASS_BOTTLE;
            };
        }
    }

    private final String key;
    private final Kind kind;
    private final Portion initial;

    /** The launch plan supplies immutable item defaults before the server catalog is bound. */
    public Serving(String key, Kind kind) {
        this(key, kind, Objects.requireNonNull(lookup(Catalogs.plan(), key, kind), key));
    }

    private Serving(String key, Kind kind, Portion initial) {
        super(properties(key, kind, initial));
        this.key = key;
        this.kind = kind;
        this.initial = initial;
    }

    private static Properties properties(String key, Kind kind, Portion initial) {
        var props = GameBindings.item(key.substring(6)).stacksTo(kind == Kind.NOODLES ? 1 : 16);
        if (kind == Kind.WINE) return props;
        return packaged(props, food(initial, kind), kind);
    }

    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 32;
    }

    record Portion(int hunger, int tenths, String effect, String extra, Profiles.Wine wine) {
        float saturation() {
            return tenths / 10f;
        }
    }

    private Portion lookup() {
        return lookup(Catalogs.active(), key, kind);
    }

    private static Portion lookup(CatalogSnapshot data, String key, Kind kind) {
        if (kind == Kind.NOODLES) return new Portion(8, 60, "cvera:none", "", null);
        if (kind == Kind.CAN) {
            var p = data.cans().get(key);
            return p == null
                    ? null
                    : new Portion(
                            p.hunger(), p.saturationTenths(), p.effect(), p.remainder(), null);
        }
        if (kind == Kind.WINE) {
            var wine =
                    data.wines().values().stream()
                            .filter(w -> w.bottle().equals(key))
                            .findFirst()
                            .orElse(null);
            return wine == null ? null : new Portion(0, 0, wine.buff(), "", wine);
        }
        var liquid = data.serving(key);
        if (liquid == null || (kind == Kind.BOWL) != liquid.type().equals("porridge")) return null;
        return new Portion(liquid.hunger(), liquid.saturationTenths(), liquid.effect(), "", null);
    }

    // Preserve native stack overrides unless a pack has changed this serving's nutrition.
    FoodProperties activeFood(FoodProperties defaults) {
        var current = lookup();
        if (current == null || current.wine != null) return null;
        if (current.hunger == initial.hunger && current.tenths == initial.tenths) return defaults;
        return food(current, kind);
    }

    Profiles.Wine wine() {
        if (kind != Kind.WINE) return null;
        var portion = lookup();
        return portion == null ? null : portion.wine();
    }

    void describe(ItemStack stack, List<Component> lines) {
        var p = lookup();
        if (p == null) {
            lines.add(Component.translatable("tooltip.cvera.unavailable", key));
            return;
        }
        if (p.wine != null) {
            String buff = p.wine.buff();
            var effect =
                    Component.translatable(
                            WineModifiers.forBuff(buff) == null
                                    ? "effect." + buff.replace(':', '.').replace('/', '.')
                                    : "cvera.wine_base."
                                            + buff.substring(buff.lastIndexOf('/') + 1));
            lines.add(Component.translatable("tooltip.cvera.wine", effect, p.wine.duration() / 20));
            WineData.describe(lines, WineData.flavor(stack), WineData.wood(stack), p.wine.grade());
            lines.add(
                    Component.translatable(
                            "tooltip.cvera.alcohol", WineFlavor.alcohol(p.wine.recipe())));
        } else {
            int pace = WineSession.juiceSeconds(key);
            if (pace > 0) lines.add(Component.translatable("tooltip.cvera.sober_juice", pace));
            lines.add(Component.translatable("tooltip.cvera.recovery", p.hunger, p.saturation()));
            Meals.describe(p.effect, lines);
        }
        if (kind == Kind.WINE)
            lines.add(
                    Component.translatable("cvera.guide.entry")
                            .withStyle(net.minecraft.ChatFormatting.GRAY));
        if (kind == Kind.WINE || kind == Kind.BOTTLE)
            lines.add(Component.translatable("tooltip.cvera.drink"));
    }

    boolean drinkAnimation() {
        return kind == Kind.BOTTLE || kind == Kind.WINE;
    }

    boolean eligible(Player player) {
        return eligible(player, lookup());
    }

    private boolean eligible(Player player, Portion p) {
        return p != null
                && player.isAlive()
                && !player.isSpectator()
                && (kind != Kind.WINE || WineSession.canDrink(player))
                && player.canEat(
                        kind == Kind.CAN
                                || kind == Kind.WINE
                                || WineSession.juiceSeconds(key) > 0
                                        && WineSession.points(player) > 0)
                && !GameBindings.cooling(player, getDefaultInstance())
                && Meals.canApply(player, p.effect);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity eater) {
        if (!(level instanceof ServerLevel world)
                || !(eater instanceof Player player)
                || !stack.is(this)) return stack;
        var p = lookup();
        if (!eligible(player, p)) return stack;
        if (p.wine == null) {
            var result = consumeMeal(stack, world, player);
            Meals.apply(world, player, p.effect, 1);
            var can = Catalogs.active().cans().get(key);
            Meals.finished(player, can == null ? key : can.input());
            Meals.sync(player);
            if (!player.getAbilities().instabuild && !p.extra.isEmpty())
                give(player, WorkshopPlatform.itemStack(p.extra, 1));
            return result;
        }
        if (!MealPlatform.drink(player, p.wine)) return stack;
        WineSession.drink(player, p.wine, stack);
        for (var wine : Catalogs.active().wines().values()) {
            var bottle = WorkshopPlatform.itemStack(wine.bottle(), 1);
            if (!bottle.isEmpty()) GameBindings.cooldown(player, bottle, 100);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        if (player.getAbilities().instabuild) return stack;
        stack.shrink(1);
        return returnShell(stack, player);
    }

    ItemStack returnShell(ItemStack stack, Player player) {
        var shell = new ItemStack(kind.shell());
        if (stack.isEmpty()) return shell;
        give(player, shell);
        return stack;
    }

    private static void give(Player player, ItemStack item) {
        if (!player.getInventory().add(item) && !item.isEmpty()) player.drop(item, false);
    }
}
