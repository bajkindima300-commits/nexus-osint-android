package org.nexusosint.app

import java.net.Inet6Address
import java.net.InetAddress

object InputValidation {
    fun cleanDomain(input: String): String {
        val host = input.trim().removePrefix("https://").removePrefix("http://")
            .substringBefore('/').substringBefore('?').substringBefore('#').substringBefore(':').trimEnd('.')
        require(host.length in 3..253 && host.split('.').all { label ->
            label.isNotEmpty() && label.length <= 63 &&
                label.first().code < 128 && label.last().code < 128 &&
                label.all { it.code < 128 && (it.isLetterOrDigit() || it == '-') }
        } && host.contains('.')) { "Введите корректный домен" }
        return host.lowercase()
    }

    fun validateUsername(input: String): String {
        val value = input.trim()
        require(value.length in 2..40 && value.all {
            it.isLetterOrDigit() && it.code < 128 || it in "_.-"
        }) { "Недопустимый username" }
        return value
    }

    fun validateEmail(input: String): Pair<String, String> {
        val value = input.trim()
        require(value.length <= 254 && value.count { it == '@' } == 1) { "Введите корректный email" }
        val local = value.substringBefore('@')
        require(local.length in 1..64 && !local.startsWith('.') && !local.endsWith('.') &&
            !local.contains("..") && local.all { it.isLetterOrDigit() && it.code < 128 || it in "._+-" }) {
            "Введите корректный email"
        }
        return value to cleanDomain(value.substringAfter('@'))
    }

    fun validateIp(input: String): String {
        val value = input.trim()
        val parts = value.split('.')
        val valid = parts.size == 4 && parts.all { part ->
            part.isNotEmpty() && part.length <= 3 && part.all(Char::isDigit) &&
                (part.toIntOrNull() ?: 999) in 0..255
        }
        val validV6 = value.contains(':') && value.matches(Regex("^[0-9A-Fa-f:]+$")) &&
            runCatching { InetAddress.getByName(value) is Inet6Address }.getOrDefault(false)
        require(valid || validV6) { "Введите корректный IPv4 или IPv6 адрес" }
        return value
    }
}
