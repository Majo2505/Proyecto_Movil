import pytest

from pages.login_page import LoginPage

CLAVE = "clave-secreta"


@pytest.mark.interfaz
def test_boton_ojo_muestra_y_oculta_la_clave(driver):
    login = LoginPage(driver).wait_loaded()
    login.enter_password(CLAVE)

    login.wait_password_masked(CLAVE)
    assert login.toggle_description() == "Mostrar contraseña"

    login.toggle_password()
    login.wait_password_shown(CLAVE)
    assert login.toggle_description() == "Ocultar contraseña"

    login.toggle_password()
    login.wait_password_masked(CLAVE)
    assert login.toggle_description() == "Mostrar contraseña"
