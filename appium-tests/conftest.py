import subprocess

import pytest
from appium import webdriver
from appium.options.android import UiAutomator2Options

import config


def adb_shell(*args):
    try:
        subprocess.run(
            [config.adb_path(), "-s", config.UDID, "shell", *args],
            capture_output=True,
            check=False,
            timeout=config.ADB_TIMEOUT,
        )
    except subprocess.TimeoutExpired:
        pytest.fail(
            f"adb shell {' '.join(args)} no respondio en {config.ADB_TIMEOUT}s: reinicia el emulador {config.UDID}",
            pytrace=False,
        )


def clear_app_data(package):
    adb_shell("pm", "clear", package)
    adb_shell("pm", "grant", package, "android.permission.POST_NOTIFICATIONS")


def build_options(package, activity):
    options = UiAutomator2Options()
    options.platform_name = "Android"
    options.udid = config.UDID
    options.app_package = package
    options.app_activity = activity
    options.auto_grant_permissions = True
    options.no_reset = True
    options.force_app_launch = True
    options.app_wait_activity = "*"
    options.new_command_timeout = config.COMMAND_TIMEOUT
    return options


@pytest.hookimpl(tryfirst=True, hookwrapper=True)
def pytest_runtest_makereport(item, call):
    outcome = yield
    report = outcome.get_result()
    setattr(item, f"rep_{report.when}", report)


@pytest.fixture
def driver(request):
    clear_app_data(config.APP_PACKAGE)
    session = webdriver.Remote(
        config.APPIUM_URL,
        options=build_options(config.APP_PACKAGE, config.APP_ACTIVITY),
    )
    yield session
    failed = getattr(request.node, "rep_call", None) is not None and request.node.rep_call.failed
    if failed:
        config.SCREENSHOTS_DIR.mkdir(parents=True, exist_ok=True)
        session.get_screenshot_as_file(str(config.SCREENSHOTS_DIR / f"{request.node.name}.png"))
    session.quit()
