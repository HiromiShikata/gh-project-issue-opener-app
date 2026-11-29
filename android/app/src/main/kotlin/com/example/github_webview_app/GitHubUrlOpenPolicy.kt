package com.example.github_webview_app

import java.net.URI
import java.net.URISyntaxException

object GitHubUrlOpenPolicy {
    data class Partition(val allowed: List<String>, val rejectedCount: Int)

    fun isAllowed(url: Any?): Boolean {
        if (url !is String) {
            return false
        }
        val uri = try {
            URI(encodeUnescapedBrowserCharacters(url))
        } catch (e: URISyntaxException) {
            return false
        }
        return uri.scheme?.lowercase() == "https" &&
            uri.host?.lowercase() == "github.com" &&
            uri.rawUserInfo == null &&
            (uri.port == -1 || uri.port == 443)
    }

    fun partition(urls: List<*>): Partition {
        val allowed = urls.filterIsInstance<String>().filter { isAllowed(it) }
        return Partition(allowed, urls.size - allowed.size)
    }

    private fun encodeUnescapedBrowserCharacters(url: String): String =
        url.replace("|", "%7C").replace("{", "%7B").replace("}", "%7D").replace("^", "%5E")
}
