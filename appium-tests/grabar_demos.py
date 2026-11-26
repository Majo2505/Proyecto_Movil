"""Graba los videos de demo: corre cada segmento con grabacion de pantalla y guarda .mp4 y .txt.

Uso (desde appium-tests):  python grabar_demos.py [06 07 ...]  (sin argumentos graba todos)
Necesita: emulador encendido, celular desbloqueado y servidor Appium en marcha.
"""
import os
import struct
import subprocess
import sys
import urllib.request
from pathlib import Path

import config

RAIZ = Path(__file__).parent
VIDEOS = config.VIDEOS_DIR
UDID_B = os.getenv("UDID_B", "mfobu8cercnvhifa")

# nombre(s) de video, argumentos de pytest, entorno extra, ?se espera que pytest falle?
SEGMENTOS = [
    ("01_login", ["tests/test_01_login_usuario.py", "-k", "correo_vacio or clave_corta"], {}, False),
    ("02_demo_completa", ["tests/test_10_demo_completa.py"], {}, False),
    # 03_demo_fallo (prueba que falla a proposito) ya no se graba para el demo; el test sigue en el repo
    (
        "04_dos_dispositivos_emulador,05_dos_dispositivos_celular",
        ["-m", "dos_dispositivos"],
        {"UDID_B": UDID_B, "DEMO_PAUSA": "4"},
        False,
    ),
    ("06_gestos", ["tests/test_07_gestos.py", "tests/test_13_gestos_avanzados.py"], {}, False),
    ("07_dispositivo", ["tests/test_08_dispositivo.py"], {}, False),
    ("08_sin_internet", ["tests/test_09_offline.py"], {}, False),
    ("09_permisos", ["tests/test_12_permisos.py"], {}, False),
    ("11_sin_internet_visible", ["tests/test_17_demo_visual.py", "-m", "demo_visual", "-k", "sin_internet"], {}, False),
    ("12_girar_visible", ["tests/test_17_demo_visual.py", "-m", "demo_visual", "-k", "girar"], {}, False),
    # version con pausas de test_18_accesibilidad.py (mismas fixtures y ajustes)
    ("13_accesibilidad", ["tests/test_20_demo_accesibilidad.py", "-m", "demo_visual"], {}, False),
    # esta prueba guarda su propio video (14_grabacion_pantalla.mp4) con start/stop_recording_screen
    ("14_grabacion_pantalla", ["tests/test_19_demo_grabacion.py", "-m", "demo_visual"], {}, False),
    ("10_imagenes", ["tests/test_14_imagenes.py", "-m", "images"], {}, False),
]


def restaurar_emulador():
    """Deja el emulador limpio: letra 1.0, modo noche no, alto contraste sin definir, wifi y datos encendidos, vertical."""
    from utils import adb

    for accion in (
        lambda: adb.collapse_panel(),
        lambda: adb.set_font_scale(1.0),
        lambda: adb.set_night_mode("no"),
        lambda: adb.set_high_text_contrast(None),
        lambda: adb.set_network(True),
        lambda: adb.reset_rotation(),
    ):
        try:
            accion()
        except Exception as e:
            print(f"[grabar_demos] no se pudo restaurar un ajuste del emulador: {e}")


def adb_estados():
    salida = subprocess.run(["adb", "devices"], capture_output=True, text=True).stdout
    return {l.split()[0]: l.split()[1] for l in salida.splitlines()[1:] if len(l.split()) == 2}


def revisar_requisitos(necesita_celular=True):
    faltan = []
    estados = adb_estados()
    for nombre, udid in (("emulador", config.UDID), ("celular", UDID_B)):
        if nombre == "celular" and not necesita_celular:
            continue
        if estados.get(udid) != "device":
            faltan.append(f"{nombre} {udid}: {estados.get(udid, 'no aparece en adb devices')}")
    try:
        urllib.request.urlopen(f"{config.APPIUM_URL}/status", timeout=5)
    except Exception:
        faltan.append(f"servidor Appium no responde en {config.APPIUM_URL}")
    return faltan


