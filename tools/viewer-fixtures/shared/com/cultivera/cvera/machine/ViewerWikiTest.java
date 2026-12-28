package com.cultivera.cvera.machine;

import com.mojang.logging.LogUtils;
import com.wikiera.core.api.EraRecipeProvider;
import com.wikiera.core.model.WikiItemStack;
import com.wikiera.core.model.WikiMachineRecipe;
import java.util.List;
import java.util.ServiceLoader;

final class ViewerWikiTest {
    private static final String BOTTLE = "minecraft:glass_bottle";
    private static final boolean ECO = "1".equals(System.getenv("CVERA_ECOLERA"));
    private static final boolean ENGLISH = "en_us".equals(System.getenv("CVERA_LANGUAGE"));
    private static final String WATER = ENGLISH ? "1000 mB Water" : "1000 mB 水";
    private static final String BREWER = "cvera:industrial_brewer";
    private static final String STILL = "cvera:distiller";
    private static final String COLUMN = "cvera:rectifier";

    static void verify(int round) {
        var providers =
                ServiceLoader.load(EraRecipeProvider.class).stream()
                        .map(ServiceLoader.Provider::get)
                        .toList();
        var cvera =
                providers.stream()
                        .filter(p -> p.id().equals("cvera:machines"))
                        .findFirst()
                        .orElseThrow(
                                () ->
                                        new IllegalStateException(
                                                "Missing Cultivera Wikiera provider " + providers));
        var byOutput = cvera.getRecipesForOutput("cvera:empty_can");
        var byInput = cvera.getRecipesForInput("mhera:tin_casing");
        var grape =
                cvera.getRecipesForInput("cvera:grape").stream()
                        .filter(r -> r.machine().equals("cvera:organic_chamber"))
                        .count();
        if (byOutput.stream().noneMatch(r -> r.machine().equals("cvera:can_shaper"))
                || byInput.stream().noneMatch(r -> r.produces("cvera:empty_can"))
                || grape != (round == 1 ? 0 : ECO ? 3 : 2))
            throw new IllegalStateException(
                    "Wikiera fixture mismatch " + grape + " " + byInput + " " + byOutput);
        verifyBreeding(cvera);
        verifyBottles(cvera);
        verifyIndustry(cvera);
        LogUtils.getLogger()
                .info(
                        "CVERA WIKIERA OK round {} grape {} bottles, mash, blends, industrial brewing, concentration, FE, aliases, culture={} language={}",
                        round,
                        grape,
                        ECO,
                        System.getenv("CVERA_LANGUAGE"));
    }

    private static List<WikiMachineRecipe> on(List<WikiMachineRecipe> recipes, String machine) {
        return recipes.stream().filter(r -> r.machine().equals(machine)).toList();
    }

    private static void check(boolean ok, String name, Object seen) {
        if (!ok) throw new IllegalStateException("Wikiera " + name + " " + seen);
    }

    private static void energy(WikiMachineRecipe r, int rate, int duration) {
        check(r.energyUnit().equals("FE") && r.energyPerTickLong() == rate
                && r.durationTicks() == duration && r.totalEnergy() == (long) rate * duration,
                "energy", r);
    }

    private static WikiMachineRecipe only(List<WikiMachineRecipe> rows, String name) {
        check(rows.size() == 1, name, rows);
        return rows.get(0);
    }

