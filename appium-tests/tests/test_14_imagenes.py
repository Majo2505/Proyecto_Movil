import pytest
from selenium.common.exceptions import UnknownMethodException

from pages.bottom_bar import BottomBar
from pages.profile_page import ProfilePage

SIMILITUD_MINIMA_MISMO_TEMA = 0.95
SIMILITUD_MAXIMA_TEMA_DISTINTO = 0.5


def similitud(driver, primera, segunda):
    try:
        return driver.get_images_similarity(primera, segunda, visualize=False)["score"]
    except UnknownMethodException:
        pytest.skip("el servidor no tiene el plugin images: arrancalo con --use-plugins=images")


@pytest.mark.images
@pytest.mark.interfaz
def test_capturas_del_tema_claro_y_oscuro_se_distinguen_con_getsimilarity(sesion_iniciada):
    BottomBar(sesion_iniciada).open("perfil")
    perfil = ProfilePage(sesion_iniciada).wait_loaded()

    perfil.select_theme("light")
    perfil.wait_background_lighter_than(200)
    claro_a = sesion_iniciada.get_screenshot_as_base64()
    claro_b = sesion_iniciada.get_screenshot_as_base64()

    perfil.select_theme("dark")
    perfil.wait_background_darker_than(60)
    oscuro_a = sesion_iniciada.get_screenshot_as_base64()

    assert similitud(sesion_iniciada, claro_a, claro_b) >= SIMILITUD_MINIMA_MISMO_TEMA
    assert similitud(sesion_iniciada, claro_a, oscuro_a) < SIMILITUD_MAXIMA_TEMA_DISTINTO
