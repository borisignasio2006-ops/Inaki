package com.example.inaki.data.remote.ors

import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface OrsApi {
    @POST("openrouteservice/v2/isochrones/{profile}")
    suspend fun getIsochrones(
        @Path("profile") profile: String,
        @Body request: JsonObject
    ): Response<JsonObject>

    @POST("openpoiservice/v0/pois")
    suspend fun getPois(
        @Body request: JsonObject
    ): Response<PoiResponse>
}
