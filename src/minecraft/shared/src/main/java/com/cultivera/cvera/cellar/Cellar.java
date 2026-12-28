package com.cultivera.cvera.cellar;

import static com.cultivera.cvera.cellar.IndustrialBrewing.*;

import com.cultivera.cvera.catalog.Catalogs;
import com.cultivera.cvera.catalog.Profiles;
import com.cultivera.cvera.machine.MachineInput;
import com.cultivera.cvera.machine.MachinePlan;
import com.cultivera.cvera.machine.MachineRecipe;
import com.cultivera.cvera.machine.MachineRecipes;
import com.machinera.mhera.industrial.WorkshopPlatform;
import com.machinera.mhera.world.MachineAutomation;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Bottled food recipes and separate, ungraded industrial fluid processing. */
public final class Cellar implements MachineRecipe {
    private final String path;

    private Cellar(String path) {
        this.path = path;
    }

    /** Bind after the startup item and fluid plans have been built. */
    public static void register() {
        for (String path :
                List.of("barrel", "iron_barrel", "distiller", "rectifier", "industrial_brewer"))
            MachineRecipes.bind(path, new Cellar(path));
    }

    private static String treatment(String id) {
        if (id.equals("minecraft:ice")) return "cold";
        for (var wood : WOOD) if (id.equals("cvera:toasted_" + wood + "_chips")) return wood;
        return "";
    }

    private static boolean selected(MachineInput in, String id) {
        return in.filter().isEmpty() || in.filter().equals(id);
    }

    @Override
    public boolean accepts(MachineInput in, int slot, String role, ItemStack stack) {
        return inputLimit(in, slot, role, stack) > 0;
    }

    @Override
    public int inputLimit(MachineInput in, int slot, String role, ItemStack stack) {
        if (stack.isEmpty()) return 0;
        String id = MachineAutomation.id(stack);
        if (role.equals("bottle"))
            return stack.is(Items.GLASS_BOTTLE) && MachineInput.standard(stack) ? 64 : 0;
        if (role.equals("chip"))
            return MachineInput.standard(stack) && !treatment(id).isEmpty() ? 64 : 0;
        if (!role.equals("ingredient")) return 0;
        if (path.equals("distiller")) return WineData.clean(stack) && still(id) != null ? 16 : 0;
        if (!MachineInput.crop(stack)) return 0;
        if (path.equals("industrial_brewer"))
            return BATCHES.stream().anyMatch(b -> b.input().equals(id) && selected(in, b.id()))
                    ? 64
                    : 0;
        int max = 0;
        for (var brew : Catalogs.active().brews().values()) {
            if (!selected(in, brew.id())) continue;
            var candidates = brew.ingredients();
            for (int n = 0; n < candidates.size(); n++) {
                var part = candidates.get(n);
                if (!Catalogs.active().accepts(brew.id(), part, id)) continue;
                if (match(in, brew, 0, slot, 1 << n, false))
                    max = Math.max(max, part.count() * in.batches());
            }
        }
        return max;
    }

    // At most three slots. Each physical stack supplies one whole part, even for overlapping tags.
    private static boolean match(
            MachineInput in, Profiles.Brew brew, int slot, int skip, int used, boolean full) {
        if (slot == 3) return !full || Integer.bitCount(used) == brew.ingredients().size();
        if (slot == skip || in.item(slot).isEmpty())
            return match(in, brew, slot + 1, skip, used, full);
        if (!MachineInput.crop(in.item(slot))) return false;
        for (int n = 0; n < brew.ingredients().size(); n++) {
            if ((used & (1 << n)) != 0) continue;
            var part = brew.ingredients().get(n);
            int wanted = part.count() * in.batches(), present = in.item(slot).getCount();
            if (present > wanted || full && present != wanted) continue;
            if (Catalogs.active().accepts(brew.id(), part, in.id(slot))
                    && match(in, brew, slot + 1, skip, used | (1 << n), full)) return true;
        }
        return false;
    }

    private static Profiles.Still still(String bottle) {
        var catalog = Catalogs.active();
        for (var s : catalog.stills().values())
            if (catalog.vintageItem(s.input()).equals(bottle)) return s;
        return null;
    }

    @Override
    public boolean acceptsFluid(String role, String id) {
        return switch (role) {
            case "finished_wine" -> FLUIDS.contains(id);
            case "booster" -> MEDIUM.equals(id) && Catalogs.active().boosterMb(BREWER, id) > 0;
            case "water" -> WATER.equals(id);
            default -> false;
        };
    }

