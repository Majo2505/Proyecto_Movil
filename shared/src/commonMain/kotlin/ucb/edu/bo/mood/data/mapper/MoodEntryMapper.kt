package ucb.edu.bo.mood.data.mapper

import ucb.edu.bo.mood.data.datasource.MoodEntryDocument
import ucb.edu.bo.mood.data.entity.MoodEntryEntity
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.mood.domain.model.MoodEntry

fun MoodEntryEntity.toModel(): MoodEntry? =
    Mood.entries.firstOrNull { it.name == mood }?.let { MoodEntry(id = id, mood = it, timestamp = timestamp) }

fun MoodEntry.toEntity(userId: String) = MoodEntryEntity(
    id = id,
    userId = userId,
    mood = mood.name,
    timestamp = timestamp,
    updatedAt = timestamp,
)

fun MoodEntryEntity.toDocument() = MoodEntryDocument(
    id = id,
    userId = userId,
    mood = mood,
    timestamp = timestamp,
    updatedAt = updatedAt,
)

fun MoodEntryDocument.toEntity() = MoodEntryEntity(
    id = id,
    userId = userId,
    mood = mood,
    timestamp = timestamp,
    updatedAt = updatedAt,
)