    private static void verifyBottles(EraRecipeProvider wiki) {
        for (String old : List.of("cvera:wine/red_wine/young", "cvera:mash/sorghum_spirit/aged")) {
            check(wiki.getRecipesForInput(old).isEmpty() && wiki.getRecipesForOutput(old).isEmpty(),
                    "old liquid lookup", old);
        }
        for (String barrel : List.of("cvera:barrel", "cvera:iron_barrel")) {
            String ale = "cvera:bottle/wine/dewberry_ale/reserve";
            var brew = only(on(wiki.getRecipesForOutput(ale), barrel), ale);
            check(brew.inputs().equals(List.of(WikiItemStack.of(BOTTLE, 4),
                            WikiItemStack.of("minecraft:wheat", 3), WikiItemStack.of("cvera:golden_hops"),
                            WikiItemStack.of("cvera:dewberry", 2)))
                            && brew.outputs().equals(List.of(WikiItemStack.of(ale, 4)))
                            && brew.fluidInput().equals(WATER) && brew.fluidOutput().isEmpty(),
                    "bottled ale", brew);
            energy(brew, 0, barrel.equals("cvera:barrel") ? 18000 : 13500);
            check(wiki.getRecipesForInput("cvera:dewberry").contains(brew)
                            && wiki.getRecipesForInput("minecraft:water_bucket").contains(brew)
                            && wiki.getRecipesForInput(BOTTLE).contains(brew),
                    "barrel input direction", brew);
            for (String finish : List.of("cvera:toasted_oak_chips", "minecraft:ice")) {
                check(on(wiki.getRecipesForInput(finish), barrel).stream().anyMatch(r ->
                                r.produces(ale) && r.inputs().contains(WikiItemStack.of(finish))
                                        && r.fluidInput().equals(WATER) && r.fluidOutput().isEmpty()),
                        "optional finish", finish);
            }
            check(on(wiki.getRecipesForInput("cvera:oak_chips"), barrel).isEmpty(),
                    "raw chips offered for brewing", barrel);
        }
        var empties = on(wiki.getRecipesForOutput(BOTTLE), STILL);
        for (var pair : List.of(
                List.of("wine/red_wine", "brandy"), List.of("wine/sweet_wine", "sorghum_rum"),
                List.of("wine/millet_wine", "millet_spirit"), List.of("mash/sorghum_spirit", "sorghum_spirit"),
                List.of("mash/corn_whiskey", "corn_whiskey"))) {
            for (String grade : List.of("young", "aged", "reserve")) {
                String source = "cvera:bottle/" + pair.get(0) + "/" + grade;
                String drink = "cvera:bottle/wine/" + pair.get(1) + "/" + grade;
                var distill = only(on(wiki.getRecipesForInput(source), STILL), source);
                energy(distill, 32, 200);
                check(distill.inputs().equals(List.of(WikiItemStack.of(source, 4)))
                                && distill.outputs().equals(List.of(WikiItemStack.of(drink, 2),
                                        WikiItemStack.of(BOTTLE, 2)))
                                && distill.fluidInput().isEmpty() && distill.fluidOutput().isEmpty()
                                && distill.machineName().equals(ENGLISH ? "Distiller" : "蒸馏机")
                                && wiki.getRecipesForOutput(drink).contains(distill)
                                && empties.contains(distill) && wiki.getRecipesForInput(drink).isEmpty(),
                        "distillation and empty bottles", distill);
            }
        }
    }

    private static void verifyIndustry(EraRecipeProvider wiki) {
        String fruit = "cvera:industrial_fruit_wine", grain = "cvera:industrial_grain_wine";
        String molasses = "cvera:industrial_molasses_wine", spirit = "cvera:industrial_spirit";
        var medium = on(wiki.getRecipesForInput("ecera:culture_medium"), BREWER);
        check(ECO != medium.isEmpty(), "culture availability", medium);
        for (String alias : List.of("ecera:culture_medium_cell", "ecera:basic_culture_medium_cell",
                "ecera:culture_medium_bucket")) {
            check(on(wiki.getRecipesForInput(alias), BREWER).equals(medium), "culture alias", alias);
        }
        record Batch(String input, int count, String result, String display, int volume) {}
        String fruitName = ENGLISH ? "Industrial Fruit Wine" : "工业果酒";
        String grainName = ENGLISH ? "Industrial Grain Wine" : "工业谷物酒";
        String molassesName = ENGLISH ? "Industrial Molasses Wine" : "工业糖蜜酒";
        for (var b : List.of(
                new Batch("minecraft:apple", 4, fruit, fruitName, 750),
                new Batch("cvera:grape", 4, fruit, fruitName, 1000),
                new Batch("cvera:juicy_grape", 3, fruit, fruitName, 1000),
                new Batch("cvera:corn", 4, grain, grainName, 750),
                new Batch("cvera:millet_grain", 4, grain, grainName, 1000),
                new Batch("cvera:sorghum", 4, grain, grainName, 1000),
                new Batch("cvera:brewing_sorghum", 3, grain, grainName, 1000),
                new Batch("minecraft:sugar", 8, molasses, molassesName, 500),
                new Batch("cvera:honey_sorghum", 8, molasses, molassesName, 1000),
                new Batch("cvera:sorghum_syrup", 1, molasses, molassesName, 1000))) {
            var rows = on(wiki.getRecipesForInput(b.input()), BREWER);
            var reverse = on(wiki.getRecipesForOutput(b.result()), BREWER);
            check(rows.size() == (ECO ? 2 : 1) && reverse.containsAll(rows), "industrial lookup", rows);
            for (var row : rows) {
                energy(row, 8, 320);
                boolean boosted = medium.contains(row);
                int amount = boosted ? b.volume() * 6 / 5 : b.volume();
                String mediumName = ENGLISH ? "Culture Medium" : "培养液";
                check(row.inputs().equals(List.of(WikiItemStack.of(b.input(), b.count())))
                                && row.outputs().isEmpty()
                                && row.fluidInput().equals(WATER + (boosted ? " + 50 mB " + mediumName : ""))
                                && row.fluidOutput().equals(amount + " mB " + b.display())
                                && row.machineName().startsWith(ENGLISH ? "Industrial Brewer" : "工业酿酒机")
                                && boosted == row.machineName().contains("20%"),
                        "industrial recipe", row);
            }
            check(rows.stream().filter(medium::contains).count() == (ECO ? 1 : 0), "dose", rows);
        }
        var ethanol = on(wiki.getRecipesForOutput("mhera:ethanol"), COLUMN);
        check(ethanol.size() == 4 && on(wiki.getRecipesForOutput("mhera:ethanol_bucket"), COLUMN).equals(ethanol)
                        && on(wiki.getRecipesForOutput("mhera:ethanol_cell"), COLUMN).equals(ethanol)
                        && on(wiki.getRecipesForInput("mhera:ethanol"), COLUMN).isEmpty(),
                "ethanol direction", ethanol);
        String spiritName = ENGLISH ? "Industrial Spirit" : "工业烈酒";
        var concentrate = on(wiki.getRecipesForOutput(spirit), COLUMN);
        check(concentrate.size() == 3, "spirit routes", concentrate);
        record Pass(String raw, String name, int refined, int concentrated) {}
        for (var pass : List.of(new Pass(fruit, fruitName, 40, 250), new Pass(grain, grainName, 60, 375),
                new Pass(molasses, molassesName, 80, 500), new Pass(spirit, spiritName, 100, 0))) {
            var rows = on(wiki.getRecipesForInput(pass.raw()), COLUMN);
            check(rows.size() == (pass.concentrated() == 0 ? 1 : 2), "column passes", rows);
            for (var row : rows) {
                boolean first = concentrate.contains(row);
                int input = first ? 1000 : pass.concentrated() == 0 ? 125 : 250;
                String output = first ? pass.concentrated() + " mB " + spiritName
                        : pass.refined() + " mB " + (ENGLISH ? "Ethanol" : "乙醇");
                String mode = first ? (ENGLISH ? "Concentrate" : "提浓") : (ENGLISH ? "Rectify" : "精馏");
                energy(row, 16, first ? 480 : 80);
                check(first != ethanol.contains(row) && row.inputs().isEmpty() && row.outputs().isEmpty()
                                && row.fluidInput().equals(input + " mB " + pass.name())
                                && row.fluidOutput().equals(output)
                                && row.machineName().endsWith(" · " + mode),
                        "column direction or mode", row);
            }
        }
    }

