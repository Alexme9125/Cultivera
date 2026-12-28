package com.cultivera.cvera.machine;

import static com.cultivera.cvera.machine.FarmChecks.*;

import com.cultivera.cvera.catalog.Catalogs;
import com.machinera.mhera.access.MachineAccess;
import com.machinera.mhera.industrial.WorkshopPlatform;
import com.mojang.logging.LogUtils;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Runs on disposable servers, including the configuration with only Cookery installed. */
final class KitchenMatrix {
    private static final String KC = "kaleidoscope_cookery:";
    private static final String FD = "farmersdelight:";
    private final ServerLevel level;
    private final BlockPos pos;
    private MachineNode base, top;
    private long now = 1;

    private KitchenMatrix(ServerLevel level, BlockPos pos) {
        this.level = level;
        this.pos = pos;
    }

    static void check(ServerLevel world, BlockPos origin) {
        if (!Catalogs.modules().kitchen()) return;
        var matrix = new KitchenMatrix(world, origin);
        try {
            matrix.runChecks();
        } catch (Throwable failure) {
            LogUtils.getLogger().error("Kitchen matrix failed", failure);
            throw failure;
        }
    }

    private void clear() {
        for (var at : java.util.List.of(pos.above(), pos)) {
            if (level.getBlockEntity(at) instanceof MachineNode old) old.inventory.clearContent();
            level.removeBlock(at, false);
        }
    }

    private void place(String path) {
        clear();
        base = machine(level, pos, "kitchen_base");
        top = machine(level, pos.above(), "electric_" + path);
        charge(base, 30000);
    }

    private void select(String id) {
        test(top.selectPreset(id), "missing " + id);
    }

    private void feed(int slot, String id, int count) {
        var role = top.layout.slots().get(slot).role();
        int side =
                switch (role) {
                    case "tool", "dish" -> 2;
                    case "oil", "base_bucket" -> 4;
                    default -> 0;
                };
        var port = new NativeItems(top, MachineAccess.worldSide(MachineAccess.front(top), side));
        var stack = WorkshopPlatform.itemStack(id, count);
        test(
                !stack.isEmpty() && port.insertItem(slot, stack, true).isEmpty(),
                "simulation " + slot + " " + id);
        test(port.insertItem(slot, stack, false).isEmpty(), "pipe insert " + slot + " " + id);
    }

    private void take(int slot, String id, int count) {
        var drain = new NativeItems(base, Direction.DOWN);
        var product = drain.extractItem(slot, 64, false);
        test(
                product.is(WorkshopPlatform.itemStack(id, 1).getItem())
                        && product.getCount() == count,
                "expected "
                        + count
                        + " "
                        + id
                        + " got "
                        + product
                        + " / "
                        + top.status
                        + " / "
                        + top.presetId());
    }

    private void tick(int ticks) {
        for (int i = 0; i < ticks; i++) base.advance(level, now++);
    }

    private void reload() {
        var saved = top.saveMachine(top::encode);
        top.loadMachine(saved, top::decode);
        test(!top.isolated(), "unexpected storage quarantine");
    }

    private int audit(String machine, String prefix) {
        place(machine);
        int checked = 0;
        var recipes = top.presets();
        for (var e : recipes.entrySet()) {
            if (!e.getKey().startsWith(KC + prefix)) continue;
            top.inventory.clearContent();
            select(e.getKey());
            var recipe = e.getValue();
            for (int i = 0; i < recipe.parts().size(); i++) {
                var stack = recipe.parts().get(i).example();
                int slot = top.ingredients.get(i);
                test(top.put(slot, stack).isEmpty(), "ingredient " + e.getKey() + " " + stack);
            }
            var role =
                    machine.equals("board")
                            ? "tool"
                            : machine.equals("pot") ? "base_bucket" : "oil";
            test(
                    top.put(top.layout.group(role).get(0), recipe.accessory().example()).isEmpty(),
                    "accessory " + e.getKey());
            var plan = recipe.resolve(top, MachineRecipes.forLayout(top.layout));
            test(
                    plan != null
                            && plan.id.equals(e.getKey())
                            && plan.outputs.stream()
                                    .anyMatch(o -> o.stack().is(recipe.result().getItem())),
                    "cannot resolve " + e.getKey());
            var expected =
                    plan.outputs.stream()
                            .filter(o -> !o.role().equals("remainder"))
                            .findFirst()
                            .orElseThrow()
                            .stack();
            if (!recipe.vessel().isEmpty()) {
                var required = recipe.vessel();
                required.setCount(expected.getCount());
                test(top.put(top.vesselSlot, required).isEmpty(), "vessel " + e.getKey());
            }
            base.energy.restore(30000);
            tick(plan.ticks);
            var actual = top.item(top.layout.group("output").get(0));
            test(
                    MachineHost.same(expected, actual)
                            && expected.getCount() == actual.getCount()
                            && base.feStored() == 30000L - (long) plan.ticks * plan.power
                            && top.ingredients.stream().allMatch(slot -> top.item(slot).isEmpty())
                            && (top.vesselSlot < 0 || top.item(top.vesselSlot).isEmpty()),
                    "failed to settle "
                            + e.getKey()
                            + " expected "
                            + expected
                            + " actual "
                            + actual
                            + " status "
                            + top.status);
            if (!machine.equals("board"))
                test(
                        top.item(top.layout.group(role).get(0)).isEmpty(),
                        "unspent supply " + e.getKey());
            if (machine.equals("pot"))
                test(top.item(9).is(Items.BUCKET), "missing bucket " + e.getKey());
            checked++;
        }
        LogUtils.getLogger().info("CVERA SETTLED {} {} {}", machine, prefix, checked);
        return checked;
    }

