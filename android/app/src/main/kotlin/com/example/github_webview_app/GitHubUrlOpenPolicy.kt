package com.example.github_webview_app

import java.net.URI
import java.net.URISyntaxException

object GitHubUrlOpenPolicy {
    const val REJECTED_MESSAGE = "urls must be https://github.com URLs without userinfo or non-default port"

    data class OpenPlan(val toOpen: List<String>, val errorMessage: String?)

    private val malformedPercentEscape = Regex("%(?![0-9A-Fa-f]{2})")
    private val unsafeUriCharacter = Regex("[^A-Za-z0-9\\-._~!\\$&'()*+,;=:@/?#%]")

    fun planOpen(arguments: Any?): OpenPlan? {
        val urls: List<*> = when (arguments) {
            is List<*> -> arguments
            is String -> listOf(arguments)
            else -> return null
        }
        val allowed = urls.filterIsInstance<String>().filter { isAllowed(it) }
        val hasRejected = allowed.size != urls.size
        return OpenPlan(allowed, if (hasRejected) REJECTED_MESSAGE else null)
    }

    fun isAllowed(url: Any?): Boolean {
        if (url !is String) {
            return false
        }
        val uri = try {
            URI(percentEncodeForUri(url))
        } catch (e: URISyntaxException) {
            return false
        }
        return uri.scheme?.lowercase() == "https" &&
            uri.host?.lowercase() == "github.com" &&
            (uri.rawUserInfo ?: "").isEmpty() &&
            (uri.port == -1 || uri.port == 443)
    }

    private fun percentEncodeForUri(url: String): String {
        val withValidEscapes = malformedPercentEscape.replace(url, "%25")
        return unsafeUriCharacter.replace(withValidEscapes) { match ->
            match.value.toByteArray(Charsets.UTF_8).joinToString("") { "%%%02X".format(it.toInt() and 0xFF) }
        }
    }
}
