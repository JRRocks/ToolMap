package fr.toolmap.data.avalanche

import fr.toolmap.core.avalanche.KeyStatus
import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BraClientTest {
    private val server = MockWebServer()
    private val problems = mutableListOf<Problem>()
    private val before = Problems.sink

    @BeforeTest
    fun start() {
        server.start()
        Problems.sink = Problems.Sink { problems += it }
    }

    @AfterTest
    fun stop() {
        Problems.sink = before
        server.shutdown()
    }

    private fun client() = BraClient(OkHttpClient(), server.url("/public/DPBRA/v1/").toString().toHttpUrl())

    private fun check(
        code: Int,
        key: String = KEY,
    ): KeyStatus? {
        server.enqueue(MockResponse().setResponseCode(code).setBody("{}"))
        return runBlocking { client().checkKey(key) }
    }

    @Test
    fun `200, 401 and 403 are told apart`() {
        assertEquals(KeyStatus.VALID, check(200))
        assertEquals(KeyStatus.REFUSED, check(401))
        assertEquals(KeyStatus.NO_SUBSCRIPTION, check(403))
        assertTrue(problems.isEmpty())
    }

    @Test
    fun `the key goes in the apikey header, never in the address`() {
        check(200)
        val request = server.takeRequest()
        assertEquals("/public/DPBRA/v1/liste-massifs", request.path)
        assertEquals(KEY, request.getHeader("apikey"))
        assertFalse(request.requestUrl.toString().contains(KEY))
    }

    @Test
    fun `another answer says nothing about the key and is logged as expected`() {
        assertNull(check(500))
        assertNull(check(404))
        assertEquals(2, problems.size)
        assertTrue(problems.all { it.expected && it.where == "bera.key.check" })
    }

    @Test
    fun `no network gives no answer, logged as expected`() {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        assertNull(runBlocking { client().checkKey(KEY) })
        assertTrue(problems.single().expected)
    }

    @Test
    fun `a key that cannot be one is refused without calling`() {
        for (bad in listOf("", "clé avec espace", "abcé123", "abc\n123")) {
            assertEquals(KeyStatus.REFUSED, runBlocking { client().checkKey(bad) })
        }
        assertEquals(0, server.requestCount)
    }

    private companion object {
        /** A made-up key, of the shape of the real ones. */
        const val KEY = "eyJ0ZXN0IjoidG9vbG1hcCJ9.c2FtcGxlS2V5Rm9yVGVzdHM3ZjlhMTIz"
    }
}
