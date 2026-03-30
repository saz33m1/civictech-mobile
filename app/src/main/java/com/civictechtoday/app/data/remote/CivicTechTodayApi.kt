package com.civictechtoday.app.data.remote

import com.civictechtoday.app.domain.model.ContentItem
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit API interface for the CivicTechToday backend.
 */
interface CivicTechTodayApi {

    @GET("api/v1/{flavor}/feed")
    suspend fun getFeed(
        @Path("flavor") flavor: String,
        @Query("limit") limit: Int = 50
    ): List<ContentItem>

}
