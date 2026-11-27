package com.example.MyNotes.domain

/**
 * Domain model untuk Catatan (Note)
 * Sesuai dengan UML Diagram:
 * - id: int
 * - title: String
 * - content: String
 * + Note(id: int, title: String, content: String)
 * + getId(): int
 * + getTitle(): String
 * + getContent(): String
 */
data class Note(
    val id: Int = 0,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun getId(): Int = id
    fun getTitle(): String = title
    fun getContent(): String = content
}
