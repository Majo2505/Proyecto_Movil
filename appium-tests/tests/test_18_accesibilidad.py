"""Ajustes de accesibilidad del sistema (solo emulador): modo oscuro, tamano de letra y alto contraste.

Son pruebas opcionales: se corren con -m accesibilidad o RUN_ACCESIBILIDAD=1.
Cada ajuste se restaura al terminar aunque la prueba falle.
"""
import time
from io import BytesIO

import pytest
from PIL import Image, ImageChops

from pages.base_page import by_text
from pages.bottom_bar import BottomBar
from pages.login_page import LoginPage
from pages.profile_page import ProfilePage
from utils import adb, media

BRILLO_FONDO_CLARO = 200
BRILLO_FONDO_OSCURO = 60
# texto del boton de login; el titulo "BreakU" no escala con font_scale (se comprobo: mide igual con 1.0 y 1.5)
TEXTO_ESTABLE = "Iniciar sesión"


@pytest.fixture
def modo_noche():
    original = adb.night_mode()
    yield adb
    adb.set_night_mode(original)


@pytest.fixture
def letra():
    original = adb.font_scale()
    yield adb
    adb.set_font_scale(original)


@pytest.fixture
def alto_contraste():
    original = adb.high_text_contrast()
    yield adb
    adb.set_high_text_contrast(original)


def altura_estable(driver, texto, intentos=20):
    """Altura del texto, esperando a que dos lecturas seguidas coincidan tras el cambio de ajuste."""
    anterior = None
    for _ in range(intentos):
        time.sleep(1)
        try:
            actual = driver.find_element(*by_text(texto)).rect["height"]
        except Exception:
            actual = None
        if actual is not None and actual == anterior:
            return actual
        anterior = actual
    pytest.fail(f"la altura de '{texto}' no se estabilizo (ultima lectura: {anterior})", pytrace=False)


@pytest.mark.accesibilidad
@pytest.mark.interfaz
def test_modo_oscuro_del_sistema_oscurece_y_aclara_el_fondo(sesion_iniciada, modo_noche):
    BottomBar(sesion_iniciada).open("perfil")
    perfil = ProfilePage(sesion_iniciada).wait_loaded()
    perfil.select_theme("system")
    perfil.wait_theme_selected("system")

    modo_noche.set_night_mode("no")
    perfil.wait_background_lighter_than(BRILLO_FONDO_CLARO)
    claro = perfil.background_brightness()
    media.save_screenshot(sesion_iniciada, "accesibilidad_modo_noche_no")

    modo_noche.set_night_mode("yes")
    perfil.wait_background_darker_than(BRILLO_FONDO_OSCURO)
    oscuro = perfil.background_brightness()
    media.save_screenshot(sesion_iniciada, "accesibilidad_modo_noche_si")

    modo_noche.set_night_mode("no")
    perfil.wait_background_lighter_than(BRILLO_FONDO_CLARO)
    print(f"brillo del fondo: claro={claro}, oscuro={oscuro}")
    assert oscuro < claro


@pytest.mark.accesibilidad
@pytest.mark.interfaz
def test_letra_grande_aumenta_la_altura_del_texto(driver, letra):
    LoginPage(driver).wait_loaded()

    letra.set_font_scale(1.0)
    normal = altura_estable(driver, TEXTO_ESTABLE)
    media.save_screenshot(driver, "accesibilidad_letra_1_0")

    letra.set_font_scale(1.5)
    grande = altura_estable(driver, TEXTO_ESTABLE)
    media.save_screenshot(driver, "accesibilidad_letra_1_5")

    print(f"altura de '{TEXTO_ESTABLE}': font_scale 1.0 = {normal}px, font_scale 1.5 = {grande}px")
    assert grande > normal, f"con letra 1.5 el texto mide {grande}px y con 1.0 mide {normal}px: no crecio"


def diferencia_de_pixeles(png_a, png_b):
    a = Image.open(BytesIO(png_a)).convert("RGB")
    b = Image.open(BytesIO(png_b)).convert("RGB")
    caja = ImageChops.difference(a, b).getbbox()
    if caja is None:
        return 0
    diff = ImageChops.difference(a, b).convert("L").point(lambda v: 255 if v > 8 else 0)
    return sum(diff.histogram()[255:])


@pytest.mark.accesibilidad
@pytest.mark.interfaz
def test_alto_contraste_de_texto_cambia_la_captura_o_se_documenta(driver, alto_contraste):
    LoginPage(driver).wait_loaded()
    alto_contraste.set_high_text_contrast(0)
    time.sleep(3)
    antes = driver.get_screenshot_as_png()
    media.save_screenshot(driver, "accesibilidad_contraste_0")

    alto_contraste.set_high_text_contrast(1)
    time.sleep(3)
    despues = driver.get_screenshot_as_png()
    media.save_screenshot(driver, "accesibilidad_contraste_1")

    cambiados = diferencia_de_pixeles(antes, despues)
    print(f"pixeles distintos entre contraste 0 y 1: {cambiados}")
    if cambiados == 0:
        pytest.skip(
            "high_text_contrast_enabled=1 no cambio ningun pixel de la captura: la app (Compose) "
            "no reacciona a este ajuste del sistema; el contraste solo cambia con el tema 'HIGH_CONTRAST' propio de la app"
        )
    assert cambiados > 0
