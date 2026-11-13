import pytest

from pages.bottom_bar import BottomBar
from pages.social_page import SocialPage
from utils import adb

BANNER_OFFLINE = "Sin conexión: mostrando datos guardados"


@pytest.fixture
def sin_internet():
    yield adb
    try:
        adb.set_network(True)
        adb.wait_network(True)
    except Exception:
        adb.set_network(True)


@pytest.mark.dispositivo
def test_sin_internet_aparece_el_banner_offline_y_desaparece_al_volver(sesion_iniciada, sin_internet):
    BottomBar(sesion_iniciada).open("social")
    social = SocialPage(sesion_iniciada).wait_loaded()
    assert not social.present_text(BANNER_OFFLINE)

    sin_internet.set_network(False)
    assert sin_internet.wait_network(False), "el emulador sigue con red despues de apagarla"
    social.until(lambda: social.present_text(BANNER_OFFLINE), "no aparecio el banner sin conexion", timeout=30)

    sin_internet.set_network(True)
    assert sin_internet.wait_network(True), "el emulador no recupero la red"
    social.until(lambda: not social.present_text(BANNER_OFFLINE), "el banner sin conexion no desaparecio", timeout=45)
