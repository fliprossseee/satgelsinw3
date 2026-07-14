package com.example.data.api

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Query

interface NetgsmService {
    @GET("sms/send/get")
    suspend fun sendSms(
        @Query("usercode") usercode: String,
        @Query("password") password: String,
        @Query("gsmno") gsmno: String,
        @Query("message") message: String,
        @Query("msgheader") msgheader: String,
        @Query("filter") filter: String = "0"
    ): ResponseBody
}