    @Override
    public String missing(MachineInput in) {
        if (in.layout().passive() && !in.item(5).isEmpty()) return "ready";
        if (in.item(0).isEmpty() && !in.layout().passive()) return "idle";
        if (in.layout().passive()
                && in.item(0).isEmpty()
                && in.item(1).isEmpty()
                && in.item(2).isEmpty()) return "idle";
        if (in.layout().passive() || path.equals("industrial_brewer")) {
            if (in.amount(0) < 1000 * in.batches()) return "need_water";
            if (in.layout().passive() && in.item(3).getCount() < 4 * in.batches())
                return "need_dish";
        }
        return "idle";
    }

    @Override
    public MachinePlan resolve(MachineInput in) {
        var catalog = Catalogs.active();
        var spec = catalog.machines().get("cvera:" + path);
        if (path.equals("rectifier")) {
            for (var pass : PASSES)
                if (pass.input().equals(in.fluid(0)) && pass.mode() == in.mode())
                    return MachinePlan.of(pass.id(), spec.ticks() * pass.cycles(), spec.fePerTick())
                            .drain(0, pass.dose())
                            .fill(1, pass.output(), pass.volume());
            return null;
        }
        if (path.equals("industrial_brewer")) {
            if (!WATER.equals(in.fluid(0)) || !MachineInput.crop(in.item(0))) return null;
            for (var b : BATCHES) {
                if (!b.input().equals(in.id(0))) continue;
                int dose = catalog.boosterMb(BREWER, MEDIUM);
                boolean boost =
                        in.locked().isEmpty()
                                ? dose > 0 && MEDIUM.equals(in.fluid(1)) && in.amount(1) >= dose
                                : in.reservedTank(1);
                var plan =
                        MachinePlan.of(b.id(), spec.ticks(), spec.fePerTick())
                                .take(0, b.count())
                                .drain(0, 1000);
                if (boost) {
                    if (dose <= 0 || !MEDIUM.equals(in.fluid(1))) return null;
                    plan.drain(1, dose);
                }
                return plan.fill(2, b.output(), b.amount(boost));
            }
            return null;
        }
        if (path.equals("distiller")) {
            var input = in.item(0);
            if (!WineData.clean(input)) return null;
            var s = still(in.id(0));
            if (s == null) return null;
            var output = WorkshopPlatform.itemStack(catalog.vintageItem(s.output()), 2);
            if (output.isEmpty()) return null;
            WineData.apply(output, WineData.flavor(input), WineData.wood(input));
            return MachinePlan.of(s.output(), s.ticks(), s.fePerTick())
                    .take(0, 4)
                    .give("output", output)
                    .give("remainder", "minecraft:glass_bottle", 2);
        }
        int n = in.batches();
        if (!WATER.equals(in.fluid(0))
                || !in.item(5).isEmpty()
                || !in.item(3).is(Items.GLASS_BOTTLE)
                || !in.standard(3)
                || in.item(3).getCount() < 4 * n) return null;
        String wood = treatment(in.id(4));
        if (!in.item(4).isEmpty()
                && (wood.isEmpty() || !in.standard(4) || in.item(4).getCount() < n)) return null;
        for (var brew : catalog.brews().values()) {
            if (!selected(in, brew.id()) || !match(in, brew, 0, -1, 0, true)) continue;
            var plan =
                    MachinePlan.of(brew.id(), spec.ticks(), 0)
                            .drain(0, brew.waterMb() * n)
                            .take(3, 4 * n);
            if (!wood.isEmpty()) plan.take(4, n);
            String flavor = "", fruit = "", hop = "";
            for (int i = 0; i < 3; i++) {
                var raw = in.item(i);
                if (raw.isEmpty()) continue;
                plan.take(i, raw.getCount());
                String f = WineData.flavor(raw);
                if (!f.isEmpty()) flavor = f;
                if (in.id(i).equals("cvera:dewberry")) fruit = f;
                if (in.id(i).equals("cvera:golden_hops")) hop = f;
            }
            if (!fruit.isEmpty() && !hop.isEmpty()) {
                flavor =
                        fruit.equals("tart")
                                ? (hop.equals("citrus") ? "green_citrus" : "green_peach")
                                : (hop.equals("citrus") ? "orange" : "honey_peach");
            }
            var grades = brew.grades();
            return plan.age(grades.get(0), grades.get(1), grades.get(2)).season(flavor, wood);
        }
        return null;
    }
}
