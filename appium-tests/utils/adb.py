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
