package com.example.github_webview_app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GitHubUrlOpenPolicyTest {
    @Test
    fun isAllowedTable() {
        val cases: List<Pair<Any?, Boolean>> = listOf(
            "https://github.com/o/r/issues/1" to true,
            "https://github.com/o/r/pull/2" to true,
            "https://GitHub.com:443/o/r" to true,
            "https://github.com:443/o/r/issues/3" to true,
            "https://github.com/o/r/issues/1?q=a|b" to true,
            "https://github.com/o/r/{x}" to true,
            "https://github.com/o/r/[x]" to true,
            "https://github.com/o/r/a b" to true,
            "https://github.com/o/r/100%" to true,
            "https://github.com/o/r/%41" to true,
            "http://github.com/o/r/issues/1" to false,
            "https://evil.example/o/r/issues/1" to false,
            "https://github.com.evil.example/" to false,
            "https://api.github.com/" to false,
            "https://github.com@evil.example/" to false,
            "https://user@github.com/o/r" to false,
            "https://@github.com/o/r" to true,
            "https://github.com:8443/o/r" to false,
            "javascript:alert(1)" to false,
            "file:///etc/passwd" to false,
            "not a url" to false,
            "" to false,
            null to false,
            42 to false
        )
        for ((input, expected) in cases) {
            assertEquals("input=$input", expected, GitHubUrlOpenPolicy.isAllowed(input))
        }
    }

    @Test
    fun planOpenForNonStringNonListArgumentsIsNull() {
        assertNull(GitHubUrlOpenPolicy.planOpen(null))
        assertNull(GitHubUrlOpenPolicy.planOpen(42))
    }

    @Test
    fun planOpenAcceptsSingleStringAsOneEntry() {
        val accepted = GitHubUrlOpenPolicy.planOpen("https://github.com/o/r/issues/1")!!
        assertEquals(listOf("https://github.com/o/r/issues/1"), accepted.toOpen)
        assertNull(accepted.errorMessage)

        val rejected = GitHubUrlOpenPolicy.planOpen("http://github.com/o/r/issues/1")!!
        assertEquals(emptyList<String>(), rejected.toOpen)
        assertEquals(GitHubUrlOpenPolicy.REJECTED_MESSAGE, rejected.errorMessage)
    }

    @Test
    fun planOpenOpensAcceptedAndReportsRejectedEntries() {
        val plan = GitHubUrlOpenPolicy.planOpen(
            listOf("https://github.com/o/r/issues/1", "http://github.com/o/r/issues/2", 7, "https://github.com/o/r/pull/3")
        )!!
        assertEquals(listOf("https://github.com/o/r/issues/1", "https://github.com/o/r/pull/3"), plan.toOpen)
        assertEquals(GitHubUrlOpenPolicy.REJECTED_MESSAGE, plan.errorMessage)
    }

    @Test
    fun planOpenWithAllAcceptedAndEmptyListHasNoError() {
        val accepted = GitHubUrlOpenPolicy.planOpen(listOf("https://github.com/o/r/issues/1"))!!
        assertEquals(listOf("https://github.com/o/r/issues/1"), accepted.toOpen)
        assertNull(accepted.errorMessage)

        val empty = GitHubUrlOpenPolicy.planOpen(emptyList<Any?>())!!
        assertEquals(emptyList<String>(), empty.toOpen)
        assertNull(empty.errorMessage)
    }
}
