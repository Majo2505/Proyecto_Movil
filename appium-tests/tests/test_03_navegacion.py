import pytest

from pages.bottom_bar import BottomBar

PESTANAS = [
    ("inicio", "¿Cómo te sientes?"),
    ("sugerencias", "Sugerencias para tu descanso"),
    ("descubre", "Eventos en la Universidad"),
    ("social", "Mira qué están haciendo otros"),
    ("perfil", "Sesión iniciada"),
]


@pytest.mark.interfaz
def test_navegacion_por_las_cinco_pestanas(sesion_iniciada):
    barra = BottomBar(sesion_iniciada)
    barra.wait_selected("inicio")

    for pestana, titulo in PESTANAS:
        barra.open(pestana)
        barra.wait_selected(pestana)
        barra.visible_text(titulo)
