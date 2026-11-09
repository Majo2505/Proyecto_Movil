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
