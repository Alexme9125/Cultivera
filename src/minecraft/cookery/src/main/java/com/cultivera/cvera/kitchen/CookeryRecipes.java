package com.cultivera.cvera.kitchen;

import static com.cultivera.cvera.kitchen.KitchenRecipes.*;

import com.cultivera.cvera.GameBindings;
import com.cultivera.cvera.catalog.Catalogs;
import com.cultivera.cvera.machine.MachineInput;
import com.cultivera.cvera.machine.MachinePlan;
import com.cultivera.cvera.machine.MachinePreset;
import com.cultivera.cvera.machine.MachineRecipe;
import com.cultivera.cvera.machine.MachineRecipes;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.SoupBaseManager;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModRecipes;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagMod;
import com.github.ysbbbbbb.kaleidoscopecookery.item.quality.QualityEvaluator;
import com.github.ysbbbbbb.kaleidoscopecookery.item.quality.QualityUtils;
import com.github.ysbbbbbb.kaleidoscopecookery.util.ItemUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

/** Optional Cookery code is linked only after the loader and version checks. */
final class CookeryRecipes {
    private CookeryRecipes() {}

    static Map<String, MachineRecipe> create() {
        return Map.of(
                "electric_board",
                new Board(),
                "electric_pot",
                new Stove(true),
                "electric_skillet",
                new Stove(false),
                "food_processor",
                new Preparation(false),
                "porridge_cooker",
                new Preparation(true));
    }

    private static final class Board implements MachineRecipe {
        @Override
        public Map<String, MachinePreset> presets(ServerLevel level) {
            var entries = new TreeMap<String, MachinePreset>();
            var knife = part(Ingredient.of(TagMod.KITCHEN_KNIFE));
            for (var entry : KitchenPlatform.all(level, ModRecipes.CHOPPING_BOARD_RECIPE)) {
                var recipe = entry.recipe();
                if (recipe.getResults().isEmpty() || recipe.getIngredient().getItems().length == 0)
                    continue;
                entries.put(
                        entry.id(),
                        new MachinePreset(
                                List.of(part(recipe.getIngredient())),
                                recipe.getResults().get(0),
                                ItemStack.EMPTY,
                                knife,
                                false));
            }
            return entries;
        }

        @Override
        public boolean accepts(MachineInput in, int slot, String role, ItemStack stack) {
            if (role.equals("tool") && !stack.is(TagMod.KITCHEN_KNIFE)) return false;
            var input = slot == 0 ? stack : in.item(0);
            var knife = slot == 1 ? stack : in.item(1);
            if (!knife.isEmpty() && !knife.is(TagMod.KITCHEN_KNIFE)) return false;
            return KitchenPlatform.all(in.level(), ModRecipes.CHOPPING_BOARD_RECIPE).stream()
                    .anyMatch(
                            e ->
                                    e.selected(in.filter())
                                            && (input.isEmpty()
                                                    || e.recipe().getIngredient().test(input)));
        }

        @Override
        public MachinePlan resolve(MachineInput in) {
            var tool = in.item(1);
            var item = single(in.item(0));
            if (!tool.is(TagMod.KITCHEN_KNIFE) || item.isEmpty()) return null;
            var level = (ServerLevel) in.level();
            for (var entry : KitchenPlatform.all(level, ModRecipes.CHOPPING_BOARD_RECIPE)) {
                var recipe = entry.recipe();
                if (!entry.selected(selection(in)) || !recipe.getIngredient().test(item)) continue;
                int cuts = recipe.getCutCount();
                int step = 1 << Math.min(2, Math.max(0, CookeryPlatform.quick(level, tool)));
                int strokes = 1 + (cuts - 1) / step;
                int ticks = Catalogs.active().machines().get("cvera:electric_board").ticks();
                var plan =
                        MachinePlan.of(
                                        entry.id(),
                                        Math.max(1, Math.multiplyExact(strokes, ticks) / 4),
                                        power(in))
                                .take(0, 1);
                var outputs = recipe.getResults();
                if (outputs.isEmpty() || outputs.size() > 4) return null;
                for (var output : outputs) plan.give("output", output);
                return plan.cut(
                        1,
                        () -> outputs.stream().map(ItemStack::copy).toList(),
                        knife -> {
                            for (int i = 0; i < strokes && !knife.isEmpty(); i++)
                                if (level.getRandom().nextInt(4) == 0)
                                    KitchenPlatform.damage(level, knife);
                            return knife;
                        });
            }
            return null;
        }
    }

