package com.life360.android.noshowalert.data.remote.retrofit

import java.time.ZonedDateTime

internal data class NoShowAlertData(
    val type: String,
    val triggerCondition: String,
    val criticalAlert: Boolean,
    val runAt: ZonedDateTime,
    val placeId: String,
    val userId: String,
    val repeatRecipientTime: NoShowAlertRepeatData? = null
)

internal data class NoShowAlertRepeatData(
    val daily: List<Int> = emptyList()
)
