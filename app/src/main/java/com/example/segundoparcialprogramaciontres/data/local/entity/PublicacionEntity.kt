package com.example.segundoparcialprogramaciontres.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "publicaciones", indices = [Index("user_id")])
data class PublicacionEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: Int,
    @ColumnInfo(name = "user_id") val userId: Int,
    @ColumnInfo(name = "titulo") val titulo: String,
    @ColumnInfo(name = "contenido") val contenido: String
)
