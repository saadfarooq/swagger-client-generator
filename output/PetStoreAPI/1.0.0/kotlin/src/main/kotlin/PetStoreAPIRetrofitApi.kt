package com.life360.api.petstoreapi

import CreatePetRequest
import Pet
import PetListResponse
import kotlin.String
import kotlin.Unit
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

internal interface PetStoreAPIRetrofitApi {
  /**
   * Get all pets
   */
  @GET("/pets")
  public suspend fun getAllPets(): Response<PetListResponse>

  /**
   * Create a new pet
   */
  @POST("/pets")
  public suspend fun createPet(@Body body: CreatePetRequest): Response<Pet>

  /**
   * Get a specific pet
   */
  @GET("/pets/{petId}")
  public suspend fun getPet(@Path("petId") PetId: String): Response<Pet>

  /**
   * Delete a pet
   */
  @DELETE("/pets/{petId}")
  public suspend fun deletePet(@Path("petId") PetId: String): Response<Unit>
}
