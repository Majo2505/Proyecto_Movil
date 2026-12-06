package ucb.edu.bo.places.presentation

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.places_seed_cafeteria
import proyecto.shared.generated.resources.places_seed_coffee
import proyecto.shared.generated.resources.places_seed_courtyard
import proyecto.shared.generated.resources.places_seed_gardens
import proyecto.shared.generated.resources.places_seed_library
import proyecto.shared.generated.resources.places_seed_nap
import proyecto.shared.generated.resources.places_seed_read
import proyecto.shared.generated.resources.places_seed_rest_room
import proyecto.shared.generated.resources.places_seed_study_room
import proyecto.shared.generated.resources.places_seed_study_session
import proyecto.shared.generated.resources.places_seed_walk
import ucb.edu.bo.places.domain.model.CampusPlace

private val placeTexts: Map<String, StringResource> = mapOf(
    "Tomar un café" to Res.string.places_seed_coffee,
    "Study Session" to Res.string.places_seed_study_session,
    "Caminata" to Res.string.places_seed_walk,
    "Siesta corta" to Res.string.places_seed_nap,
    "Leer en el patio" to Res.string.places_seed_read,
    "Cafetería" to Res.string.places_seed_cafeteria,
    "Biblioteca" to Res.string.places_seed_library,
    "Jardines" to Res.string.places_seed_gardens,
    "Sala de estudio" to Res.string.places_seed_study_room,
    "Sala de descanso" to Res.string.places_seed_rest_room,
    "Patio central" to Res.string.places_seed_courtyard,
)

internal fun placeTextResource(text: String): StringResource? = placeTexts[text]

@Composable
private fun localizedPlaceText(text: String): String = placeTextResource(text)?.let { stringResource(it) } ?: text

@Composable
fun CampusPlace.localized(): CampusPlace = copy(
    name = localizedPlaceText(name),
    place = localizedPlaceText(place),
)
