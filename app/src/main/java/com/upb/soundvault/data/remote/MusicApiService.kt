package com.upb.soundvault.data.remote

import com.upb.soundvault.data.model.SearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface MusicApiService {
    @GET("search")
    suspend fun searchSongs(
        @Query("term") term: String,
        @Query("entity") entity: String = "song",
        @Query("limit") limit: Int = 30
    ): SearchResponse
}
