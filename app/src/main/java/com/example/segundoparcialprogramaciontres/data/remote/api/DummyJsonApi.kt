package com.example.segundoparcialprogramaciontres.data.remote.api

import com.example.segundoparcialprogramaciontres.data.remote.dto.CategoryDto
import com.example.segundoparcialprogramaciontres.data.remote.dto.ProductDto
import com.example.segundoparcialprogramaciontres.data.remote.dto.ProductsResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface DummyJsonApi {

    @GET("products")
    suspend fun getProducts(@Query("limit") limit: Int, @Query("skip") skip: Int): ProductsResponseDto

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Int): ProductDto

    @GET("products/search")
    suspend fun search(@Query("q") q: String): ProductsResponseDto

    @GET("products/categories")
    suspend fun getCategories(): List<CategoryDto>

    @GET("products/category/{slug}")
    suspend fun getByCategory(@Path("slug") slug: String): ProductsResponseDto
}
