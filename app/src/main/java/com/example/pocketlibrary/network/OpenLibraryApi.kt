package com.example.pocketlibrary.network

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenLibraryApi {

    // 🔹 Search endpoint — Phase 1
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String
    ): SearchResponse

    // 🔹 Book details endpoint — Phase 3 / Phase 4
    // Example URL: https://openlibrary.org/works/OL82563W.json
    @GET("{workKey}.json")
    suspend fun getBookDetails(
        @Path("workKey") workKey: String
    ): BookDetailResponse
}
