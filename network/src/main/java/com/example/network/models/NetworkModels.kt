package com.example.network.models

/**
 * Краткое описание: Модели запросов и ответов REST API для сетевой библиотеки.
 * Дата создания: 18-12-2026
 * Автор создания: Гусенков
 */
data class AuthRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val user: UserProfile
)

data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String? = null
)

data class UpdateProfileRequest(
    val name: String,
    val avatarUrl: String? = null
)

data class CreateGameRequest(
    val title: String,
    val category: String,
    val date: String,
    val time: String
)

data class GameItem(
    val id: String,
    val title: String,
    val category: String,
    val date: String,
    val time: String,
    val status: String
)

data class CombatDetails(
    val id: String,
    val title: String,
    val category: String,
    val creatorId: String,
    val opponentId: String?,
    val status: String
)

data class JoinGameRequest(
    val userId: String
)

data class PlayerStats(
    val weeklyEarnings: Int,
    val wonCircleGames: Int,
    val wonImageGames: Int,
    val scheduledGames: Int
)

data class GameResultRequest(
    val winnerId: String,
    val score: Int
)

data class StatusResponse(
    val success: Boolean,
    val message: String = "OK"
)
