package com.rianda.tehkota.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id_user: Long = 0,
    val nama: String,
    val pin: String,
    val role: String, // "Kasir" or "Owner"
    val id_outlet: String
)
