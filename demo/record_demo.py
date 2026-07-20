import time
from pathlib import Path
from playwright.sync_api import sync_playwright

DEMO_BASE = "http://localhost:8090"
UI_BASE = "http://localhost:5183"
VIDEO_DIR = Path(__file__).parent / "video_output"
VIDEO_DIR.mkdir(exist_ok=True)


def run():
    with sync_playwright() as p:
        browser = p.chromium.launch()
        context = browser.new_context(
            viewport={"width": 1280, "height": 720},
            record_video_dir=str(VIDEO_DIR),
            record_video_size={"width": 1280, "height": 720},
        )
        page = context.new_page()

        # 1. Title slide
        page.goto(f"{DEMO_BASE}/slide-title.html")
        page.wait_for_timeout(3500)

        # 2. Architecture slide
        page.goto(f"{DEMO_BASE}/slide-architecture.html")
        page.wait_for_timeout(4500)

        # 3. Live UI - walk through existing 5 tabs
        page.goto(UI_BASE)
        page.wait_for_selector("text=Business Credit Application")
        page.wait_for_timeout(1800)

        for label in ["Facility", "Cobower", "Collateral", "Collateral Owner", "Scorecard"]:
            page.get_by_role("button", name=label, exact=True).click()
            page.wait_for_timeout(1600)

        # 4. Intro to adding a new service
        page.goto(f"{DEMO_BASE}/slide-newservice-intro.html")
        page.wait_for_timeout(4500)

        # 5. Admin console - live registration
        page.goto(f"{DEMO_BASE}/admin-console.html")
        page.wait_for_timeout(2500)
        page.click("#registerBtn")
        page.wait_for_selector("#tabsPanel", state="visible")
        page.wait_for_timeout(4000)

        # 6. Back to the live UI - new tab now present, auto-populated
        page.goto(UI_BASE)
        page.wait_for_selector("text=Business Credit Application")
        page.wait_for_timeout(1500)
        page.get_by_role("button", name="Financial Balance Sheet", exact=True).click()
        page.wait_for_timeout(3000)

        # 7. Outro
        page.goto(f"{DEMO_BASE}/slide-outro.html")
        page.wait_for_timeout(4000)

        video_path = page.video.path()
        page.close()
        context.close()
        browser.close()
        print("VIDEO_SAVED:", video_path)


if __name__ == "__main__":
    run()
