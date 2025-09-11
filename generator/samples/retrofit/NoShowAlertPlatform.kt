package com.life360.android.noshowalert.data.remote.retrofit

import androidx.annotation.VisibleForTesting
import com.google.gson.GsonBuilder
import com.life360.android.dagger360.InjectSingle
import com.life360.android.dagger360.ReleasableSingle
import com.life360.android.l360networkkit.Life360OkHttpBuilderFactory
import com.life360.android.l360networkkit.deserializers.localDateDeserializer
import com.life360.android.l360networkkit.typeadapters.ZonedDateTimeAdapter
import com.life360.android.noshowalert.BuildConfig
import java.time.LocalDate
import java.time.ZonedDateTime
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@ReleasableSingle
internal class NoShowAlertPlatform @VisibleForTesting internal constructor(
    life360OkHttpBuilderFactory: Life360OkHttpBuilderFactory,
    baseUrl: String
) {

    @InjectSingle
    internal constructor(
        life360OkHttpBuilderFactory: Life360OkHttpBuilderFactory,
    ) : this(life360OkHttpBuilderFactory, BuildConfig.NSA_SERVICE_BASE_URL)

    private val gson = GsonBuilder()
        .registerTypeAdapter(ZonedDateTime::class.java, ZonedDateTimeAdapter())
        .registerTypeAdapter(LocalDate::class.java, localDateDeserializer)
        .create()

    val noShowAlertRetrofitApi: NoShowAlertRetrofitApi by lazy {
        val okHttpClient = life360OkHttpBuilderFactory.createBuilder()
            .build()

        val retro = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

        retro.create(NoShowAlertRetrofitApi::class.java)
    }
}
