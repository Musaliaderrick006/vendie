package com.musalia.vendie.models

data class Note(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String = "",
    val content: String = ""
)
