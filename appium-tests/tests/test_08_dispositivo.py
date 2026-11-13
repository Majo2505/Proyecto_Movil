import pytest

import config
from pages.bottom_bar import BottomBar
from utils import adb

TITULO_DESCUBRE = "Eventos en la Universidad"


@pytest.fixture
def orientacion(sesion_iniciada):
    yield sesion_iniciada
    try:
        sesion_iniciada.orientation = "PORTRAIT"
    except Exception:
        pass
    adb.reset_rotation()


@pytest.mark.dispositivo
def test_girar_la_pantalla_conserva_la_pestana_activa(orientacion):
    barra = BottomBar(orientacion)
    barra.open("descubre")
    barra.wait_selected("descubre")
    barra.visible_text(TITULO_DESCUBRE)

    orientacion.orientation = "LANDSCAPE"
    barra.until(lambda: orientacion.orientation == "LANDSCAPE", "la pantalla no giro a horizontal")
    barra.wait_selected("descubre")

    orientacion.orientation = "PORTRAIT"
    barra.until(lambda: orientacion.orientation == "PORTRAIT", "la pantalla no volvio a vertical")
    barra.wait_selected("descubre")
    barra.visible_text(TITULO_DESCUBRE)


@pytest.mark.dispositivo
def test_enviar_la_app_a_segundo_plano_y_volver_conserva_la_pantalla(sesion_iniciada):
    barra = BottomBar(sesion_iniciada)
    barra.open("descubre")
    barra.wait_selected("descubre")
    barra.visible_text(TITULO_DESCUBRE)

    sesion_iniciada.press_keycode(3)
    barra.until(lambda: sesion_iniciada.current_package != config.APP_PACKAGE, "la app no paso a segundo plano")

    sesion_iniciada.activate_app(config.APP_PACKAGE)
    barra.until(lambda: sesion_iniciada.current_package == config.APP_PACKAGE, "la app no volvio al frente")
    barra.wait_selected("descubre")
    barra.visible_text(TITULO_DESCUBRE)
