import pytest

from pages.bottom_bar import BottomBar
from pages.profile_page import ProfilePage
from pages.schedule_page import SchedulePage


@pytest.mark.interfaz
def test_agregar_una_clase_hace_aparecer_la_fila(sesion_iniciada):
    BottomBar(sesion_iniciada).open("perfil")
    ProfilePage(sesion_iniciada).wait_loaded().open_schedule()
    horario = SchedulePage(sesion_iniciada).wait_loaded()
    materia = "Materia Appium"

    horario.add_class(materia, room="Aula 101", start="08:00", end="09:30")

    horario.wait_class(materia)
    horario.delete_class(materia)
    horario.wait_no_class(materia)
