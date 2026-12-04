package com.worldrecipes.box.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface MealDbApi {
    @GET("filter.php")
    suspend fun filterByArea(@Query("a") area: String): MealResponse

    @GET("filter.php")
    suspend fun filterByCategory(@Query("c") category: String): MealResponse

    @GET("lookup.php")
    suspend fun lookup(@Query("i") id: String): MealResponse

    @GET("random.php")
    suspend fun random(): MealResponse
}

object MealDbClient {
    val api: MealDbApi = Retrofit.Builder()
        .baseUrl("https://www.themealdb.com/api/json/v1/1/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(MealDbApi::class.java)
}
