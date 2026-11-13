import pytest

from pages.base_page import BasePage
from utils import adb, media

TITULO = "Aviso Appium"


@pytest.fixture
def panel_cerrado(sesion_iniciada):
    yield sesion_iniciada
    try:
        pagina = BasePage(sesion_iniciada)
        if pagina.present_text("Clear all"):
            pagina.tap_text("Clear all")
    except Exception:
        pass
    adb.collapse_panel()


@pytest.mark.push
@pytest.mark.dispositivo
def test_panel_de_notificaciones_muestra_un_aviso_de_descanso(panel_cerrado):
    pagina = BasePage(panel_cerrado)
    adb.post_notification("appium", TITULO, "Tienes 15 minutos libres")

    panel_cerrado.open_notifications()

    pagina.visible_text(TITULO)
    media.save_screenshot(panel_cerrado, "notificaciones_panel_abierto")
