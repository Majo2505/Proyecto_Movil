import time

import pytest

from pages.social_page import UNIDO, UNIRSE


@pytest.mark.interfaz
def test_unirse_cambia_a_unido_y_suma_un_participante(social):
    actividad = social.first_activity_id()
    social.ensure_not_joined(actividad)
    antes = social.stable_people(actividad)

    social.toggle(actividad)

    social.wait_button(actividad, UNIDO)
    social.wait_people(actividad, antes + 1)


@pytest.mark.interfaz
def test_desunirse_vuelve_a_unirse_y_restaura_el_contador(social):
    actividad = social.first_activity_id()
    social.ensure_not_joined(actividad)
    antes = social.stable_people(actividad)
    social.toggle(actividad)
    social.wait_button(actividad, UNIDO)
    social.wait_people(actividad, antes + 1)

    social.toggle(actividad)

    social.wait_button(actividad, UNIRSE)
    social.wait_people(actividad, antes)


@pytest.mark.usuario
@pytest.mark.datos_remotos
def test_crear_actividad_hace_aparecer_la_tarjeta(social):
    titulo = f"[Appium] Actividad {int(time.time())}"

    social.create_activity(titulo, place="Cancha Appium", minutes="30")

    social.reveal_text(titulo)
    actividad = social.activity_id_by_title(titulo)
    social.wait_button(actividad, UNIDO)
    social.toggle(actividad)
    social.wait_button(actividad, UNIRSE)
