"""Versiones con pausas de las pruebas de accesibilidad (test_18), pensadas para el video de demo.

Usan las mismas fixtures que restauran el ajuste del sistema aunque falle la prueba.
Opcionales: se corren con -m demo_visual o RUN_DEMO_VISUAL=1.
"""
import time

import pytest

from pages.bottom_bar import BottomBar
from pages.login_page import LoginPage
from pages.profile_page import ProfilePage
from test_18_accesibilidad import (  # noqa: F401  (fixtures de test_18)
    BRILLO_FONDO_CLARO,
    BRILLO_FONDO_OSCURO,
    alto_contraste,
    letra,
    modo_noche,
)


@pytest.mark.demo
@pytest.mark.demo_visual
def test_demo_modo_oscuro_del_sistema(sesion_iniciada, modo_noche):
    BottomBar(sesion_iniciada).open("perfil")
    perfil = ProfilePage(sesion_iniciada).wait_loaded()
    perfil.select_theme("system")
    perfil.wait_theme_selected("system")

    modo_noche.set_night_mode("no")
    perfil.wait_background_lighter_than(BRILLO_FONDO_CLARO)
    time.sleep(3)
    modo_noche.set_night_mode("yes")
    perfil.wait_background_darker_than(BRILLO_FONDO_OSCURO)
    time.sleep(4)
    modo_noche.set_night_mode("no")
    perfil.wait_background_lighter_than(BRILLO_FONDO_CLARO)
    time.sleep(3)


@pytest.mark.demo
@pytest.mark.demo_visual
def test_demo_letra_grande(driver, letra):
    LoginPage(driver).wait_loaded()
    letra.set_font_scale(1.0)
    time.sleep(4)
    letra.set_font_scale(1.5)
    time.sleep(5)
    letra.set_font_scale(1.0)
    time.sleep(3)


@pytest.mark.demo
@pytest.mark.demo_visual
def test_demo_alto_contraste(driver, alto_contraste):
    LoginPage(driver).wait_loaded()
    alto_contraste.set_high_text_contrast(0)
    time.sleep(4)
    alto_contraste.set_high_text_contrast(1)
    time.sleep(5)
    alto_contraste.set_high_text_contrast(0)
    time.sleep(3)
