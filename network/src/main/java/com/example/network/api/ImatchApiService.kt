package com.example.network.api

import com.example.network.models.*
import retrofit2.http.*

/**
 * Краткое описание: Интерфейс Retrofit с описанием 11 сетевых запросов приложения.
 * Дата создания: 18-12-2026
 * Автор создания: Гусенков
 */
interface ImatchApiService {
    @POST("auth/login")
    suspend fun login(@Body request: AuthRequest): AuthResponse

    @POST("auth/register")
    suspend fun register(@Body request: AuthRequest): AuthResponse

    @PUT("users/{userId}")
    suspend fun updateProfile(
        @Path("userId") userId: String,
        @Body request: UpdateProfileRequest
    ): UserProfile

    @GET("users/{userId}")
    suspend fun getUserProfile(@Path("userId") userId: String): UserProfile

    @POST("auth/logout")
    suspend fun logout(): StatusResponse

    @POST("games")
    suspend fun createGame(@Body request: CreateGameRequest): GameItem

    @GET("games")
    suspend fun getGamesList(): List<GameItem>

    @GET("games/{gameId}")
    suspend fun getGameDetails(@Path("gameId") gameId: String): CombatDetails

    @POST("games/{gameId}/join")
    suspend fun joinGame(
        @Path("gameId") gameId: String,
        @Body request: JoinGameRequest
    ): StatusResponse

    @GET("users/{userId}/stats")
    suspend fun getPlayerStats(@Path("userId") userId: String): PlayerStats

    @POST("games/{gameId}/result")
    suspend fun saveGameResult(
        @Path("gameId") gameId: String,
        @Body request: GameResultRequest
    ): StatusResponse
}
