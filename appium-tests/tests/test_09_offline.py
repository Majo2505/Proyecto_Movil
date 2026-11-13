import pytest
from selenium.common.exceptions import TimeoutException

from pages.bottom_bar import BottomBar
from pages.social_page import SocialPage
from utils import adb

BANNER_OFFLINE = "Sin conexión: mostrando datos guardados"
INTENTOS_DE_CORTE = 4
ESPERA_DEL_BANNER = 12


@pytest.fixture
def sin_internet():
    yield adb
    try:
        adb.set_network(True)
        adb.wait_network(True)
    except Exception:
        adb.set_network(True)


def cortar_hasta_ver_el_banner(social):
    for intento in range(1, INTENTOS_DE_CORTE + 1):
        adb.set_network(False)
        assert adb.wait_network(False), "el emulador sigue con red despues de apagarla"
        try:
            social.until(
                lambda: social.present_text(BANNER_OFFLINE),
                "no aparecio el banner sin conexion",
                timeout=ESPERA_DEL_BANNER,
            )
            return intento
        except TimeoutException:
            adb.set_network(True)
            assert adb.wait_network(True), "el emulador no recupero la red"
            social.until(
                lambda: not social.present_text(BANNER_OFFLINE),
                "el banner no desaparecio al reintentar",
                timeout=45,
            )
    pytest.fail(f"sin red en el emulador, pero la app no mostro el banner en {INTENTOS_DE_CORTE} cortes", pytrace=False)


@pytest.mark.dispositivo
def test_sin_internet_aparece_el_banner_offline_y_desaparece_al_volver(sesion_iniciada, sin_internet):
    BottomBar(sesion_iniciada).open("social")
    social = SocialPage(sesion_iniciada).wait_loaded()
    assert not social.present_text(BANNER_OFFLINE)

    intentos = cortar_hasta_ver_el_banner(social)
    print(f"cortes necesarios para que la app mostrara el banner: {intentos}")

    sin_internet.set_network(True)
    assert sin_internet.wait_network(True), "el emulador no recupero la red"
    social.until(lambda: not social.present_text(BANNER_OFFLINE), "el banner sin conexion no desaparecio", timeout=45)
