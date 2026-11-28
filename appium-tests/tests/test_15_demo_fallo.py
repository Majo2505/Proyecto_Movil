import pytest

from pages.login_page import LoginPage

TEXTO_INCORRECTO = "Bienvenido de vuelta"


@pytest.mark.demo_fallo
@pytest.mark.usuario
def test_demo_fallo_login_con_un_texto_que_no_existe(driver):
    login = LoginPage(driver).wait_loaded()

    assert login.present_text(TEXTO_INCORRECTO), (
        f"fallo a proposito: se esperaba ver '{TEXTO_INCORRECTO}' en la pantalla de login, "
        "pero esa pantalla no tiene ese texto"
    )
