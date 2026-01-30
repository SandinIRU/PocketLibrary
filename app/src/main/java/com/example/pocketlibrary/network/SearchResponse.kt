package com.example.pocketlibrary.network

import com.example.pocketlibrary.data.BookItem
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

//  Enable Moshi code generation
@JsonClass(generateAdapter = true)
data class SearchResponse(
    @Json(name = "numFound") val numFound: Int?,
    @Json(name = "docs") val docs: List<BookItem>?
)
