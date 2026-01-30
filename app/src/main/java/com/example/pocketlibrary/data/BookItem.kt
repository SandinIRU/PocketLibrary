package com.example.pocketlibrary.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

//  Enable Moshi code generation
@JsonClass(generateAdapter = true)
data class BookItem(
    @Json(name = "title") val title: String?,
    @Json(name = "author_name") val author: List<String>?,
    @Json(name = "first_publish_year") val year: Int?,
    @Json(name = "cover_i") val coverId: Int?
)
