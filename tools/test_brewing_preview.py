"""Offline checks for the 4.1 brewing handbook. Run after generating Brewing.html."""
from playwright.sync_api import sync_playwright
from brewing_preview import ROOT, payload

data = payload()
shots = ROOT / "build/brewing-design"
shots.mkdir(exist_ok=True)
issues = []
with sync_playwright() as p:
    browser = p.chromium.launch(headless=True)
    page = browser.new_page(offline=True, viewport={"width": 1360, "height": 955})
    page.on("pageerror", lambda error: issues.append(str(error)))
    page.goto((ROOT / "docs/Brewing.html").as_uri())
    page.set_default_timeout(3000)

    def shot(name):
        assert page.evaluate("document.documentElement.scrollWidth <= innerWidth")
        assert page.evaluate("Array.from(document.images).every(x=>x.complete && x.naturalWidth)")
        page.screenshot(path=shots / (name + ".png"), full_page=True)

    assert "春樱花香" in page.inner_text("#result"), issues
    shot("tasting")
    kinds = set()
    for i, wine in enumerate(data["drinks"]):
        page.click(f'#list [data-key="{i}"]')
        assert page.inner_text("#name") == wine["title"]
        assert wine["buff"] in page.inner_text("#result")
        if wine["key"] == "dewberry_ale":
            for pair, name in data["ale"].items():
                for option, value in zip(page.locator("#notes select").all(), pair.split('_')):
                    option.select_option(value)
                assert data["notes"][name][0] in page.inner_text("#result")
                assert not page.is_visible("#match")
        elif wine["crops"]:
            for note in data["crops"][wine["crops"][0]]:
                page.select_option("#notes select", note)
                page.click("#match")
                assert data["blends"][note][0] in page.inner_text("#result"), note
                kinds.add(note)
    assert len(kinds) == 19
    page.click('#grades [data-key="0"]')
    assert "典藏加成" not in page.inner_text("#result")
    page.click('#wood [data-key="cold"]')
    assert "减半" in page.inner_text("#result")
    page.click('#barrels [data-key="iron_barrel"]')
    assert "3 分钟 45 秒" in page.inner_text("#time")
    page.click("#power")
    assert "138,800 FE" in page.inner_text("#compare")
    assert "1,920 mB" in page.inner_text("#compare")
    shot("industrial")
    page.select_option("#raw", "2")
    page.locator("#batches").press("Home")
    assert "160 mB" in page.inner_text("#compare")
    assert "200 mB" in page.inner_text("#compare")
    page.uncheck("#eco")
    assert "7,680 FE" in page.inner_text("#compare")
    page.locator("#batches").press("End")
    for i, recipe in enumerate(data["factory"]["recipes"]):
        page.select_option("#raw", str(i))
        for boost in (False, True):
            page.set_checked("#eco", boost)
            volume = recipe["volume"] * (24 if boost else 20)
            rate = {"FRUIT": 40, "GRAIN": 60, "MOLASSES": 80}[recipe["kind"]]
            direct = volume // 250 * rate
            after = direct * 5 // 4
            expense = 20 * (2560 + (400 if boost else 0))
            net = direct * 96 - expense - volume // 250 * 1280
            alternative = after * 96 - expense - volume // 1000 * 7680 - after // 100 * 1280
            totals = page.locator("#compare .total").all_inner_texts()
            assert totals == [f"{direct:,} mB", f"{net:,} FE", f"{after:,} mB", f"{alternative:,} FE"], (i, totals)
            assert 0 < alternative <= net
    page.set_viewport_size({"width": 390, "height": 850})
    shot("mobile-industrial")
    page.click("#tasting")
    shot("mobile-tasting")
    browser.close()
    assert not issues, issues
print("Verified 21 drinks, 19 blends, 4 ale flavors, 14 industrial recipe choices, desktop and mobile.")
