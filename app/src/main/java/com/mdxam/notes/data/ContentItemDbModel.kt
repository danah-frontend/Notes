package com.mdxam.notes.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
sealed interface ContentItemDbModel {
    @Serializable
    data class Text(
        @SerialName("content")
        val content : String
    ) : ContentItemDbModel
    @Serializable
    data class Image(
        @SerialName("url")
        val url : String
    ) : ContentItemDbModel
}