import pytest

import config
from pages.base_page import BasePage
from pages.login_page import LoginPage


@pytest.mark.usuario
def test_login_valido_llega_a_inicio(driver):
    login = LoginPage(driver).wait_loaded()

    login.login(config.TEST_EMAIL, config.TEST_PASSWORD)

    home = BasePage(driver)
    home.visible("tab_inicio")
    home.visible("tab_perfil")
    assert not home.present("login_submit")


@pytest.mark.usuario
def test_login_con_correo_mal_escrito_muestra_error(driver):
    login = LoginPage(driver).wait_loaded()

    login.login("correo-mal-escrito", config.TEST_PASSWORD)

    assert login.error_text() == "Correo inválido"
    assert login.present("login_submit")
    assert not login.present("tab_inicio")


@pytest.mark.usuario
def test_login_con_clave_corta_muestra_error(driver):
    login = LoginPage(driver).wait_loaded()

    login.login(config.TEST_EMAIL, "123")

    assert login.error_text() == "La contraseña debe tener al menos 6 caracteres"
    assert login.present("login_submit")
    assert not login.present("tab_inicio")
