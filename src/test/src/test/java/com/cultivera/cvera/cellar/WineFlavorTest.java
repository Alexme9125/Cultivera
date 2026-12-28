package com.cultivera.cvera.cellar;

import static org.junit.jupiter.api.Assertions.*;

import com.cultivera.cvera.agriculture.FieldVarieties;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class WineFlavorTest {
    @Test
    void everyInheritedNoteHasOneDistinctCaskRecipe() {
        var species =
                Stream.concat(FieldVarieties.FOUNDERS.stream(), FieldVarieties.HYBRIDS.stream())
                        .map(id -> "cvera:" + id)
                        .filter(FieldVarieties::flavored)
                        .toList();
        assertEquals(10, species.size());
        var flavors = new HashSet<String>();
        var woods = new HashSet<String>();
        for (String crop : species) {
            assertNotEquals(FieldVarieties.flavor(crop, 1), FieldVarieties.flavor(crop, 2));
            for (int branch = 1; branch <= 2; branch++) {
                String f = FieldVarieties.flavor(crop, branch);
                String wood = WineFlavor.match(f);
                assertTrue(WineFlavor.wood(wood), f);
                assertTrue(flavors.add(f) || f.equals("caramel"), f);
                woods.add(wood);
                for (String chip : IndustrialBrewing.WOOD) {
                    assertFalse(WineFlavor.blend(f, chip, 1));
                    assertFalse(WineFlavor.blend(f, chip, 2));
                    assertEquals(chip.equals(wood), WineFlavor.blend(f, chip, 3), f);
                }
            }
        }
        assertEquals(19, flavors.size());
        assertEquals(Set.copyOf(IndustrialBrewing.WOOD), woods);
        assertEquals(23, WineFlavor.flavors().size());
    }

    @Test
    void soberClockSurvivesEveryPointAndJuiceRate() {
        for (int points = 1; points <= 9; points++)
            for (int pace : new int[] {200, 300, 400}) {
                var a = new WineAlcohol(points, 0, pace);
                for (int ticks = points * pace; ticks >= 1; ticks--) {
                    assertEquals(ticks, a.remaining());
                    assertEquals(ticks > 6 * pace, a.drunk());
                    a = a.tick();
                }
                assertEquals(WineAlcohol.SOBER, a);
                assertEquals(0, a.remaining());
            }
        assertEquals(WineAlcohol.SOBER, new WineAlcohol(-1, -8, -1));
        assertEquals(9, new WineAlcohol(31, 0, -1).points());
    }

    @Test
    void casksAndPairings() {
        assertEquals(
                19,
                WineFlavor.flavors().stream().filter(f -> !WineFlavor.match(f).isEmpty()).count());
        for (String flavor : WineFlavor.flavors()) {
            String wood = WineFlavor.match(flavor);
            assertFalse(WineFlavor.blend(flavor, wood, 2));
            assertEquals(!wood.isEmpty(), WineFlavor.blend(flavor, wood, 3));
            assertFalse(WineFlavor.blend(flavor, "cold", 3));
            assertFalse(WineFlavor.blend(flavor, "", 3));
            assertTrue(WineFlavor.pairings(flavor, "cold", 3).isEmpty());
        }
        assertEquals("fruit", WineFlavor.pairings("floral", "cherry", 1));
        assertEquals("fruit sweet", WineFlavor.pairings("floral", "cherry", 2));
        assertEquals("sweet", WineFlavor.pairings("honey_sweet", "cherry", 3));
        assertEquals("dark_oak", WineFlavor.match("caramel"));
        assertEquals("warped", WineFlavor.match("night"));
        assertTrue(WineFlavor.meal("minecraft:cooked_cod").contains("fish"));
        assertTrue(WineFlavor.meal("cvera:bowl/porridge/rice").contains("porridge"));
        assertTrue(WineFlavor.meal("cvera:popcorn").contains("baked"));
        assertTrue(WineFlavor.meal("minecraft:stone").isEmpty());
    }

    @Test
    void drunkBoundaryAndSharedClock() {
        var alcohol = WineAlcohol.SOBER;
        assertEquals(1, WineFlavor.alcohol("cvera:wine/wheat_beer"));
        assertEquals(2, WineFlavor.alcohol("cvera:wine/red_wine"));
        assertEquals(3, WineFlavor.alcohol("cvera:wine/brandy"));
        alcohol = alcohol.drink("sorghum_spirit").drink("millet_spirit");
        assertFalse(alcohol.drunk());
        assertEquals("merry", alcohol.stage());
        alcohol = alcohol.drink("corn_whiskey");
        assertTrue(alcohol.drunk());
        assertEquals(9, alcohol.points());
        assertEquals(3600, alcohol.remaining());
        assertEquals(alcohol, alcohol.drink("wheat_beer"));
        for (int i = 0; i < 1199; i++) alcohol = alcohol.tick();
        assertTrue(alcohol.drunk());
        assertFalse(alcohol.tick().drunk());
        assertEquals(6, alcohol.tick().points());
    }

    @Test
    void juicePreservesProgressAndCannotStack() {
        var a = WineAlcohol.SOBER.drink("brandy");
        for (int t = 0; t < 200; t++) a = a.tick();
        var juice = a.juice("cvera:juice/cvera/dewberry");
        assertEquals(750, juice.remaining());
        var punch = juice.juice("cvera:bottle/juice/cvera/dewberry_punch");
        assertEquals(500, punch.remaining());
        assertEquals(punch, punch.juice("cvera:juice/cvera/dewberry"));
        assertEquals(1600, punch.drink("wheat_beer").remaining());
        for (int t = 0; t < 500; t++) punch = punch.tick();
        assertEquals(WineAlcohol.SOBER, punch);
    }
}
