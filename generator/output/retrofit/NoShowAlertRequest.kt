package com.life360.android.noshowalert.`data`.remote.retrofit

import NoShowAlertData
import kotlin.String

internal data class NoShowAlertRequest(
  public val recipientUserId: String,
  public val recipientTimeZone: String,
  public val alert: NoShowAlertData,
)
