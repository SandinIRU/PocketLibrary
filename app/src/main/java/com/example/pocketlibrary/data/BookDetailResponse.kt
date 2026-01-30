package com.example.pocketlibrary.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BookDetailResponse(
    @Json(name = "description") val description: Any? = null
)
