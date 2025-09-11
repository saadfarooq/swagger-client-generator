package com.life360.android.noshowalert.data.remote.retrofit

internal data class NoShowAlertRequest(
    val recipientUserId: String,
    val recipientTimeZone: String,
    val alert: NoShowAlertData
)
