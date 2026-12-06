package ucb.edu.bo.discover.presentation

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.discover_event_chess_description
import proyecto.shared.generated.resources.discover_event_chess_time
import proyecto.shared.generated.resources.discover_event_chess_title
import proyecto.shared.generated.resources.discover_event_fair_description
import proyecto.shared.generated.resources.discover_event_fair_title
import proyecto.shared.generated.resources.discover_event_photo_description
import proyecto.shared.generated.resources.discover_event_photo_title
import proyecto.shared.generated.resources.discover_event_place_auditorium
import proyecto.shared.generated.resources.discover_event_place_courts
import proyecto.shared.generated.resources.discover_event_place_games_room
import proyecto.shared.generated.resources.discover_event_place_hall
import proyecto.shared.generated.resources.discover_event_place_lab
import proyecto.shared.generated.resources.discover_event_place_library
import proyecto.shared.generated.resources.discover_event_reading_description
import proyecto.shared.generated.resources.discover_event_reading_time
import proyecto.shared.generated.resources.discover_event_reading_title
import proyecto.shared.generated.resources.discover_event_robotics_description
import proyecto.shared.generated.resources.discover_event_robotics_time
import proyecto.shared.generated.resources.discover_event_robotics_title
import proyecto.shared.generated.resources.discover_event_talk_description
import proyecto.shared.generated.resources.discover_event_talk_time
import proyecto.shared.generated.resources.discover_event_talk_title
import proyecto.shared.generated.resources.discover_event_volleyball_description
import proyecto.shared.generated.resources.discover_event_volleyball_title
import ucb.edu.bo.discover.domain.model.UniversityEvent

private val eventTexts: Map<String, StringResource> = mapOf(
    "Exposición de fotografía" to Res.string.discover_event_photo_title,
    "Muestra de fotografías de estudiantes sobre la vida en el campus. Entrada libre." to Res.string.discover_event_photo_description,
    "Partido de voleibol UCB vs UPB" to Res.string.discover_event_volleyball_title,
    "Ven a alentar a la selección de la universidad en el clásico de voleibol." to Res.string.discover_event_volleyball_description,
    "Feria de emprendimientos" to Res.string.discover_event_fair_title,
    "Estudiantes presentan sus proyectos y emprendimientos. Habrá comida y premios." to Res.string.discover_event_fair_description,
    "Charla de innovación" to Res.string.discover_event_talk_title,
    "Profesionales de la industria cuentan cómo innovar desde la universidad." to Res.string.discover_event_talk_description,
    "Miércoles 10:00" to Res.string.discover_event_talk_time,
    "Torneo de ajedrez" to Res.string.discover_event_chess_title,
    "Torneo relámpago abierto a todos los niveles. Inscripción en la sala de juegos." to Res.string.discover_event_chess_description,
    "Jueves 15:00" to Res.string.discover_event_chess_time,
    "Club de lectura" to Res.string.discover_event_reading_title,
    "Cada semana comentamos un libro distinto. Trae tu almuerzo y tus ideas." to Res.string.discover_event_reading_description,
    "Martes 12:30" to Res.string.discover_event_reading_time,
    "Club de robótica" to Res.string.discover_event_robotics_title,
    "Construimos y programamos robots para competencias nacionales." to Res.string.discover_event_robotics_description,
    "Viernes 16:00" to Res.string.discover_event_robotics_time,
    "Hall de la Universidad" to Res.string.discover_event_place_hall,
    "Canchas Tapuraya 1" to Res.string.discover_event_place_courts,
    "Auditorio" to Res.string.discover_event_place_auditorium,
    "Sala de juegos" to Res.string.discover_event_place_games_room,
    "Biblioteca" to Res.string.discover_event_place_library,
    "Laboratorio 2" to Res.string.discover_event_place_lab,
)

internal fun eventTextResource(text: String): StringResource? = eventTexts[text]

@Composable
private fun localizedEventText(text: String): String = eventTextResource(text)?.let { stringResource(it) } ?: text

@Composable
fun UniversityEvent.localized(): UniversityEvent = copy(
    title = localizedEventText(title),
    time = localizedEventText(time),
    place = localizedEventText(place),
    description = localizedEventText(description),
)
