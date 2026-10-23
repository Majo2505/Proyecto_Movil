package ucb.edu.bo.suggestions.data.mapper

import ucb.edu.bo.core.data.toCategory
import ucb.edu.bo.suggestions.data.datasource.SuggestionDocument
import ucb.edu.bo.suggestions.data.entity.SuggestionEntity
import ucb.edu.bo.suggestions.domain.model.Suggestion

fun SuggestionEntity.toModel() = Suggestion(
    id = id,
    title = title,
    description = description,
    place = place,
    minutes = minutes,
    category = category.toCategory(),
)

fun Suggestion.toEntity(updatedAt: Long) = SuggestionEntity(
    id = id,
    title = title,
    description = description,
    place = place,
    minutes = minutes,
    category = category.name,
    updatedAt = updatedAt,
)

fun SuggestionEntity.toDocument() = SuggestionDocument(
    id = id,
    title = title,
    description = description,
    place = place,
    minutes = minutes,
    category = category,
    updatedAt = updatedAt,
)

fun SuggestionDocument.toEntity() = SuggestionEntity(
    id = id,
    title = title,
    description = description,
    place = place,
    minutes = minutes,
    category = category,
    updatedAt = updatedAt,
)
