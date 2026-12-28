package com.cultivera.cvera.machine;

import com.cultivera.cvera.WikiInventory;
import com.mojang.logging.LogUtils;
import com.wikiera.mc.WikiClientRuntime;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;

/** Isolated world and client used only by tools/test_wiki.py. */
final class PanelCaptureStages {
    private static final String WORLD = "Cultivera Wiki " + UUID.randomUUID();
    private static final List<String> ITEMS = List.of(
            "grape_seeds", "organic_chamber", "electric_pot", "can/minecraft/golden_apple",
            "bottle/juice/farmersdelight/cooked_rice", "bowl/corn_porridge",
            "meal_flask", "bottle/wine/brandy/reserve", "rectifier", "distiller",
            "pollination_brush", "bowl/pumpkin_millet_porridge", "bottle/juice/cvera/dewberry_punch",
            "industrial_brewer", "barrel", "toasted_oak_chips",
            "bottle/mash/sorghum_spirit/young", "bottle/wine/dewberry_ale/reserve",
            "bottle/sauce/kaleidoscope_cookery/tea_egg", "bottle/wine/ice_wine/aged");
    private static final List<String> TOPICS = List.of(
            "mhera:crop_breeding", "mhera:crop_reference", "mhera:crop_diareed#cross",
            "mhera:crop_seed_bag", "mhera:crop_automation", "mhera:cultivera_fields",
            "cvera:field_breeding", "cvera:field_crosses#light", "cvera:field_selection",
            "cvera:field_seed_farm", "cvera:brewing_guide", "cvera:brewing_flavors",
            "cvera:brewing_casks#wood_cherry", "cvera:brewing_ale#combinations",
            "cvera:brewing_pairings", "cvera:brewing_alcohol", "cvera:brewing_industrial#medium",
            "cvera:industrial_molasses_wine");
    private static final List<String> shots = new ArrayList<>();
    private static int stage, wait, elapsed, index, count;
    private static String anchor;

    private static String filename(String key) {
        return key.replace('/', '_').replace(':', '_').replace('#', '_') + ".png";
    }

    static void tick() {
        if (!"1".equals(System.getenv("CVERA_WIKI_CAPTURE")) || stage < 0) return;
        var mc = Minecraft.getInstance();
        try {
            if (++elapsed > 3600) throw new IllegalStateException("Timed out stage " + stage);
            if (wait-- > 0 || BaseShot.overlay(mc)) return;
            if (stage == 0) {
                if (!PanelCapture.ready(mc)) return;
                mc.options.pauseOnLostFocus = false;
                stage = 1;
                PanelCapture.create(mc, WORLD);
                return;
            }
            var server = mc.getSingleplayerServer();
            if (server == null || mc.level == null || mc.player == null) return;
            if (!server.getWorldData().getLevelName().equals(WORLD)) throw new IllegalStateException("Wrong world");
            var wiki = WikiClientRuntime.get();
            if (stage == 1) {
                if (BaseShot.screen(mc) != null) return;
                stage = 2;
                wait = 30;
                return;
            }
            if (stage == 2) {
                count = WikiInventory.check();
                for (String item : ITEMS) {
                    if (count == 225 && (item.equals("electric_pot") || item.contains("farmersdelight/"))) continue;
                    if (count < 368 && (item.contains("kaleidoscope_cookery/") || item.contains("/ice_wine/"))) continue;
                    shots.add(item);
                }
                shots.addAll(TOPICS);
                Files.createDirectories(Path.of("screenshots/wiki"));
                stage = 3;
            }
            if (stage == 3) {
                if (index == shots.size()) {
                    if (!Files.isRegularFile(Path.of("screenshots/wiki",filename(shots.get(index-1))))) return;
                    LogUtils.getLogger().info("CVERA WIKI PASS {} items {} captures {}", count, index, wiki.repository().getLanguage());
                    stage = -1;
                    mc.stop();
                    return;
                }
                String key = shots.get(index);
                anchor = key.contains(":") ? key : wiki.anchorForItem("cvera:" + key);
                if (anchor == null) throw new IllegalStateException("Missing page " + key);
                wiki.openWiki(anchor);
                wait = 15;
                stage = 4;
                return;
            }
            if (BaseShot.screen(mc) == null || !BaseShot.screen(mc).getClass().getName().startsWith("com.wikiera."))
                throw new IllegalStateException("Missing screen " + BaseShot.screen(mc));
            var current = wiki.history().current().orElseThrow().anchor();
            if (!current.toAnchorString().equals(anchor))
                throw new IllegalStateException("Expected " + anchor + ", opened " + current);
            BaseShot.save(mc, "wiki/" + filename(shots.get(index)));
            BaseShot.show(mc,null);
            index++;
            stage = 3;
            wait = 3;
        } catch (Throwable e) {
            LogUtils.getLogger().error("CVERA WIKI FAILED", e);
            stage = -1;
            mc.stop();
        }
    }
}
