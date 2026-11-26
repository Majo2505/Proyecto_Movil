"""Plugin de pytest que graba la pantalla durante cada prueba. Se carga con -p grabar_plugin.

No cambia ninguna prueba ni fixture: se engancha a la fase de ejecucion y toma los drivers
que la prueba ya tiene. Variables de entorno:
  GRABAR_NOMBRES  nombres base separados por coma (el primero para el driver, o A y B en dos dispositivos)
"""
import os
import time

import pytest

import config
from utils import media

_partes = {}


def _drivers(item):
    nombres = [n for n in os.getenv("GRABAR_NOMBRES", "").split(",") if n]
    if not nombres:
        return []
    if "grabacion" in item.funcargs:
        return []  # la prueba ya graba su propio video
    if "dos_dispositivos" in item.funcargs:
        a, b, _ = item.funcargs["dos_dispositivos"]
        pares = [(a.driver, nombres[0])]
        if len(nombres) > 1:
            pares.append((b.driver, nombres[1]))
        return pares
    if "driver" in item.funcargs:
        return [(item.funcargs["driver"], nombres[0])]
    return []


@pytest.hookimpl(hookwrapper=True)
def pytest_runtest_call(item):
    activos = []
    for drv, nombre in _drivers(item):
        try:
            media.start_video(drv)
            activos.append((drv, nombre))
        except Exception as e:
            print(f"[grabar] no se pudo iniciar la grabacion de {nombre}: {e}")
    time.sleep(1 if activos else 0)
    yield
    for drv, nombre in activos:
        _partes[nombre] = _partes.get(nombre, 0) + 1
        try:
            media.save_video(drv, f"{nombre}__tmp{_partes[nombre]}")
        except Exception as e:
            print(f"[grabar] no se pudo guardar el video de {nombre}: {e}")


def pytest_sessionfinish(session):
    # si hubo una sola parte queda con el nombre limpio; si hubo varias, _parte1, _parte2...
    for nombre, total in _partes.items():
        for i in range(1, total + 1):
            origen = config.VIDEOS_DIR / f"{nombre}__tmp{i}.mp4"
            if not origen.exists():
                continue
            destino = config.VIDEOS_DIR / (f"{nombre}.mp4" if total == 1 else f"{nombre}_parte{i}.mp4")
            origen.replace(destino)
