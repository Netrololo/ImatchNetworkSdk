package com.example.network.client

import com.example.network.api.ImatchApiService
import com.example.network.models.*
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Краткое описание: Реализация сетевого клиента на базе Retrofit и OkHttp с централизованной обработкой ошибок.
 * Дата создания: 18-12-2026
 * Автор создания: Гусенков
 */
class RetrofitNetworkClient(
    baseUrl: String,
    apiKey: String = ""
) : ImatchNetworkClient {

    private val apiService: ImatchApiService

    init {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val builder = chain.request().newBuilder()
                    .addHeader("Content-Type", "application/json")
                if (apiKey.isNotEmpty()) {
                    builder.addHeader("apikey", apiKey)
                    builder.addHeader("Authorization", "Bearer $apiKey")
                }
                chain.proceed(builder.build())
            }
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        apiService = retrofit.create(ImatchApiService::class.java)
    }

    /**
     * Выполняет сетевой вызов и преобразует сетевые или HTTP-ошибки в NetworkResult.Error.
     */
    private suspend fun <T> executeSafe(call: suspend () -> T): NetworkResult<T> {
        return try {
            NetworkResult.Success(call())
        } catch (e: IOException) {
            NetworkResult.Error("Отсутствует соединение с сетью Интернет", isNetworkError = true)
        } catch (e: HttpException) {
            NetworkResult.Error("Ошибка сервера: код ${e.code()}", code = e.code())
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "Неизвестная ошибка сети")
        }
    }

    override suspend fun login(email: String, password: String) =
        executeSafe { apiService.login(AuthRequest(email, password)) }

    override suspend fun register(email: String, password: String) =
        executeSafe { apiService.register(AuthRequest(email, password)) }

    override suspend fun updateProfile(userId: String, name: String, avatarUrl: String?) =
        executeSafe { apiService.updateProfile(userId, UpdateProfileRequest(name, avatarUrl)) }

    override suspend fun getUserProfile(userId: String) =
        executeSafe { apiService.getUserProfile(userId) }

    override suspend fun logout() =
        executeSafe { apiService.logout() }

    override suspend fun createGame(title: String, category: String, date: String, time: String) =
        executeSafe { apiService.createGame(CreateGameRequest(title, category, date, time)) }

    override suspend fun getGamesList() =
        executeSafe { apiService.getGamesList() }

    override suspend fun getGameDetails(gameId: String) =
        executeSafe { apiService.getGameDetails(gameId) }

    override suspend fun joinGame(gameId: String, userId: String) =
        executeSafe { apiService.joinGame(gameId, JoinGameRequest(userId)) }

    override suspend fun getPlayerStats(userId: String) =
        executeSafe { apiService.getPlayerStats(userId) }

    override suspend fun saveGameResult(gameId: String, winnerId: String, score: Int) =
        executeSafe { apiService.saveGameResult(gameId, GameResultRequest(winnerId, score)) }
}
