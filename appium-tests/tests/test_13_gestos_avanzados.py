import pytest

from pages.bottom_bar import BottomBar
from pages.suggestions_page import PRIMERA_TARJETA, ULTIMA_TARJETA, SuggestionsPage


def abrir_sugerencias(driver):
    BottomBar(driver).open("sugerencias")
    return SuggestionsPage(driver).wait_loaded()


# Gesto "mobile:" (comando propio de UiAutomator2): una sola orden de alto nivel,
# el dispositivo calcula el movimiento. Solo funciona en Android. Aqui: un fling,
# un empujon rapido que deja la lista deslizandose por inercia.
@pytest.mark.interfaz
def test_fling_mobile_lleva_la_lista_de_sugerencias_al_final_y_de_vuelta(sesion_iniciada):
    sugerencias = abrir_sugerencias(sesion_iniciada)

    sugerencias.fling("down")
    sugerencias.until(
        lambda: sugerencias.present_text(ULTIMA_TARJETA) and not sugerencias.present_text(PRIMERA_TARJETA),
        "el fling hacia abajo no llevo la lista al final",
    )

    sugerencias.fling("up")
    sugerencias.until(
        lambda: sugerencias.present_text(PRIMERA_TARJETA),
        "el fling hacia arriba no devolvio la lista al inicio",
    )


# Gesto W3C Actions (estandar de WebDriver): se describe el dedo paso a paso
# (apoyar, mover por tramos con pausas, soltar). Sirve en Android e iOS y da
# control total de la trayectoria y el tiempo, pero hay que armarlo a mano.
@pytest.mark.interfaz
def test_arrastre_w3c_con_pausas_mueve_la_lista_de_sugerencias(sesion_iniciada):
    sugerencias = abrir_sugerencias(sesion_iniciada)

    for _ in range(2):
        sugerencias.drag("up")
    sugerencias.until(
        lambda: not sugerencias.present_text(PRIMERA_TARJETA),
        "el arrastre hacia arriba no desplazo la lista",
    )

    for _ in range(3):
        sugerencias.drag("down")
    sugerencias.visible_text(PRIMERA_TARJETA)