    @FunctionalInterface
    private interface Match {
        boolean matches(List<ItemStack> items, Level level);
    }

    private record Dish(
            String id,
            List<Ingredient> parts,
            ItemStack result,
            Ingredient carrier,
            ResourceLocation base,
            int time,
            int stirs,
            boolean flexible,
            boolean syrup,
            Match match) {
        MachinePreset preset() {
            var ingredients =
                    parts.stream().filter(i -> !i.isEmpty()).map(KitchenRecipes::part).toList();
            var serving = carrier.isEmpty() ? ItemStack.EMPTY : part(carrier).example();
            var output = result.copy();
            if (syrup) output.setCount(ingredients.size());
            MachinePreset.Part supply;
            if (base == null) supply = part(Ingredient.of(TagMod.OIL));
            else {
                var soup = SoupBaseManager.getSoupBase(base);
                if (soup == null) return null;
                supply = new MachinePreset.Part(soup.getDisplayStack(), soup::isSoupBase);
            }
            return new MachinePreset(ingredients, output, single(serving), supply, flexible);
        }

        ItemStack assemble(ServerLevel level, List<ItemStack> items) {
            var meal = result.copy();
            if (syrup) meal.setCount((int) items.stream().filter(i -> !i.isEmpty()).count());
            if (flexible) {
                var quality =
                        QualityEvaluator.evaluate(
                                items, parts, GameBindings.parse(id), level.getSeed());
                // 1.7 stores quality on the stack. In 1.8 it changes the number of portions.
                if (Catalogs.modules().versions().get("kaleidoscope_cookery").startsWith("1.7."))
                    QualityUtils.setQuality(meal, quality);
                else {
                    int factor =
                            switch (quality.name()) {
                                case "SUPERB" -> 3;
                                case "EXCELLENT" -> 2;
                                default -> 1;
                            };
                    meal.setCount(
                            Math.min(
                                    base == null ? meal.getMaxStackSize() : 9,
                                    Math.multiplyExact(meal.getCount(), factor)));
                }
            }
            if (base != null && meal.getCount() > 9) meal.setCount(9);
            return meal;
        }
    }

    private static List<Dish> read(Level level, boolean pot) {
        var result = new ArrayList<Dish>();
        if (pot) {
            for (var e : KitchenPlatform.all(level, ModRecipes.STOCKPOT_RECIPE)) {
                var r = e.recipe();
                result.add(
                        new Dish(
                                e.id(),
                                r.ingredients(),
                                r.result(),
                                r.carrier(),
                                r.soupBase(),
                                r.time(),
                                0,
                                false,
                                r.syrup(),
                                (items, w) ->
                                        r.matches(CookeryPlatform.soup(items, r.soupBase()), w)));
            }
            for (var e : KitchenPlatform.all(level, ModRecipes.FLEX_STOCKPOT_RECIPE)) {
                var r = e.recipe();
                result.add(
                        new Dish(
                                e.id(),
                                r.ingredients(),
                                r.result(),
                                r.carrier(),
                                r.soupBase(),
                                r.time(),
                                0,
                                true,
                                false,
                                (items, w) ->
                                        r.matches(CookeryPlatform.soup(items, r.soupBase()), w)));
            }
        } else {
            for (var e : KitchenPlatform.all(level, ModRecipes.POT_RECIPE)) {
                var r = e.recipe();
                result.add(
                        new Dish(
                                e.id(),
                                r.ingredients(),
                                r.result(),
                                r.carrier(),
                                null,
                                r.time(),
                                r.stirFryCount(),
                                false,
                                false,
                                (items, w) -> r.matches(CookeryPlatform.wok(items), w)));
            }
            for (var e : KitchenPlatform.all(level, ModRecipes.FLEX_POT_RECIPE)) {
                var r = e.recipe();
                result.add(
                        new Dish(
                                e.id(),
                                r.ingredients(),
                                r.result(),
                                r.carrier(),
                                null,
                                r.time(),
                                r.stirFryCount(),
                                true,
                                false,
                                (items, w) -> r.matches(CookeryPlatform.wok(items), w)));
            }
        }
        return result;
    }