def duracion(ruta):
    """Duracion en segundos leyendo la caja mvhd del mp4 (sin ffmpeg)."""
    datos = Path(ruta).read_bytes()
    i = datos.find(b"mvhd")
    if i < 0:
        return None
    version = datos[i + 4]
    if version == 1:
        escala, dur = struct.unpack(">IQ", datos[i + 24:i + 36])
    else:
        escala, dur = struct.unpack(">II", datos[i + 16:i + 24])
    return dur / escala if escala else None


def correr(nombres, args, extra_env, nombre_txt):
    env = dict(os.environ, GRABAR_NOMBRES=nombres, PYTHONIOENCODING="utf-8", PYTHONUTF8="1", **extra_env)
    cmd = [sys.executable, "-m", "pytest", *args, "-p", "grabar_plugin", "-o", "addopts=-v", "-rA"]
    txt = VIDEOS / f"{nombre_txt}.txt"
    with open(txt, "w", encoding="utf-8") as f:
        f.write("$ " + " ".join(cmd[1:]) + "\n\n")
        f.flush()
        try:
            proc = subprocess.run(cmd, cwd=RAIZ, env=env, stdout=f, stderr=subprocess.STDOUT, timeout=1200)
            return proc.returncode
        except subprocess.TimeoutExpired:
            f.write("\n[grabar_demos] tiempo agotado (20 min)\n")
            return -1


def main():
    VIDEOS.mkdir(parents=True, exist_ok=True)
    # el celular solo hace falta para el segmento 04/05 (o si se graba todo)
    filtro = sys.argv[1:]
    faltan = revisar_requisitos(not filtro or "04" in filtro)
    if faltan:
        print("Falta algo antes de empezar:\n - " + "\n - ".join(faltan))
        return 2

    restaurar_emulador()
    try:
        return grabar_todo(filtro)
    finally:
        restaurar_emulador()


def grabar_todo(filtro):
    resultados = []
    # python grabar_demos.py 06 07  -> solo los segmentos cuyo numero se indica
    for nombres, args, extra, esperado_fallo in SEGMENTOS:
        if filtro and nombres[:2] not in filtro:
            continue
        lista = nombres.split(",")
        base = lista[0]
        for viejo in VIDEOS.glob(f"{base}*"):
            viejo.unlink()
        for otro in lista[1:]:
            for viejo in VIDEOS.glob(f"{otro}*"):
                viejo.unlink()
        (VIDEOS / "demo_completa.mp4").unlink(missing_ok=True)  # evita renombrar un video viejo
        print(f"\n=== {base}:{' '.join(args)}", flush=True)
        codigo = correr(nombres, args, extra, base)
        if base == "02_demo_completa":
            # esta prueba ya graba su propio video (demo_completa.mp4); se renombra
            propio = VIDEOS / "demo_completa.mp4"
            if propio.exists():
                propio.replace(VIDEOS / "02_demo_completa.mp4")
        salida = (VIDEOS / f"{base}.txt").read_text(encoding="utf-8", errors="replace")
        if " passed" not in salida and " skipped" in salida:
            # la prueba se salto (por ejemplo, el servidor no tiene el plugin images): no hay nada que mostrar
            for v in VIDEOS.glob(f"{base}*.mp4"):
                v.unlink()
            resultados.append((base + ".mp4", None, None, codigo, True))
            continue
        for n in lista:
            videos = sorted(VIDEOS.glob(f"{n}*.mp4"))
            esperado_ok = codigo == (1 if esperado_fallo else 0)
            if videos:
                for v in videos:
                    d = duracion(v)
                    resultados.append((v.name, True, d, codigo, esperado_ok))
            else:
                resultados.append((n + ".mp4", False, None, codigo, esperado_ok))

    print("\n===== RESUMEN =====")
    for nombre, ok, d, codigo, esperado_ok in resultados:
        if ok is None:
            print(f"{nombre:50s} {'SALTADO':16s} la prueba se salto (mira el .txt)")
            continue
        estado = f"GRABADO {d:.0f}s" if ok and d else ("GRABADO" if ok else "NO GRABADO")
        print(f"{nombre:50s} {estado:16s} pytest={codigo} {'(resultado esperado)' if esperado_ok else '(revisar .txt)'}")
    print(f"\nCarpeta: {VIDEOS}")
    return 0 if all(r[1] is not False for r in resultados) else 1


if __name__ == "__main__":
    sys.exit(main())
