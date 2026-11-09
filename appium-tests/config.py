import os
import shutil
from pathlib import Path

UDID = os.getenv("UDID", "emulator-5554")
APP_PACKAGE = os.getenv("APP_PACKAGE", "ucb.edu.bo.dev")
APP_ACTIVITY = os.getenv("APP_ACTIVITY", "ucb.edu.bo.MainActivity")
APPIUM_URL = os.getenv("APPIUM_URL", "http://127.0.0.1:4723")

EXPLICIT_WAIT = float(os.getenv("EXPLICIT_WAIT", "15"))
COMMAND_TIMEOUT = int(os.getenv("COMMAND_TIMEOUT", "120"))

TEST_EMAIL = os.getenv("TEST_EMAIL", "estudiante@ucb.edu.bo")
TEST_PASSWORD = os.getenv("TEST_PASSWORD", "prueba123")

REPORTS_DIR = Path(os.getenv("REPORTS_DIR", str(Path(__file__).parent / "reports")))
SCREENSHOTS_DIR = REPORTS_DIR / "screenshots"


def adb_path():
    found = shutil.which("adb")
    if found:
        return found
    sdk = os.getenv("ANDROID_HOME") or os.getenv("ANDROID_SDK_ROOT")
    if sdk:
        candidate = Path(sdk) / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb")
        if candidate.exists():
            return str(candidate)
    return "adb"
