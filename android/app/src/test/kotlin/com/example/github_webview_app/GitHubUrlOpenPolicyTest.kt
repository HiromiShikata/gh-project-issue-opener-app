package com.example.github_webview_app

import org.junit.Assert.assertEquals
import org.junit.Test

class GitHubUrlOpenPolicyTest {
    @Test
    fun isAllowedAcceptsOnlyHttpsGitHubUrlsWithoutUserInfoOrNonDefaultPort() {
        val cases: List<Pair<Any?, Boolean>> = listOf(
            "https://github.com/o/r/issues/1" to true,
            "https://github.com/o/r/pull/2" to true,
            "https://GitHub.com:443/o/r" to true,
            "https://github.com:443/o/r/issues/3" to true,
            "http://github.com/o/r/issues/1" to false,
            "https://evil.example/o/r/issues/1" to false,
            "https://github.com.evil.example/" to false,
            "https://api.github.com/" to false,
            "https://github.com@evil.example/" to false,
            "https://user@github.com/o/r" to false,
            "https://@github.com/o/r" to false,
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
}
