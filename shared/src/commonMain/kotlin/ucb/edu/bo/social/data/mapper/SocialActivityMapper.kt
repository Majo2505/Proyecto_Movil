package ucb.edu.bo.social.data.mapper

import ucb.edu.bo.core.data.toCategory
import ucb.edu.bo.social.data.datasource.ActivityDocument
import ucb.edu.bo.social.data.entity.ActivityEntity
import ucb.edu.bo.social.domain.model.SocialActivity

fun ActivityEntity.toModel() = SocialActivity(
    id = id,
    title = title,
    description = description,
    place = place,
    minutes = minutes,
    people = people,
    category = category.toCategory(),
    joined = joined,
)

fun SocialActivity.toEntity(updatedAt: Long) = ActivityEntity(
    id = id,
    title = title,
    description = description,
    place = place,
    minutes = minutes,
    people = people,
    category = category.name,
    joined = joined,
    updatedAt = updatedAt,
)

fun ActivityEntity.toDocument() = ActivityDocument(
    id = id,
    title = title,
    description = description,
    place = place,
    minutes = minutes,
    people = people,
    category = category,
    updatedAt = updatedAt,
)

fun ActivityDocument.toEntity() = ActivityEntity(
    id = id,
    title = title,
    description = description,
    place = place,
    minutes = minutes,
    people = people,
    category = category,
    joined = false,
    updatedAt = updatedAt,
)
