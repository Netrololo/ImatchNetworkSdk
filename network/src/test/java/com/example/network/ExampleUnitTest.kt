package com.example.network

import com.example.network.client.ImatchNetworkClient
import com.example.network.client.NetworkResult
import com.example.network.client.RetrofitNetworkClient
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Краткое описание: Модульные тесты на все 11 запросов сетевого клиента с использованием MockWebServer.
 * Дата создания: 18-12-2026
 * Автор создания: Гусенков
 */
class NetworkClientTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var networkClient: ImatchNetworkClient

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        networkClient = RetrofitNetworkClient(baseUrl = mockWebServer.url("/").toString())
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `1_testLogin_success`() = runTest {
        val json = """{"token":"jwt_123","user":{"id":"1","name":"Player","email":"test@mail.ru"}}"""
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkClient.login("test@mail.ru", "123456")
        val recordedRequest = mockWebServer.takeRequest()

        assertTrue(result is NetworkResult.Success)
        assertEquals("jwt_123", (result as NetworkResult.Success).data.token)
        assertEquals("/auth/login", recordedRequest.path)
    }

    @Test
    fun `2_testRegister_success`() = runTest {
        val json = """{"token":"jwt_new","user":{"id":"2","name":"NewUser","email":"new@mail.ru"}}"""
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkClient.register("new@mail.ru", "123456")
        val recordedRequest = mockWebServer.takeRequest()

        assertTrue(result is NetworkResult.Success)
        assertEquals("new@mail.ru", (result as NetworkResult.Success).data.user.email)
        assertEquals("/auth/register", recordedRequest.path)
    }

    @Test
    fun `3_testUpdateProfile_success`() = runTest {
        val json = """{"id":"123","name":"UpdatedName","email":"user@mail.ru","avatarUrl":"photo.png"}"""
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkClient.updateProfile("123", "UpdatedName", "photo.png")
        val recordedRequest = mockWebServer.takeRequest()

        assertTrue(result is NetworkResult.Success)
        assertEquals("UpdatedName", (result as NetworkResult.Success).data.name)
        assertEquals("/users/123", recordedRequest.path)
    }

    @Test
    fun `4_testGetUserProfile_success`() = runTest {
        val json = """{"id":"123","name":"Gamer","email":"gamer@mail.ru"}"""
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkClient.getUserProfile("123")
        val recordedRequest = mockWebServer.takeRequest()

        assertTrue(result is NetworkResult.Success)
        assertEquals("123", (result as NetworkResult.Success).data.id)
        assertEquals("/users/123", recordedRequest.path)
    }

    @Test
    fun `5_testLogout_success`() = runTest {
        val json = """{"success":true,"message":"Logged out"}"""
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkClient.logout()
        val recordedRequest = mockWebServer.takeRequest()

        assertTrue(result is NetworkResult.Success)
        assertTrue((result as NetworkResult.Success).data.success)
        assertEquals("/auth/logout", recordedRequest.path)
    }

    @Test
    fun `6_testCreateGame_success`() = runTest {
        val json = """{"id":"g1","title":"Battle","category":"Image","date":"18.12.2026","time":"18:00","status":"upcoming"}"""
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkClient.createGame("Battle", "Image", "18.12.2026", "18:00")
        val recordedRequest = mockWebServer.takeRequest()

        assertTrue(result is NetworkResult.Success)
        assertEquals("Battle", (result as NetworkResult.Success).data.title)
        assertEquals("/games", recordedRequest.path)
    }
    @Test
    fun `7_testGetGamesList_success`() = runTest {
        val json = """[{"id":"g1","title":"Match 1","category":"Circle","date":"18.12.2026","time":"19:00","status":"upcoming"}]"""
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkClient.getGamesList()
        val recordedRequest = mockWebServer.takeRequest()

        assertTrue(result is NetworkResult.Success)
        assertEquals(1, (result as NetworkResult.Success).data.size)
        assertEquals("/games", recordedRequest.path)
    }

    @Test
    fun `8_testGetGameDetails_success`() = runTest {
        val json = """{"id":"g1","title":"Match 1","category":"Image","creatorId":"u1","opponentId":null,"status":"upcoming"}"""
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkClient.getGameDetails("g1")
        val recordedRequest = mockWebServer.takeRequest()

        assertTrue(result is NetworkResult.Success)
        assertEquals("g1", (result as NetworkResult.Success).data.id)
        assertEquals("/games/g1", recordedRequest.path)
    }

    @Test
    fun `9_testJoinGame_success`() = runTest {
        val json = """{"success":true,"message":"Joined"}"""
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkClient.joinGame("g1", "u2")
        val recordedRequest = mockWebServer.takeRequest()

        assertTrue(result is NetworkResult.Success)
        assertTrue((result as NetworkResult.Success).data.success)
        assertEquals("/games/g1/join", recordedRequest.path)
    }

    @Test
    fun `10_testGetPlayerStats_success`() = runTest {
        val json = """{"weeklyEarnings":150,"wonCircleGames":1,"wonImageGames":2,"scheduledGames":3}"""
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkClient.getPlayerStats("u1")
        val recordedRequest = mockWebServer.takeRequest()

        assertTrue(result is NetworkResult.Success)
        assertEquals(150, (result as NetworkResult.Success).data.weeklyEarnings)
        assertEquals("/users/u1/stats", recordedRequest.path)
    }

    @Test
    fun `11_testSaveGameResult_success`() = runTest {
        val json = """{"success":true,"message":"Result saved"}"""
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkClient.saveGameResult("g1", "u1", 50)
        val recordedRequest = mockWebServer.takeRequest()

        assertTrue(result is NetworkResult.Success)
        assertTrue((result as NetworkResult.Success).data.success)
        assertEquals("/games/g1/result", recordedRequest.path)
    }

    @Test
    fun `12_testServerError500_returnsErrorResult`() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(500).setBody("Internal Server Error"))

        val result = networkClient.getGamesList()

        assertTrue(result is NetworkResult.Error)
        assertEquals(500, (result as NetworkResult.Error).code)
    }
}
