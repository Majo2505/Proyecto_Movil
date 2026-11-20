import subprocess
import time

import config


def shell(*args, timeout=None, udid=None):
    return subprocess.run(
        [config.adb_path(), "-s", udid or config.UDID, "shell", *args],
        capture_output=True,
        text=True,
        check=False,
        timeout=timeout or config.ADB_TIMEOUT,
    )


def set_network(enabled):
    state = "enable" if enabled else "disable"
    shell("svc", "wifi", state)
    shell("svc", "data", state)


def network_is_up():
    try:
        return shell("ping", "-c", "1", "-W", "2", "8.8.8.8", timeout=10).returncode == 0
    except subprocess.TimeoutExpired:
        return False


def wait_network(up, seconds=None):
    limit = time.monotonic() + (seconds or config.NETWORK_WAIT)
    while time.monotonic() < limit:
        if network_is_up() == up:
            return True
        time.sleep(2)
    return False


def reset_rotation():
    shell("settings", "put", "system", "user_rotation", "0")


def post_notification(tag, title, text):
    shell(f"cmd notification post -S bigtext -t '{title}' {tag} '{text}'")


def collapse_panel():
    shell("cmd", "statusbar", "collapse")


def night_mode():
    """Modo noche del sistema: 'yes', 'no' o 'auto' (lee `cmd uimode night`)."""
    salida = shell("cmd", "uimode", "night").stdout.strip().lower()
    return salida.split(":")[-1].strip() if salida else "no"


def set_night_mode(valor):
    shell("cmd", "uimode", "night", valor)


def font_scale():
    valor = shell("settings", "get", "system", "font_scale").stdout.strip()
    return valor if valor and valor != "null" else None


def set_font_scale(valor):
    if valor is None:
        shell("settings", "delete", "system", "font_scale")
    else:
        shell("settings", "put", "system", "font_scale", str(valor))


def high_text_contrast():
    valor = shell("settings", "get", "secure", "high_text_contrast_enabled").stdout.strip()
    return valor if valor and valor != "null" else None


def set_high_text_contrast(valor):
    if valor is None:
        shell("settings", "delete", "secure", "high_text_contrast_enabled")
    else:
        shell("settings", "put", "secure", "high_text_contrast_enabled", str(valor))
