package com.afrikteck.perseebible.data

data class Translation(
    val id: Int,
    val code: String,
    val name: String,
    val shortName: String,
    val license: String,
)

data class Book(
    val id: Int,
    val code: String,
    val nameFr: String,
    val testament: String,
)

data class Verse(
    val id: Long,
    val translationId: Int,
    val bookId: Int,
    val chapter: Int,
    val verse: Int,
    val text: String,
)

data class SearchResult(
    val translationId: Int,
    val translationShort: String,
    val bookId: Int,
    val bookNameFr: String,
    val bookCode: String,
    val chapter: Int,
    val verse: Int,
    val text: String,
)

data class FavoriteVerse(
    val key: String,
    val translationId: Int,
    val translationShort: String,
    val bookId: Int,
    val bookNameFr: String,
    val chapter: Int,
    val verse: Int,
    val text: String,
)

data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val updatedAt: Long,
)
