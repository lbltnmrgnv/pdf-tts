package com.misha.pdftts.data.net

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ExtractResponse(
  val bookTitle: String,
  val text: String,
  val chunks: List<String>,
)
