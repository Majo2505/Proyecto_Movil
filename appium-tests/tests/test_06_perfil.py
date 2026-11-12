import pytest

from pages.bottom_bar import BottomBar
from pages.login_page import LoginPage
from pages.profile_page import ProfilePage

BRILLO_FONDO_CLARO = 200
BRILLO_FONDO_OSCURO = 60


@pytest.mark.interfaz
def test_tema_oscuro_selecciona_el_radio_y_oscurece_el_fondo(sesion_iniciada):
    BottomBar(sesion_iniciada).open("perfil")
    perfil = ProfilePage(sesion_iniciada).wait_loaded()

    perfil.select_theme("light")
    perfil.wait_theme_selected("light")
    perfil.wait_background_lighter_than(BRILLO_FONDO_CLARO)

    perfil.select_theme("dark")
    perfil.wait_theme_selected("dark")
    perfil.wait_background_darker_than(BRILLO_FONDO_OSCURO)


@pytest.mark.usuario
def test_cerrar_sesion_vuelve_al_login(sesion_iniciada):
    BottomBar(sesion_iniciada).open("perfil")
    perfil = ProfilePage(sesion_iniciada).wait_loaded()

    perfil.logout()

    login = LoginPage(sesion_iniciada).wait_loaded()
    assert not login.present("tab_inicio")
