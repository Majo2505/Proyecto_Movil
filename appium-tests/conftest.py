import base64
import os
import subprocess

import pytest
from appium import webdriver
from appium.options.android import UiAutomator2Options
from pytest_html import extras

import config
from pages.bottom_bar import BottomBar
from pages.login_page import LoginPage
from pages.profile_page import ProfilePage
from pages.social_page import SocialPage
from utils import adb


def adb_shell(*args):
    try:
        adb.shell(*args)
    except subprocess.TimeoutExpired:
        pytest.fail(
            f"adb shell {' '.join(args)} no respondio en {config.ADB_TIMEOUT}s: reinicia el emulador {config.UDID}",
            pytrace=False,
        )


def clear_app_data(package):
    adb_shell("cmd", "statusbar", "collapse")
    adb_shell("pm", "clear", package)
    adb_shell("pm", "grant", package, "android.permission.POST_NOTIFICATIONS")


def build_options(package, activity, udid=None, system_port=None):
    options = UiAutomator2Options()
    options.platform_name = "Android"
    options.udid = udid or config.UDID
    options.app_package = package
    options.app_activity = activity
    options.auto_grant_permissions = True
    options.no_reset = True
    options.force_app_launch = True
    options.app_wait_activity = "*"
    options.new_command_timeout = config.COMMAND_TIMEOUT
    if system_port:
        options.system_port = system_port
        options.uiautomator2_server_launch_timeout = 90000
        options.uiautomator2_server_install_timeout = 90000
        options.adb_exec_timeout = 90000
    return options


OPCIONALES = {
    "push": "RUN_PUSH",
    "images": "RUN_IMAGES",
    "dos_dispositivos": "RUN_DOS_DISPOSITIVOS",
    "demo_visual": "RUN_DEMO_VISUAL",
    "accesibilidad": "RUN_ACCESIBILIDAD",
}


def pytest_collection_modifyitems(config, items):
    selected = config.getoption("markexpr") or ""
    for marcador, variable in OPCIONALES.items():
        if marcador in selected or os.getenv(variable) == "1":
            continue
        skip = pytest.mark.skip(reason=f"prueba opcional: se corre con -m {marcador} o {variable}=1")
        for item in items:
            if marcador in item.keywords:
                item.add_marker(skip)


def pytest_html_report_title(report):
    report.title = "Pruebas Appium - BreakU"


@pytest.hookimpl(hookwrapper=True)
def pytest_runtest_makereport(item, call):
    outcome = yield
    report = outcome.get_result()
    if report.when not in ("setup", "call") or not report.failed:
        return
    session = item.funcargs.get("driver")
    if session is None:
        return
    png = session.get_screenshot_as_png()
    config.SCREENSHOTS_DIR.mkdir(parents=True, exist_ok=True)
    suffix = "_inicio" if report.when == "setup" else ""
    (config.SCREENSHOTS_DIR / f"{item.name}{suffix}.png").write_bytes(png)
    report.extras = getattr(report, "extras", []) + [extras.png(base64.b64encode(png).decode())]


def cerrar_sesion_si_hace_falta(session):
    try:
        barra = BottomBar(session)
        if barra.present("tab_perfil"):
            barra.open("perfil")
            ProfilePage(session).wait_loaded().logout()
            LoginPage(session).wait_loaded()
    except Exception:
        pass


@pytest.fixture
def driver():
    clear_app_data(config.APP_PACKAGE)
    session = webdriver.Remote(
        config.APPIUM_URL,
        options=build_options(config.APP_PACKAGE, config.APP_ACTIVITY),
    )
    yield session
    cerrar_sesion_si_hace_falta(session)
    session.quit()


@pytest.fixture
def sesion_iniciada(driver):
    LoginPage(driver).wait_loaded().login(config.TEST_EMAIL, config.TEST_PASSWORD)
    BottomBar(driver).wait_loaded()
    return driver


@pytest.fixture
def social(sesion_iniciada):
    BottomBar(sesion_iniciada).open("social")
    page = SocialPage(sesion_iniciada).wait_loaded()
    page.leave_all()
    yield page
    try:
        page.leave_all()
    except Exception:
        pass