    private static final class Stove implements MachineRecipe {
        private final boolean pot;
        private final Map<Level, List<Dish>> books = new java.util.WeakHashMap<>();

        Stove(boolean pot) {
            this.pot = pot;
            Catalogs.watch(
                    (side, snapshot) -> {
                        if (side == Catalogs.Side.SERVER) books.clear();
                    });
        }

        private List<Dish> dishes(Level level) {
            return books.computeIfAbsent(level, l -> read(l, pot));
        }

        @Override
        public Map<String, MachinePreset> presets(ServerLevel level) {
            var entries = new TreeMap<String, MachinePreset>();
            for (var dish : dishes(level)) {
                try {
                    var preset = dish.preset();
                    if (preset != null) entries.put(dish.id, preset);
                } catch (RuntimeException | LinkageError e) {
                    MachineRecipes.failed(dish.id, "Cookery preset", e);
                }
            }
            return entries;
        }

        @Override
        public boolean accepts(MachineInput in, int slot, String role, ItemStack stack) {
            if (role.equals("ingredient") && stack.is(TagMod.INGREDIENT_BLOCKLIST)) return false;
            for (var dish : dishes(in.level())) {
                if (!in.filter().isEmpty() && !dish.id.equals(in.filter())) continue;
                if (switch (role) {
                    case "oil" -> !pot && stack.is(TagMod.OIL);
                    case "base_bucket" -> pot && bucket(dish, stack);
                    case "dish" -> !dish.carrier.isEmpty() && dish.carrier.test(stack);
                    case "ingredient" -> dish.parts.stream().anyMatch(i -> i.test(stack));
                    default -> false;
                }) return true;
            }
            return false;
        }

        private static boolean bucket(Dish dish, ItemStack stack) {
            var base = SoupBaseManager.getSoupBase(dish.base);
            return base != null && base.isSoupBase(stack);
        }

        private static String baseFluid(String id) {
            return switch (id) {
                case "forge:milk", "neoforge:milk", "minecraft:milk" -> "minecraft:milk";
                case "minecraft:lava", "minecraft:water" -> id;
                default -> "";
            };
        }

        @Override
        public boolean acceptsFluid(String role, String id) {
            return pot && role.equals("soup") && !baseFluid(id).isEmpty();
        }

        @Override
        public String missing(MachineInput in) {
            if (in.filter().isEmpty()
                    || dishes(in.level()).stream().noneMatch(d -> d.id.equals(in.filter())))
                return "idle";
            if (!in.item(accessory(in)).isEmpty()) return "idle";
            if (!pot) return "need_oil";
            return in.amount(0) < 1000 ? "need_base" : "idle";
        }

        private int accessory(MachineInput in) {
            return in.layout().group(pot ? "base_bucket" : "oil").get(0);
        }

