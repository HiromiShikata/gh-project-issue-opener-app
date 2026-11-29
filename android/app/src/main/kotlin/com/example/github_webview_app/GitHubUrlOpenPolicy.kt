package com.example.github_webview_app

import java.net.URI
import java.net.URISyntaxException

object GitHubUrlOpenPolicy {
    fun isAllowed(url: Any?): Boolean {
        if (url !is String) {
            return false
        }
        val uri = try {
            URI(url)
        } catch (e: URISyntaxException) {
            return false
        }
        return uri.scheme?.lowercase() == "https" &&
            uri.host?.lowercase() == "github.com" &&
            uri.rawUserInfo == null &&
            (uri.port == -1 || uri.port == 443)
    }
}
