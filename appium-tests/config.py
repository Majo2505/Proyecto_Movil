import os
import shutil
from pathlib import Path

UDID = os.getenv("UDID", "emulator-5554")
UDID_B = os.getenv("UDID_B")
SYSTEM_PORT_A = int(os.getenv("SYSTEM_PORT_A", "8200"))
SYSTEM_PORT_B = int(os.getenv("SYSTEM_PORT_B", "8201"))
APP_PACKAGE = os.getenv("APP_PACKAGE", "ucb.edu.bo.dev")
APP_ACTIVITY = os.getenv("APP_ACTIVITY", "ucb.edu.bo.MainActivity")
APPIUM_URL = os.getenv("APPIUM_URL", "http://127.0.0.1:4723")

EXPLICIT_WAIT = float(os.getenv("EXPLICIT_WAIT", "15"))
COMMAND_TIMEOUT = int(os.getenv("COMMAND_TIMEOUT", "120"))
ADB_TIMEOUT = int(os.getenv("ADB_TIMEOUT", "30"))

TEST_EMAIL = os.getenv("TEST_EMAIL", "estudiante@ucb.edu.bo")
TEST_EMAIL_B = os.getenv("TEST_EMAIL_B", "estudiante.b@ucb.edu.bo")

REPORTS_DIR = Path(os.getenv("REPORTS_DIR", str(Path(__file__).parent / "reports")))
SCREENSHOTS_DIR = REPORTS_DIR / "screenshots"
VIDEOS_DIR = REPORTS_DIR / "videos"
NETWORK_WAIT = float(os.getenv("NETWORK_WAIT", "45"))
DEMO_PAUSA = float(os.getenv("DEMO_PAUSA", "0"))


def adb_path():
    found = shutil.which("adb")
    if found:
        return found
    roots = [os.getenv("ANDROID_HOME"), os.getenv("ANDROID_SDK_ROOT")]
    local = os.getenv("LOCALAPPDATA")
    if local:
        roots.append(str(Path(local) / "Android" / "Sdk"))
    exe = "adb.exe" if os.name == "nt" else "adb"
    for root in roots:
        if root and (Path(root) / "platform-tools" / exe).exists():
            return str(Path(root) / "platform-tools" / exe)
    return "adb"


def __getattr__(name):
    if name == "TEST_PASSWORD":
        value = os.getenv("TEST_PASSWORD")
        if not value:
            raise RuntimeError(
                "Falta la variable de entorno TEST_PASSWORD: define la contraseña de las cuentas de prueba "
                "antes de correr las pruebas, por ejemplo $env:TEST_PASSWORD = '<contraseña>'"
            )
        return value
    raise AttributeError(f"module {__name__!r} has no attribute {name!r}")
