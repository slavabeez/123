package ru.matule.network

import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.matule.network.api.PocketBaseMatuleApi
import ru.matule.network.core.InMemoryTokenStorage
import ru.matule.network.core.NetworkError
import ru.matule.network.core.NetworkResult
import ru.matule.network.model.CreateProjectRequest
import ru.matule.network.model.ImageUpload

class PocketBaseMatuleApiTest {

    private lateinit var server: MockWebServer
    private val tokens = InMemoryTokenStorage()
    private lateinit var api: PocketBaseMatuleApi

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        api = PocketBaseMatuleApi(server.url("/").toString(), tokens = tokens)
    }

    @After
    fun tearDown() = server.shutdown()

    @Test
    fun `sign in stores token and sends it with next requests`() = runTest {
        server.enqueue(MockResponse().setBody("""{"token":"abc","record":{"id":"u1","email":"a@b.ru"}}"""))
        server.enqueue(MockResponse().setBody("""{"id":"u1","email":"a@b.ru","firstname":"Иван"}"""))

        val auth = api.signIn("a@b.ru", "Secret1!")
        val profile = api.getProfile("u1")

        assertEquals("u1", (auth as NetworkResult.Success).data.record.id)
        assertEquals("abc", tokens.token)
        assertEquals("Иван", (profile as NetworkResult.Success).data.firstname)
        server.takeRequest()
        assertEquals("abc", server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun `validation error is mapped with field messages`() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(400)
                .setBody("""{"code":400,"message":"Failed to create record.","data":{"email":{"code":"validation_not_unique","message":"Value must be unique."}}}"""),
        )

        val result = api.signUp(
            ru.matule.network.model.SignUpRequest("a@b.ru", "p", "p", "И", "Ф", "О", "2000-01-01", "male"),
        )

        val error = (result as NetworkResult.Failure).error as NetworkError.Validation
        assertEquals("Value must be unique.", error.fields["email"])
    }

    @Test
    fun `unauthorized refresh clears token`() = runTest {
        tokens.token = "old"
        server.enqueue(MockResponse().setResponseCode(401).setBody("""{"code":401,"message":"The request requires valid record authorization token."}"""))

        val result = api.refreshSession()

        assertTrue((result as NetworkResult.Failure).error is NetworkError.Unauthorized)
        assertNull(tokens.token)
    }

    @Test
    fun `no connection is reported as NoConnection`() = runTest {
        server.shutdown()

        val result = api.getNews()

        assertEquals(NetworkError.NoConnection, (result as NetworkResult.Failure).error)
    }

    @Test
    fun `search escapes quotes and encodes filter`() = runTest {
        server.enqueue(MockResponse().setBody("""{"page":1,"items":[{"id":"p1","title":"Рубашка","price":300}]}"""))

        val result = api.search("ру'б")

        assertEquals(1, (result as NetworkResult.Success).data.size)
        val path = server.takeRequest().requestUrl!!
        assertEquals("title ~ 'ру\\'б'", path.queryParameter("filter"))
    }

    @Test
    fun `create project sends multipart with image`() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":"pr1","title":"Мой проект"}"""))

        api.createProject(
            "u1",
            CreateProjectRequest("Мой проект", "Вязание", "2026-01-01", "2026-02-01", "Себе", "example.com", "Мужчинам",
                ImageUpload("cover.jpg", "image/jpeg", byteArrayOf(1, 2, 3))),
        )

        val request = server.takeRequest()
        assertTrue(request.getHeader("Content-Type")!!.startsWith("multipart/form-data"))
        val body = request.body.readUtf8()
        assertTrue(body.contains("name=\"image\"; filename=\"cover.jpg\""))
        assertTrue(body.contains("name=\"date_start\""))
    }

    @Test
    fun `logout clears token`() = runTest {
        tokens.token = "abc"
        api.logout()
        assertNull(tokens.token)
    }
}
