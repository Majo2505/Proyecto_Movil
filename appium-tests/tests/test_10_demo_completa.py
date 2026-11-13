import time

import pytest

import config
from pages.bottom_bar import TABS, BottomBar
from pages.login_page import LoginPage
from pages.profile_page import ProfilePage
from utils import media

PAUSA_PARA_VIDEO = 1.0


@pytest.fixture
def grabacion(driver):
    media.start_video(driver)
    yield
    media.save_video(driver, "demo_completa")


def capturar(driver, paso, nombre):
    media.save_screenshot(driver, f"demo_{paso:02d}_{nombre}")
    time.sleep(PAUSA_PARA_VIDEO)


@pytest.mark.demo
def test_demo_completa_login_pestanas_lectura_y_cierre_de_sesion(driver, grabacion):
    login = LoginPage(driver).wait_loaded()
    capturar(driver, 1, "login")

    login.login(config.TEST_EMAIL, config.TEST_PASSWORD)
    barra = BottomBar(driver).wait_loaded()

    paso = 2
    for pestana in TABS:
        barra.open(pestana)
        barra.wait_selected(pestana)
        capturar(driver, paso, f"pestana_{pestana}")
        paso += 1

    barra.open("descubre")
    barra.wait_selected("descubre")
    barra.tap_text("Ver detalles")
    barra.visible_text("Detalle del evento")
    capturar(driver, paso, "detalle_de_evento")
    driver.back()
    barra.visible_text("Eventos en la Universidad")
    paso += 1

    barra.open("perfil")
    perfil = ProfilePage(driver).wait_loaded()
    perfil.logout()
    LoginPage(driver).wait_loaded()
    capturar(driver, paso, "sesion_cerrada")