    private static void verifyBreeding(EraRecipeProvider cvera) {
        var juice = cvera.getRecipesForOutput("cvera:bottle/juice/cvera/grape");
        var grapes = juice.stream()
                .filter(recipe -> recipe.machine().equals("cvera:juicer")
                        && recipe.fluidOutput().startsWith("250 mB "))
                .flatMap(recipe -> recipe.inputs().stream())
                .map(input -> input.item() + "@" + input.count())
                .collect(java.util.stream.Collectors.toSet());
        if (!grapes.equals(java.util.Set.of("cvera:grape@2", "cvera:juicy_grape@1")))
            throw new IllegalStateException("Grape press costs " + grapes);
        var milling = cvera.getRecipesForInput("cvera:flour_sorghum");
        if (milling.stream().noneMatch(r -> r.machine().equals("cvera:food_processor")
                        && r.outputs().size() == 1 && r.outputs().get(0).count() == 2
                        && r.produces("cvera:sorghum_flour")))
            throw new IllegalStateException("Milling yield " + milling);
        var porridge = cvera.getRecipesForInput("cvera:pumpkin_millet_mix");
        if (porridge.stream().noneMatch(r -> r.machine().equals("cvera:porridge_cooker")
                        && r.inputs().get(0).count() == 1 && r.fluidInput().startsWith("500 mB ")
                        && r.fluidOutput().startsWith("500 mB ")))
            throw new IllegalStateException("Porridge portion " + porridge);
        for (String grain : java.util.List.of("cvera:sorghum", "cvera:brewing_sorghum")) {
            int cost = grain.equals("cvera:sorghum") ? 4 : 3;
            for (String machine : java.util.List.of("cvera:barrel", "cvera:iron_barrel")) {
                long grades = cvera.getRecipesForInput(grain).stream()
                        .filter(r -> r.machine().equals(machine) && r.inputs().get(1).count() == cost && r.inputs().get(0).count()==4
                                && r.fluidInput().startsWith("1000 mB ")
                                && r.outputs().size()==1 && r.outputs().get(0).count()==4)
                        .count();
                if (grades != 3)
                    throw new IllegalStateException("Mash grades " + grain + " " + machine + " " + grades);
            }
        }
    }
}