    private static void overlappingIngredients() {
        var carrot = new ItemStack(Items.CARROT);
        var potato = new ItemStack(Items.POTATO);
        var vegetable =
                new MachinePreset.Part(carrot, s -> s.is(Items.CARROT) || s.is(Items.POTATO));
        var specific = new MachinePreset.Part(potato, s -> s.is(Items.POTATO));
        var preset = new MachinePreset(List.of(vegetable, specific), carrot, ItemStack.EMPTY);
        test(
                Arrays.equals(preset.matchParts(List.of(potato, carrot), 1), new int[] {1, 0}),
                "move the carrot and reserve the buffered potato");
        test(
                Arrays.equals(
                        preset.matchParts(List.of(potato, carrot, potato), 2), new int[] {1, 0}),
                "use the buffer before taking another potato");
        test(
                Arrays.equals(
                        preset.matchParts(List.of(ItemStack.EMPTY, potato, carrot), 1),
                        new int[] {2, 1}),
                "reassign overlapping player stacks");
        test(
                Arrays.equals(preset.matchParts(List.of(potato), 1), new int[] {0, -1}),
                "one unit cannot fill two parts");
        var pair = new ItemStack(Items.POTATO, 2);
        test(
                Arrays.equals(preset.matchParts(List.of(pair), 0), new int[] {0, 0})
                        && pair.getCount() == 2,
                "plan repeated units without consuming the stack");
    }

