import pytest

import config
from pages.base_page import BasePage
from pages.login_page import LoginPage

ERROR_CORREO = "Correo inválido"
ERROR_CLAVE = "La contraseña debe tener al menos 6 caracteres"
ERROR_CREDENCIALES = "Correo o contraseña incorrectos"


@pytest.mark.usuario
def test_login_valido_llega_a_inicio(driver):
    login = LoginPage(driver).wait_loaded()

    login.login(config.TEST_EMAIL, config.TEST_PASSWORD)

    home = BasePage(driver)
    home.visible("tab_inicio")
    home.visible("tab_perfil")
    assert not home.present("login_submit")


@pytest.mark.usuario
@pytest.mark.parametrize(
    "correo, clave, error",
    [
        ("correo-mal-escrito", config.TEST_PASSWORD, ERROR_CORREO),
        ("", config.TEST_PASSWORD, ERROR_CORREO),
        ("estudiante@", config.TEST_PASSWORD, ERROR_CORREO),
        ("   ", config.TEST_PASSWORD, ERROR_CORREO),
        (config.TEST_EMAIL, "123", ERROR_CLAVE),
        (config.TEST_EMAIL, "", ERROR_CLAVE),
        (config.TEST_EMAIL, "     ", ERROR_CLAVE),
    ],
    ids=[
        "correo_mal_escrito",
        "correo_vacio",
        "correo_sin_dominio",
        "correo_solo_espacios",
        "clave_corta",
        "clave_vacia",
        "clave_de_cinco_espacios",
    ],
)
def test_login_invalido_muestra_error_y_no_llega_a_inicio(driver, correo, clave, error):
    login = LoginPage(driver).wait_loaded()

    login.login(correo, clave)

    assert login.error_text() == error
    assert login.present("login_submit")
    assert not login.present("tab_inicio")


@pytest.mark.usuario
@pytest.mark.parametrize(
    "correo, clave",
    [
        (config.TEST_EMAIL, "clave-incorrecta"),
        (config.TEST_EMAIL, "      "),
        ("no.existe@ucb.edu.bo", config.TEST_PASSWORD),
    ],
    ids=["clave_incorrecta", "clave_de_seis_espacios", "correo_sin_cuenta"],
)
def test_login_con_credenciales_incorrectas_muestra_error_y_no_llega_a_inicio(driver, correo, clave):
    login = LoginPage(driver).wait_loaded()

    login.login(correo, clave)

    assert login.error_text() == ERROR_CREDENCIALES
    assert login.present("login_submit")
    assert not login.present("tab_inicio")


@pytest.mark.usuario
def test_login_con_espacios_alrededor_del_correo_llega_a_inicio(driver):
    login = LoginPage(driver).wait_loaded()

    login.login(f"  {config.TEST_EMAIL}  ", config.TEST_PASSWORD)

    home = BasePage(driver)
    home.visible("tab_inicio")
    assert not home.present("login_error")
