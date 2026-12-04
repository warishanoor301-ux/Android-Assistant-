package com.worldrecipes.box.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

/** Wikipedia REST: real dish photo + short description. */
interface WikiApi {
    @GET("page/summary/{title}")
    suspend fun summary(@Path("title") title: String): WikiSummary
}

data class WikiImage(val source: String?, val width: Int?, val height: Int?)

data class WikiSummary(
    val title: String?,
    val extract: String?,
    val thumbnail: WikiImage?,
    val originalimage: WikiImage?
)

/** TheMealDB: real recipes (ingredients + instructions) when the dish exists there. */
interface MealDbApi {
    @GET("search.php")
    suspend fun search(@Query("s") name: String): MealResponse
}

object Network {
    /** Wikimedia asks every app to send an identifying User-Agent. */
    private const val USER_AGENT =
        "WorldRecipesBox/2.0 (Android recipe app; https://github.com/warishanoor301-ux)"

    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("User-Agent", USER_AGENT)
                        .build()
                )
            }
            .build()
    }

    val wiki: WikiApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://en.wikipedia.org/api/rest_v1/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WikiApi::class.java)
    }

    val mealDb: MealDbApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://www.themealdb.com/api/json/v1/1/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MealDbApi::class.java)
    }

    fun flagUrl(iso: String, width: Int = 160) = "https://flagcdn.com/w$width/${iso.lowercase()}.png"
}
