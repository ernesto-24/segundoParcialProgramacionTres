package com.example.segundoparcialprogramaciontres.data.remote.api

import com.example.segundoparcialprogramaciontres.data.remote.dto.PostDto
import retrofit2.http.GET
import retrofit2.http.Query

interface JsonPlaceholderApi {

    @GET("posts")
    suspend fun getPostsByUser(@Query("userId") userId: Int): List<PostDto>
}