    private void runChecks() {
        overlappingIngredients();
        var mods = Catalogs.modules();
        if (mods.enabled("farmersdelight")) {
            place("board");
            select(FD + "cutting/beef");
            feed(0, "minecraft:beef", 2);
            feed(1, FD + "iron_knife", 1);
            tick(15);
            reload();
            tick(65);
            take(2, FD + "minced_beef", 4);
            test(top.item(1).getDamageValue() == 2, "knife work");
            place("skillet");
            select(
                    top.presets().entrySet().stream()
                            .filter(
                                    e ->
                                            e.getKey().startsWith("minecraft:")
                                                    && e.getValue().result().is(Items.COOKED_BEEF))
                            .findFirst()
                            .orElseThrow()
                            .getKey());
            feed(0, "minecraft:beef", 2);
            tick(20);
            reload();
            tick(220);
            take(1, "minecraft:cooked_beef", 2);
            place("pot");
            select(FD + "cooking/tomato_sauce");
            feed(4, FD + "tomato", 4);
            feed(7, "minecraft:bowl", 2);
            tick(50);
            reload();
            tick(150);
            take(8, FD + "tomato_sauce", 2);
            LogUtils.getLogger().info("CVERA FARMER PRESETS OK three sided lines and reload");
        }
        if (mods.enabled("kaleidoscope_cookery")) {
            boolean newer = mods.versions().get("kaleidoscope_cookery").startsWith("1.8.");
            int count =
                    audit("board", "chopping_board/")
                            + audit("pot", "stockpot/")
                            + audit("pot", "flex_stockpot/")
                            + audit("skillet", "pot/")
                            + audit("skillet", "flex_pot/");
            test(count == (newer ? 393 : 391), "Cookery recipe count " + count);
            place("board");
            select(KC + "chopping_board/raw_cow_offal");
            feed(1, KC + "iron_kitchen_knife", 1);
            feed(0, "minecraft:beef", 2);
            tick(25);
            reload();
            tick(55);
            take(2, KC + "raw_cow_offal", 6);
            place("skillet");
            select(KC + "pot/egg_to_fried_egg_9");
            feed(4, "minecraft:egg", 9);
            tick(1);
            test(base.feStored() == 30000, "ran without oil");
            feed(11, KC + "oil", 1);
            tick(100);
            reload();
            tick(100);
            take(1, KC + "fried_egg", 9);
            test(top.item(11).isEmpty() && top.item(4).isEmpty(), "oil or egg settlement");
            place("pot");
            select(KC + "stockpot/beef_noodle");
            feed(0, "minecraft:beef", 8);
            feed(1, KC + "raw_noodles", 6);
            test(
                    top.fill(0, "minecraft:lava", 1000, false) == 0
                            && top.fill(0, "minecraft:water", 2000, false) == 2000,
                    "soup admission");
            tick(5);
            test(base.feStored() == 30000, "charged without dish");
            feed(7, "minecraft:bowl", 2);
            top.inventory.setItem(8, new ItemStack(Items.STICK, 64));
            tick(10);
            test(
                    base.feStored() == 30000 && top.amount(0) == 2000,
                    "blocked output lost ingredients");
            take(8, "minecraft:stick", 64);
            tick(40);
            reload();
            tick(560);
            take(8, KC + "beef_noodle", 2);
            test(
                    top.amount(0) == 0
                            && top.item(7).isEmpty()
                            && top.item(0).isEmpty()
                            && top.item(1).isEmpty(),
                    "soup ledger");
            test(top.fill(0, "minecraft:water", 1500, false) == 1500, "carry fill");
            var carry = new ItemStack(Machines.block("electric_pot"));
            top.writeCarry(carry);
            place("pot");
            top.restoreCarry(carry);
            test(
                    !top.isolated()
                            && top.amount(0) == 1500
                            && top.fluid(0).equals("minecraft:water"),
                    "pot lost soup on pickup");
            place("pot");
            select(KC + "stockpot/sugar_syrup_apple_3");
            feed(2, "minecraft:sugar", 3);
            feed(7, KC + "apple_skewer", 3);
            feed(18, "minecraft:water_bucket", 1);
            tick(300);
            take(8, KC + "candied_apple_skewer", 3);
            test(top.item(9).is(Items.BUCKET) && top.item(7).isEmpty(), "bucket or syrup");
            place("skillet");
            select(KC + "flex_pot/scramble_egg_with_tomatoes");
            test(top.adjustIngredient(0, 1) && !top.adjustIngredient(1, -1), "ratio bounds");
            feed(0, "minecraft:egg", 2);
            feed(3, KC + "tomato", 1);
            feed(11, KC + "oil", 1);
            feed(13, "minecraft:bowl", 3);
            tick(20);
            test(!top.adjustIngredient(0, 1), "adjusted in-flight recipe");
            reload();
            tick(180);
            int portions = top.item(1).getCount();
            test(
                    top.item(1)
                                    .is(
                                            WorkshopPlatform.itemStack(
                                                            KC + "scramble_egg_with_tomatoes", 1)
                                                    .getItem())
                            && top.ratios[0] == 2
                            && portions >= 1
                            && portions <= 3
                            && top.item(13).getCount() == 3 - portions
                            && (newer || !MachineInput.standard(top.item(1))),
                    "quality, ratio or bowl count " + top.status);
            place("pot");
            select(KC + "stockpot/pufferfish_soup_entity");
            feed(1, KC + "lettuce", 3);
            feed(7, "minecraft:bowl", 1);
            feed(18, "minecraft:pufferfish_bucket", 1);
            tick(300);
            take(8, KC + "pufferfish_soup", 1);
            test(top.item(9).is(Items.BUCKET), "fish bucket");
            clear();
            var mill = machine(level, pos, "food_processor");
            mill.mode = 2;
            test(
                    !mill.put(0, new ItemStack(Items.DIAMOND_ORE)).isEmpty(),
                    "stone mill accepted ore");
            test(mill.put(0, new ItemStack(Items.WHEAT)).isEmpty(), "wheat input");
            charge(mill, 2400);
            run(level, mill, 1, 100);
            test(
                    mill.item(1).is(WorkshopPlatform.itemStack(KC + "flour", 1).getItem()),
                    "stone mill flour");
            clear();
            var steam = machine(level, pos, "porridge_cooker");
            steam.mode = 1;
            test(
                    steam.put(0, new ItemStack(Items.SLIME_BALL)).isEmpty()
                            && steam.fill(0, "minecraft:water", 250, false) == 250,
                    "steamer input");
            charge(steam, 19200);
            run(level, steam, 1, 600);
            charge(steam, 19200);
            run(level, steam, 601, 600);
            test(
                    steam.item(1).is(WorkshopPlatform.itemStack(KC + "qingtuan", 1).getItem()),
                    "steamer failed " + steam.status);
            LogUtils.getLogger()
                    .info(
                            "CVERA COOKERY OK {} recipes, bowls, oil, syrup, soup, tool, flex {}, milling, steaming",
                            count,
                            portions);
        }
        clear();
    }
}
