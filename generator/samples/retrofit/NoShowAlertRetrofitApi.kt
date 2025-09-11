package com.life360.android.noshowalert.data.remote.retrofit

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

internal interface NoShowAlertRetrofitApi {

    /**
     * https://app.swaggerhub.com/apis/Life360/scheduled-alerts/1.0.0#/publicEndpoint/createScheduledAlert
     */
    @POST("/v1/circles/{circleid}/scheduled/alerts")
    suspend fun createNoShowAlert(
        @Path("circleid") circleId: String,
        @Body body: NoShowAlertRequest
    ): Response<NoShowAlertResponse>

    /**
     * https://app.swaggerhub.com/apis/Life360/scheduled-alerts/1.0.0#/publicEndpoint/getUsersScheduledAlerts
     */
    @GET("/v1/circles/{circleid}/users/{userid}/scheduled/alerts")
    suspend fun getNoShowAlerts(
        @Path("circleid") circleId: String,
        @Path("userid") userId: String
    ): Response<NoShowAlertsResponse>

    /**
     * https://app.swaggerhub.com/apis/Life360/scheduled-alerts/1.0.0#/publicEndpoint/deleteScheduledAlert
     */
    @DELETE("/v1/circles/{circleid}/users/{userid}/scheduled/alerts/{alertid}")
    suspend fun deleteNoShowAlert(
        @Path("circleid") circleId: String,
        @Path("userid") userId: String,
        @Path("alertid") alertId: String
    ): Response<Unit>

    /**
     * https://app.swaggerhub.com/apis/Life360/scheduled-alerts/1.0.0#/publicEndpoint/updateScheduledAlert
     */
    @PATCH("/v1/circles/{circleid}/users/{userid}/scheduled/alerts/{alertid}")
    suspend fun updateNoShowAlert(
        @Path("circleid") circleId: String,
        @Path("userid") userId: String,
        @Path("alertid") alertId: String,
        @Body body: NoShowAlertRequest
    ): Response<NoShowAlertResponse>
}
