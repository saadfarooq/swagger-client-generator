package com.life360.android.noshowalert.`data`.remote.retrofit

import NoShowAlertRequest
import NoShowAlertResponse
import NoShowAlertsResponse
import kotlin.String
import kotlin.Unit
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

internal interface NoShowAlertRetrofitApi {
  /**
   * Creates a new no-show alert
   */
  @POST("/v1/circles/{circleid}/scheduled/alerts")
  public suspend fun createNoShowAlert(@Path("circleid") circleId: String, @Body body: NoShowAlertRequest): Response<NoShowAlertResponse>

  /**
   * Gets all no-show alerts for a user
   */
  @GET("/v1/circles/{circleid}/users/{userid}/scheduled/alerts")
  public suspend fun getNoShowAlerts(@Path("circleid") circleId: String, @Path("userid") userId: String): Response<NoShowAlertsResponse>

  /**
   * Deletes a no-show alert
   */
  @DELETE("/v1/circles/{circleid}/users/{userid}/scheduled/alerts/{alertid}")
  public suspend fun deleteNoShowAlert(
    @Path("circleid") circleId: String,
    @Path("userid") userId: String,
    @Path("alertid") alertId: String,
  ): Response<Unit>
}
