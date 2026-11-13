import pytest

from pages.bottom_bar import BottomBar
from pages.suggestions_page import PRIMERA_TARJETA, ULTIMA_TARJETA, SuggestionsPage


@pytest.mark.interfaz
def test_scroll_en_sugerencias_oculta_la_primera_tarjeta_y_la_vuelve_a_mostrar(sesion_iniciada):
    BottomBar(sesion_iniciada).open("sugerencias")
    sugerencias = SuggestionsPage(sesion_iniciada).wait_loaded()

    sugerencias.scroll("down")
    sugerencias.scroll("down")
    sugerencias.until(
        lambda: not sugerencias.present_text(PRIMERA_TARJETA),
        "la primera tarjeta sigue visible despues del scroll",
    )

    for _ in range(3):
        sugerencias.scroll("up")
    sugerencias.visible_text(PRIMERA_TARJETA)


@pytest.mark.interfaz
def test_swipe_en_sugerencias_muestra_la_ultima_tarjeta_que_estaba_abajo(sesion_iniciada):
    BottomBar(sesion_iniciada).open("sugerencias")
    sugerencias = SuggestionsPage(sesion_iniciada).wait_loaded()
    assert not sugerencias.present_text(ULTIMA_TARJETA)

    for _ in range(3):
        sugerencias.swipe("up")

    sugerencias.visible_text(ULTIMA_TARJETA)


@pytest.mark.interfaz
def test_mantener_presionada_una_sugerencia_no_abre_el_temporizador(sesion_iniciada):
    barra = BottomBar(sesion_iniciada)
    barra.open("sugerencias")
    sugerencias = SuggestionsPage(sesion_iniciada).wait_loaded()

    sugerencias.long_click(sugerencias.visible_text(PRIMERA_TARJETA))

    sugerencias.visible_text(PRIMERA_TARJETA)
    assert not sugerencias.present_text("Tu descanso")
    barra.wait_selected("sugerencias")
