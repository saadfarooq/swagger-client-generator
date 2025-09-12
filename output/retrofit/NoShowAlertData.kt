package com.life360.android.noshowalert.`data`.remote.retrofit

import NoShowAlertRepeatData
import java.time.ZonedDateTime
import kotlin.Boolean
import kotlin.String

internal data class NoShowAlertData(
  public val type: String,
  public val triggerCondition: String,
  public val criticalAlert: Boolean,
  public val runAt: ZonedDateTime,
  public val placeId: String,
  public val userId: String,
  public val repeatRecipientTime: NoShowAlertRepeatData? = null,
)
