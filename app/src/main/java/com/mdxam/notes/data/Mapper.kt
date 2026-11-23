package com.mdxam.notes.data

import com.mdxam.notes.domain.ContentItem
import com.mdxam.notes.domain.Note
import kotlinx.serialization.json.Json

fun Note.toDbModel(): NoteDbModel {
    val contentAsString = Json.encodeToString(content.toContentItemDbModel())
    return NoteDbModel(id, title, contentAsString, updatedAt, isPinned)
}

fun NoteDbModel.toEntity(): Note {
    val contentItemDbModel = Json.decodeFromString<List<ContentItemDbModel>>(content)
    return Note(id, title, contentItemDbModel.toContentItem(), updatedAt, isPinned)
}

fun List<ContentItem>.toContentItemDbModel(): List<ContentItemDbModel> {
    return this.map {contentItem ->
        when(contentItem){
            is ContentItem.Image -> {
                ContentItemDbModel.Image(url = contentItem.url)
            }
            is ContentItem.Text -> {
                ContentItemDbModel.Text(content = contentItem.content)
            }
        }
    }
}

fun List<ContentItemDbModel>.toContentItem(): List<ContentItem> {
    return this.map {contentItemDb ->
        when(contentItemDb){
            is ContentItemDbModel.Image -> {
                ContentItem.Image(url = contentItemDb.url)
            }
            is ContentItemDbModel.Text -> {
                ContentItem.Text(content = contentItemDb.content)
            }
        }
    }
}
