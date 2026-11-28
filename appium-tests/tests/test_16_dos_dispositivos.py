import time

import pytest
from appium import webdriver

import config
from conftest import build_options, cerrar_sesion_si_hace_falta
from pages.bottom_bar import BottomBar
from pages.login_page import LoginPage
from pages.social_page import UNIDO, UNIRSE, SocialPage
from utils import adb, media


def preparar(udid, system_port, correo):
    adb.shell("cmd", "statusbar", "collapse", udid=udid)
    adb.shell("pm", "clear", config.APP_PACKAGE, udid=udid)
    adb.shell("pm", "grant", config.APP_PACKAGE, "android.permission.POST_NOTIFICATIONS", udid=udid)
    sesion = webdriver.Remote(
        config.APPIUM_URL,
        options=build_options(config.APP_PACKAGE, config.APP_ACTIVITY, udid=udid, system_port=system_port),
    )
    LoginPage(sesion).wait_loaded().login(correo, config.TEST_PASSWORD)
    BottomBar(sesion).wait_loaded().open("social")
    return SocialPage(sesion).wait_loaded()


@pytest.fixture
def dos_dispositivos():
    if not config.UDID_B:
        pytest.skip("falta UDID_B: define el UDID del segundo dispositivo, por ejemplo $env:UDID_B = '<UDID_DEL_SEGUNDO_DISPOSITIVO>'")
    paginas = []
    actividad = {}
    try:
        for udid, puerto, correo in (
            (config.UDID, config.SYSTEM_PORT_A, config.TEST_EMAIL),
            (config.UDID_B, config.SYSTEM_PORT_B, config.TEST_EMAIL_B),
        ):
            paginas.append(preparar(udid, puerto, correo))
        yield paginas[0], paginas[1], actividad
    finally:
        for nombre, pagina in zip(("A_emulador", "B_celular"), paginas):
            try:
                media.save_screenshot(pagina.driver, f"dos_dispositivos_{nombre}_final")
            except Exception:
                pass
        for pagina in paginas:
            id_actividad = actividad.get("id")
            if id_actividad:
                try:
                    if pagina.button_text(id_actividad) == UNIDO:
                        pagina.toggle(id_actividad)
                        pagina.wait_button(id_actividad, UNIRSE)
                except Exception:
                    pass
        for pagina in paginas:
            cerrar_sesion_si_hace_falta(pagina.driver)
            try:
                pagina.driver.quit()
            except Exception:
                pass


def mostrar(a, b, nombre_a, nombre_b):
    media.save_screenshot(a.driver, nombre_a)
    media.save_screenshot(b.driver, nombre_b)
    if config.DEMO_PAUSA > 0:
        time.sleep(config.DEMO_PAUSA)


@pytest.mark.dos_dispositivos
@pytest.mark.datos_remotos
@pytest.mark.interfaz
def test_unirse_en_un_dispositivo_se_ve_en_vivo_en_el_otro(dos_dispositivos):
    a, b, actividad = dos_dispositivos
    id_actividad = b.first_activity_id()
    actividad["id"] = id_actividad
    a.ensure_not_joined(id_actividad)
    inicial = b.stable_people(id_actividad)

    a.toggle(id_actividad)
    a.wait_button(id_actividad, UNIDO)

    b.wait_people(id_actividad, inicial + 1)
    assert b.people(id_actividad) == inicial + 1
    assert b.button_text(id_actividad) == UNIRSE
    mostrar(a, b, "dos_dispositivos_A_unido", "dos_dispositivos_B_contador_sube")

    a.toggle(id_actividad)
    a.wait_button(id_actividad, UNIRSE)

    b.wait_people(id_actividad, inicial)
    assert b.people(id_actividad) == inicial
    mostrar(a, b, "dos_dispositivos_A_salio", "dos_dispositivos_B_contador_baja")
