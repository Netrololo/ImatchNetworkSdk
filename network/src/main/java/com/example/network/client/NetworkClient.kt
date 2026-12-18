package com.example.network.client

import com.example.network.models.*

/**
 * Краткое описание: Единая обертка результата сетевого запроса и типов ошибок (DRY).
 * Дата создания: 18-12-2026
 * Автор создания: Гусенков
 */
sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val message: String, val code: Int? = null, val isNetworkError: Boolean = false) : NetworkResult<Nothing>()
}

/**
 * Краткое описание: Абстрактный интерфейс сетевого клиента для обеспечения заменяемости (SOLID).
 * Дата создания: 18-12-2026
 * Автор создания: Гусенков
 */
interface ImatchNetworkClient {
    suspend fun login(email: String, password: String): NetworkResult<AuthResponse>
    suspend fun register(email: String, password: String): NetworkResult<AuthResponse>
    suspend fun updateProfile(userId: String, name: String, avatarUrl: String? = null): NetworkResult<UserProfile>
    suspend fun getUserProfile(userId: String): NetworkResult<UserProfile>
    suspend fun logout(): NetworkResult<StatusResponse>
    suspend fun createGame(title: String, category: String, date: String, time: String): NetworkResult<GameItem>
    suspend fun getGamesList(): NetworkResult<List<GameItem>>
    suspend fun getGameDetails(gameId: String): NetworkResult<CombatDetails>
    suspend fun joinGame(gameId: String, userId: String): NetworkResult<StatusResponse>
    suspend fun getPlayerStats(userId: String): NetworkResult<PlayerStats>
    suspend fun saveGameResult(gameId: String, winnerId: String, score: Int): NetworkResult<StatusResponse>
}
