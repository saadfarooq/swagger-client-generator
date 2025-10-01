package com.life360.playground

import com.life360.api.scheduledalerts.ScheduledAlertsRetrofitApi
import com.life360.api.scheduledalerts.model.*
import kotlinx.coroutines.runBlocking
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

fun main() {
    println("Playground module for testing published API jars")
    println("=".repeat(50))

    // The API is now public and accessible!
    // To use it, create a Retrofit instance:
    //
     val retrofit = Retrofit.Builder()
         .baseUrl("https://api.life360.com/")
         .addConverterFactory(GsonConverterFactory.create())
         .build()

     val api = retrofit.create(ScheduledAlertsRetrofitApi::class.java)
     val response = runBlocking { api.getUsersScheduledAlerts("circleId", "userId") }
     println(response)

    println("\nAPI classes are now public and accessible!")
    println("Available models: Alert, AlertType, AlertTriggerCondition, etc.")
}
