import pytest

from pages.bottom_bar import BottomBar
from pages.suggestions_page import PRIMERA_TARJETA, ULTIMA_TARJETA, SuggestionsPage


def abrir_sugerencias(driver):
    BottomBar(driver).open("sugerencias")
    return SuggestionsPage(driver).wait_loaded()


def fling_hasta(pagina, direccion, condicion, mensaje):
    def intentar():
        pagina.fling(direccion)
        return condicion()

    pagina.until(intentar, mensaje, timeout=60)


@pytest.mark.interfaz
def test_fling_mobile_lleva_la_lista_de_sugerencias_al_final_y_de_vuelta(sesion_iniciada):
    sugerencias = abrir_sugerencias(sesion_iniciada)

    fling_hasta(
        sugerencias,
        "down",
        lambda: sugerencias.present_text(ULTIMA_TARJETA) and not sugerencias.present_text(PRIMERA_TARJETA),
        "el fling hacia abajo no llevo la lista al final",
    )

    fling_hasta(
        sugerencias,
        "up",
        lambda: sugerencias.present_text(PRIMERA_TARJETA),
        "el fling hacia arriba no devolvio la lista al inicio",
    )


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
