package com.life360.android.noshowalert.data.remote.retrofit

internal data class NoShowAlertResponse(
    val data: NoShowAlertResponseData
)

internal data class NoShowAlertsResponse(
    val data: NoShowAlertsItems
)

internal data class NoShowAlertsItems(
    val items: List<NoShowAlertResponseData>
)

internal data class NoShowAlertResponseData(
    val id: String,
    val recipientUserId: String,
    val recipientTimeZone: String,
    val alert: NoShowAlertData
)
