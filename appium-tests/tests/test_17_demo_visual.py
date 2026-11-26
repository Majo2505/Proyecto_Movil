"""Versiones pensadas para el video de demo: con pausas para que se vea cada cambio.

Son pruebas opcionales: no entran en la corrida normal. Se corren con -m demo_visual o RUN_DEMO_VISUAL=1.
"""
import time

import pytest
from selenium.common.exceptions import TimeoutException

from pages.bottom_bar import BottomBar
from pages.social_page import SocialPage
from pages.suggestions_page import SuggestionsPage
from test_09_offline import BANNER_OFFLINE, ESPERA_DEL_BANNER, INTENTOS_DE_CORTE
from utils import adb


@pytest.fixture
def red_restaurada():
    yield adb
    try:
        adb.collapse_panel()
    except Exception:
        pass
    try:
        adb.set_network(True)
        adb.wait_network(True)
    except Exception:
        adb.set_network(True)


@pytest.fixture
def vertical_al_final(sesion_iniciada):
    yield sesion_iniciada
    try:
        sesion_iniciada.orientation = "PORTRAIT"
    except Exception:
        pass
    adb.reset_rotation()


def cerrar_panel(driver):
    adb.collapse_panel()
    time.sleep(1)


@pytest.mark.demo
@pytest.mark.demo_visual
@pytest.mark.dispositivo
def test_demo_sin_internet_con_el_panel_de_notificaciones_abierto(sesion_iniciada, red_restaurada):
    driver = sesion_iniciada
    BottomBar(driver).open("social")
    social = SocialPage(driver).wait_loaded()
    assert not social.present_text(BANNER_OFFLINE)

    banner_visto = False
    for intento in range(1, INTENTOS_DE_CORTE + 1):
        driver.open_notifications()
        time.sleep(2)
        adb.set_network(False)
        time.sleep(3)
        cerrar_panel(driver)
        try:
            social.until(
                lambda: social.present_text(BANNER_OFFLINE),
                "no aparecio el banner sin conexion",
                timeout=ESPERA_DEL_BANNER,
            )
            banner_visto = True
            break
        except TimeoutException:
            adb.set_network(True)
            assert adb.wait_network(True), "el emulador no recupero la red"
            social.until(
                lambda: not social.present_text(BANNER_OFFLINE),
                "el banner no desaparecio al reintentar",
                timeout=45,
            )
    assert banner_visto, f"la app no mostro el banner en {INTENTOS_DE_CORTE} cortes"
    time.sleep(3)  # el banner queda a la vista

    driver.open_notifications()
    adb.set_network(True)
    time.sleep(3)
    cerrar_panel(driver)
    social.until(lambda: not social.present_text(BANNER_OFFLINE), "el banner sin conexion no desaparecio", timeout=45)
    time.sleep(2)


@pytest.mark.demo
@pytest.mark.demo_visual
@pytest.mark.dispositivo
def test_demo_girar_la_pantalla_y_hacer_scroll_en_horizontal(vertical_al_final):
    driver = vertical_al_final
    BottomBar(driver).open("sugerencias")
    sugerencias = SuggestionsPage(driver).wait_loaded()
    time.sleep(2)

    driver.orientation = "LANDSCAPE"
    sugerencias.until(lambda: driver.orientation == "LANDSCAPE", "la pantalla no giro a horizontal")
    time.sleep(3)

    sugerencias.scroll("down")
    time.sleep(1)
    sugerencias.scroll("up")
    time.sleep(1)

    driver.orientation = "PORTRAIT"
    sugerencias.until(lambda: driver.orientation == "PORTRAIT", "la pantalla no volvio a vertical")
    BottomBar(driver).wait_selected("sugerencias")
    time.sleep(2)
