package ucb.edu.bo.places.data.mapper

import ucb.edu.bo.core.data.toCategory
import ucb.edu.bo.places.data.datasource.PlaceDocument
import ucb.edu.bo.places.data.entity.PlaceEntity
import ucb.edu.bo.places.domain.model.CampusPlace

fun PlaceEntity.toModel() = CampusPlace(
    id = id,
    name = name,
    place = place,
    minutes = minutes,
    category = category.toCategory(),
)

fun CampusPlace.toEntity(updatedAt: Long) = PlaceEntity(
    id = id,
    name = name,
    place = place,
    minutes = minutes,
    category = category.name,
    updatedAt = updatedAt,
)

fun PlaceEntity.toDocument() = PlaceDocument(
    id = id,
    name = name,
    place = place,
    minutes = minutes,
    category = category,
    updatedAt = updatedAt,
)

fun PlaceDocument.toEntity() = PlaceEntity(
    id = id,
    name = name,
    place = place,
    minutes = minutes,
    category = category,
    updatedAt = updatedAt,
)
