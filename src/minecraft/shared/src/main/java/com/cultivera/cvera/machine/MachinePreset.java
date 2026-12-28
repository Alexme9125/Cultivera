package com.cultivera.cvera.machine;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;

/**
 * An ordered ingredient list for a recipe with an unordered input buffer. Declare one part per
 * unit, including repeated ingredients. The normal resolver receives one matching stack per part in
 * layout order. All output, remainders, costs and component checks still come from its plan.
 */
public record MachinePreset(
        List<Part> parts, ItemStack result, ItemStack vessel, Part accessory, boolean flexible) {
    /** Original three-argument constructor retained for existing providers. */
    public MachinePreset(List<Part> parts, ItemStack result, ItemStack vessel) {
        this(parts, result, vessel, null, false);
    }

    MachinePreset portioned(int[] ratios) {
        if (!flexible || ratios.length != parts.size()) return this;
        var expanded = new java.util.ArrayList<Part>();
        for (int i = 0; i < parts.size(); i++) {
            if (ratios[i] < 1 || ratios[i] > 9 || expanded.size() + ratios[i] > 9) return this;
            for (int count = 0; count < ratios[i]; count++) expanded.add(parts.get(i));
        }
        return new MachinePreset(expanded, result, vessel, accessory, true);
    }

    /** A representative icon and the authoritative matcher, which may accept tags or components. */
    public record Part(ItemStack example, Predicate<ItemStack> accepts) {
        /** Takes a snapshot of the icon. The predicate must be pure. */
        public Part {
            if (example.isEmpty()) throw new IllegalArgumentException("Empty ingredient");
            example = example.copy();
            Objects.requireNonNull(accepts);
        }

        @Override
        public ItemStack example() {
            return example.copy();
        }
    }

    /** The result includes its serving count. An empty vessel means direct output. */
    public MachinePreset {
        parts = List.copyOf(parts);
        if (parts.isEmpty() || result.isEmpty()) throw new IllegalArgumentException("Empty preset");
        result = result.copy();
        vessel = vessel.copy();
    }

    @Override
    public ItemStack result() {
        return result.copy();
    }

    @Override
    public ItemStack vessel() {
        return vessel.copy();
    }

    boolean accepts(MachineNode node, int slot, ItemStack stack) {
        String role = node.layout.slots().get(slot).role();
        if (role.equals("dish")) return !vessel.isEmpty() && MachineHost.same(vessel, stack);
        if (role.equals("tool") && accessory == null)
            return MachineRecipes.forLayout(node.layout).accepts(node.input, slot, role, stack);
        if (role.equals("tool") || role.equals("oil") || role.equals("base_bucket"))
            return accessory != null && accessory.accepts.test(stack.copy());
        if (!role.equals("ingredient")) return false;
        // Avoid filling every empty input with the first ingredient arriving from a pipe.
        var unit = stack.copy();
        unit.setCount(1);
        int matches = 0;
        for (var part : parts) if (part.accepts.test(unit.copy())) matches++;
        for (int other : node.ingredients) {
            if (slot != other && MachineHost.same(node.inventory.getItem(other), stack)) matches--;
        }
        return matches > 0;
    }

    // Match the buffer first. Then allow an unmatched part to displace a flexible
    // choice into the player's inventory without moving any items during planning.
    int[] matchParts(List<ItemStack> candidates, int buffered) {
        int[] available = new int[candidates.size()];
        boolean[][] matches = new boolean[parts.size()][candidates.size()];
        for (int i = 0; i < candidates.size(); i++) {
            var stack = candidates.get(i);
            if (stack.isEmpty()) continue;
            if (i < buffered) available[i] = stack.getCount();
            var unit = stack.copy();
            unit.setCount(1);
            for (int j = 0; j < parts.size(); j++)
                matches[j][i] = parts.get(j).accepts.test(unit.copy());
        }
        int[] source = new int[parts.size()];
        java.util.Arrays.fill(source, -1);
        for (int i = 0; i < source.length; i++)
            assign(i, matches, available, source, new boolean[available.length]);
        if (buffered < candidates.size()) {
            for (int i = buffered; i < candidates.size(); i++)
                available[i] = candidates.get(i).getCount();
            for (int i = 0; i < source.length; i++)
                if (source[i] < 0)
                    assign(i, matches, available, source, new boolean[available.length]);
        }
        return source;
    }

    MachinePlan resolve(MachineNode node, MachineRecipe resolver) {
        var slots = node.ingredients;
        var arranged = new ItemStack[node.layout.materials()];
        var candidates = new java.util.ArrayList<ItemStack>(slots.size());
        for (int slot : slots) {
            var stack = node.item(slot);
            // Refills during a paid batch must not redirect it to a different physical stack.
            if (node.batch.busy() && !stack.isEmpty()) stack.setCount(node.batch.reserved(slot));
            candidates.add(stack);
            arranged[slot] = ItemStack.EMPTY;
        }
        int[] source = matchParts(candidates, slots.size());
        for (int i = 0; i < source.length; i++) {
            if (source[i] < 0) return null;
            var stack = candidates.get(source[i]).copy();
            stack.setCount(1);
            arranged[slots.get(i)] = stack;
        }
        var plan = resolver.resolve(new MachineInput(node, arranged));
        if (plan == null
                || !plan.id.equals(node.filter)
                || (plan.tool >= 0
                        && (!node.layout.path().equals("electric_board") || plan.tool != 1))
                || !plan.dish.isEmpty() && node.vesselSlot < 0
                || (!vessel.isEmpty() || !plan.dish.isEmpty())
                        && !MachineHost.same(vessel, plan.dish)) return null;
        // Only remap ingredients. The tool, soup bucket and oil retain their physical slots.
        for (int i = 0; i < slots.size(); i++) {
            var taken = plan.inputs.remove(slots.get(i));
            if (i < source.length ? !Integer.valueOf(1).equals(taken) : taken != null) return null;
        }
        for (int i : source) plan.inputs.merge(slots.get(i), 1, Integer::sum);
        return plan;
    }

    // A slot has one unit of capacity per available item. Move an earlier, more
    // flexible match if a later part needs this slot. Visit each slot at most once
    // per search, even when eight repeated ingredients are waiting for a ninth.
    private static boolean assign(
            int part, boolean[][] matches, int[] available, int[] source, boolean[] visited) {
        for (int slot = 0; slot < available.length; slot++) {
            if (visited[slot] || !matches[part][slot] || available[slot] == 0) continue;
            available[slot]--;
            source[part] = slot;
            return true;
        }
        for (int slot = 0; slot < available.length; slot++) {
            if (visited[slot] || !matches[part][slot]) continue;
            visited[slot] = true;
            for (int other = 0; other < source.length; other++) {
                if (source[other] == slot && assign(other, matches, available, source, visited)) {
                    source[part] = slot;
                    return true;
                }
            }
        }
        return false;
    }
}
