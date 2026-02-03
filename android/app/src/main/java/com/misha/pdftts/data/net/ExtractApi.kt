package com.misha.pdftts.data.net

import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ExtractApi {
  @Multipart
  @POST("/extract")
  suspend fun extract(@Part file: MultipartBody.Part): ExtractResponse
}
