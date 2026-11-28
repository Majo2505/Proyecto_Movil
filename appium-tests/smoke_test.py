from appium import webdriver

from selenium.webdriver.support.ui import WebDriverWait

import config
from conftest import build_options


def main():
    options = build_options("com.android.settings", ".Settings")
    driver = webdriver.Remote(config.APPIUM_URL, options=options)
    try:
        print("Sesion iniciada en", config.UDID)
        WebDriverWait(driver, config.EXPLICIT_WAIT).until(
            lambda d: d.current_package == "com.android.settings"
        )
        print("Paquete actual:", driver.current_package)
        config.REPORTS_DIR.mkdir(parents=True, exist_ok=True)
        destino = config.REPORTS_DIR / "smoke_ajustes.png"
        driver.get_screenshot_as_file(str(destino))
        print("Captura guardada en", destino)
    finally:
        driver.quit()


if __name__ == "__main__":
    main()
