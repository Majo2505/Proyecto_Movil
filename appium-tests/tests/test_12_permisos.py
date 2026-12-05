import pytest

import config
from pages.base_page import BasePage
from utils import adb

PERMISO = "android.permission.POST_NOTIFICATIONS"
APP_EN_PRIMER_PLANO = 4


def cambiar_permiso(driver, accion):
    driver.execute_script(
        "mobile: changePermissions",
        {"permissions": PERMISO, "appPackage": config.APP_PACKAGE, "action": accion},
    )


def permisos(driver, tipo):
    return driver.execute_script("mobile: getPermissions", {"type": tipo, "appPackage": config.APP_PACKAGE})


def proceso():
    return adb.shell("pidof", config.APP_PACKAGE).stdout.strip()


@pytest.fixture
def permiso_de_notificaciones(driver):
    yield driver
    cambiar_permiso(driver, "grant")


@pytest.mark.dispositivo
def test_revocar_y_conceder_el_permiso_de_notificaciones_se_refleja_en_el_sistema_y_en_la_app(
    permiso_de_notificaciones,
):
    driver = permiso_de_notificaciones
    pagina = BasePage(driver)
    assert PERMISO in permisos(driver, "granted")
    assert driver.query_app_state(config.APP_PACKAGE) == APP_EN_PRIMER_PLANO
    proceso_inicial = proceso()
    assert proceso_inicial

    cambiar_permiso(driver, "revoke")
    assert PERMISO not in permisos(driver, "granted")
    assert PERMISO in permisos(driver, "denied")
    pagina.until(
        lambda: proceso() != proceso_inicial and driver.query_app_state(config.APP_PACKAGE) != APP_EN_PRIMER_PLANO,
        "Android no cerro la app al revocar el permiso",
    )

    cambiar_permiso(driver, "grant")
    assert PERMISO in permisos(driver, "granted")
    assert PERMISO not in permisos(driver, "denied")
