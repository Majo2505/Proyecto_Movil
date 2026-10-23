package ucb.edu.bo.discover.data.mapper

import ucb.edu.bo.core.data.toCategory
import ucb.edu.bo.discover.data.datasource.EventDocument
import ucb.edu.bo.discover.data.entity.EventEntity
import ucb.edu.bo.discover.domain.model.EventTab
import ucb.edu.bo.discover.domain.model.UniversityEvent

fun EventEntity.toModel() = UniversityEvent(
    id = id,
    title = title,
    time = time,
    place = place,
    category = category.toCategory(),
    tab = EventTab.entries.firstOrNull { it.name == tab } ?: EventTab.HOY,
)

fun UniversityEvent.toEntity(updatedAt: Long) = EventEntity(
    id = id,
    title = title,
    time = time,
    place = place,
    category = category.name,
    tab = tab.name,
    updatedAt = updatedAt,
)

fun EventEntity.toDocument() = EventDocument(
    id = id,
    title = title,
    time = time,
    place = place,
    category = category,
    tab = tab,
    updatedAt = updatedAt,
)

fun EventDocument.toEntity() = EventEntity(
    id = id,
    title = title,
    time = time,
    place = place,
    category = category,
    tab = tab,
    updatedAt = updatedAt,
)
