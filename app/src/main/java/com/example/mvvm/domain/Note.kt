package com.example.mvvm.domain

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
