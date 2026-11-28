import base64
import time

import pytest

import config
from pages.bottom_bar import BottomBar
from pages.login_page import LoginPage
from utils import media


@pytest.fixture
def grabacion():
    yield


@pytest.mark.demo
@pytest.mark.demo_visual
def test_demo_grabacion_de_pantalla_con_start_y_stop_recording(driver, grabacion):
    driver.start_recording_screen(timeLimit=180)
    time.sleep(2)
    try:
        login = LoginPage(driver).wait_loaded()
        time.sleep(2)
        login.login(config.TEST_EMAIL, config.TEST_PASSWORD)
        barra = BottomBar(driver).wait_loaded()
        for pestana in ("sugerencias", "descubre", "social"):
            barra.open(pestana)
            barra.wait_selected(pestana)
            time.sleep(2)
    finally:
        video_base64 = driver.stop_recording_screen()

    datos = base64.b64decode(video_base64)
    config.VIDEOS_DIR.mkdir(parents=True, exist_ok=True)
    (config.VIDEOS_DIR / "14_grabacion_pantalla.mp4").write_bytes(datos)
    assert len(datos) > 10_000, "el video grabado esta vacio o es demasiado pequeno"
    assert b"ftyp" in datos[:32], "lo que devolvio stop_recording_screen no es un mp4"
