package com.example.segundoparcialprogramaciontres.data.remote.datasource

import com.example.segundoparcialprogramaciontres.data.remote.api.JsonPlaceholderApi
import com.example.segundoparcialprogramaciontres.data.remote.dto.PostDto

class PublicacionRemoteDataSource(private val api: JsonPlaceholderApi) {

    suspend fun obtenerPorUsuario(userId: Int): List<PostDto> = api.getPostsByUser(userId)
}