        @Override
        public MachinePlan resolve(MachineInput in) {
            var level = (ServerLevel) in.level();
            int extra = accessory(in);
            var supply = in.item(extra);
            boolean fromTank = pot && supply.isEmpty();
            if ((!pot && !supply.is(TagMod.OIL)) || fromTank && in.amount(0) < 1000) return null;
            var slots = in.layout().group("ingredient");
            var items = slots.stream().map(i -> single(in.item(i))).toList();
            if (items.stream().allMatch(ItemStack::isEmpty)
                    || items.stream().anyMatch(i -> i.is(TagMod.INGREDIENT_BLOCKLIST))) return null;
            var serving = in.item(in.layout().group("dish").get(0));
            var selected = selection(in);
            for (var dish : dishes(level)) {
                if (!selected.isEmpty() && !dish.id.equals(selected)) continue;
                if (pot
                        && !(fromTank
                                ? dish.base.toString().equals(baseFluid(in.fluid(0)))
                                : bucket(dish, supply))) continue;
                if (dish.syrup && selected.isEmpty() && !dish.carrier.test(serving)) continue;
                if (!dish.match.matches(items, level)) continue;
                var meal = dish.assemble(level, items);
                if (meal.isEmpty()) return null;
                var vessel =
                        dish.carrier.isEmpty()
                                ? ItemStack.EMPTY
                                : single(
                                        dish.carrier.test(serving)
                                                ? serving
                                                : part(dish.carrier).example());
                // One mechanical stir per available tick at most; maintain the recipe's cook time.
                var plan =
                        MachinePlan.of(dish.id, Math.max(dish.time, dish.stirs), power(in))
                                .give("holding", meal)
                                .serve(vessel);
                if (fromTank) plan.drain(0, 1000);
                else {
                    plan.take(extra, 1);
                    if (pot) plan.give("remainder", new ItemStack(Items.BUCKET));
                }
                for (int i = 0; i < slots.size(); i++) {
                    var stack = items.get(i);
                    if (stack.isEmpty()) continue;
                    plan.take(slots.get(i), 1);
                    var returned = ItemUtils.getContainerItem(stack);
                    if (returned != Items.AIR)
                        plan.give("remainder", returned.getDefaultInstance());
                }
                return plan;
            }
            return null;
        }
    }

    private record Preparation(boolean steam) implements MachineRecipe {
        private static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> FOOD =
                ItemTags.create(GameBindings.parse("cvera:milling/cookery_outputs"));

        @Override
        public boolean accepts(MachineInput in, int slot, String role, ItemStack stack) {
            if (in.level() == null || slot != 0) return false;
            if (steam)
                return KitchenPlatform.all(in.level(), ModRecipes.STEAMER_RECIPE).stream()
                        .anyMatch(
                                e ->
                                        e.selected(in.filter())
                                                && e.recipe().getIngredient().test(stack));
            return KitchenPlatform.all(in.level(), ModRecipes.MILLSTONE_RECIPE).stream()
                    .anyMatch(
                            e ->
                                    e.selected(in.filter())
                                            && e.recipe().ingredient().test(stack)
                                            && e.recipe().results().size() == 1
                                            && e.recipe().results().get(0).stack().is(FOOD));
        }

        @Override
        public MachinePlan resolve(MachineInput in) {
            var source = single(in.item(0));
            if (source.isEmpty()) return null;
            if (steam) {
                if (in.amount(0) < 250 || !in.fluid(0).equals("minecraft:water")) return null;
                for (var e : KitchenPlatform.all(in.level(), ModRecipes.STEAMER_RECIPE)) {
                    var r = e.recipe();
                    if (e.selected(selection(in)) && r.getIngredient().test(source))
                        return MachinePlan.of(e.id(), r.getCookTick(), power(in))
                                .take(0, 1)
                                .drain(0, 250)
                                .give("output", r.getResult());
                }
            } else {
                var spec = Catalogs.active().machines().get("cvera:food_processor");
                for (var e : KitchenPlatform.all(in.level(), ModRecipes.MILLSTONE_RECIPE)) {
                    var r = e.recipe();
                    if (!e.selected(selection(in))
                            || !r.ingredient().test(source)
                            || r.results().size() != 1) continue;
                    var output = r.results().get(0);
                    if (output.stack().is(FOOD))
                        return MachinePlan.of(e.id(), spec.ticks(), spec.fePerTick())
                                .take(0, 1)
                                .give("powder", output.stack());
                }
            }
            return null;
        }
    }
}
