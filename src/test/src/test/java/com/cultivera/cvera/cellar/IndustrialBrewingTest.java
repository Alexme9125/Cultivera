package com.cultivera.cvera.cellar;

import static com.cultivera.cvera.cellar.IndustrialBrewing.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;

class IndustrialBrewingTest {
    private static Pass lookup(String id, int mode) {
        return PASSES.stream()
                .filter(p -> p.mode() == mode && p.input().equals(id))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void separateUnflavoredFluidsAndNoConcentrationCycle() {
        assertEquals(4, new HashSet<>(FLUIDS).size());
        assertEquals(7, PASSES.stream().map(Pass::id).distinct().count());
        assertEquals(14, BATCHES.stream().map(Batch::input).distinct().count());
        assertFalse(PASSES.stream().anyMatch(p -> p.mode() == 1 && SPIRIT.equals(p.input())));
        for (var p : PASSES) {
            assertTrue(FLUIDS.contains(p.input()));
            assertTrue(List.of(SPIRIT, ETHANOL).contains(p.output()));
        }
    }

    @Test
    void compareWholeBatchesIncludingRemaindersAndMedium() {
        for (var batch : BATCHES) {
            var direct = lookup(batch.output(), 0);
            var first = lookup(batch.output(), 1);
            var last = lookup(first.output(), 0);
            assertEquals(batch.volume() * 6, batch.amount(true) * 5);
            assertEquals(1000, first.dose());
            int previous = 0;
            for (boolean boosted : List.of(false, true)) {
                // 20 batches exhaust 500/600/750/900/1000/1200 mB lots at every step.
                int liquid = 20 * batch.amount(boosted);
                assertEquals(0, liquid % direct.dose());
                assertEquals(0, liquid % first.dose());
                int directRuns = liquid / direct.dose();
                int firstRuns = liquid / first.dose();
                assertEquals(0, (firstRuns * first.volume()) % last.dose());
                int lastRuns = firstRuns * first.volume() / last.dose();
                int ethanol = directRuns * direct.volume();
                int premium = lastRuns * last.volume();
                assertEquals(5 * ethanol, 4 * premium);
                int base =
                        20
                                * (8 * 320
                                        + (boosted ? 400 : 0)
                                        + (batch.input().equals("cvera:sorghum_syrup") ? 5120 : 0));
                int net = ethanol * 96 - base - 1280 * directRuns * direct.cycles();
                int alternative =
                        premium * 96
                                - base
                                - 1280 * (firstRuns * first.cycles() + lastRuns * last.cycles());
                assertTrue(net > previous, batch.input());
                assertTrue(alternative > 0 && alternative <= net, batch.input());
                previous = net;
                if (!boosted && batch.volume() == 1000 && !batch.input().endsWith("syrup")) {
                    assertEquals(
                            switch (batch.output()) {
                                case FRUIT -> 24;
                                case GRAIN -> 48;
                                default -> 72;
                            },
                            net / (320 * 20));
                }
            }
        }
    }
}
