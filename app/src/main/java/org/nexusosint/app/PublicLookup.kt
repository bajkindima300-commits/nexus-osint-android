package org.nexusosint.app

import com.google.i18n.phonenumbers.PhoneNumberUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import org.json.JSONObject

enum class InvestigationType(val label: String, val hint: String) {
    DOMAIN("Домен", "example.org"),
    IP("IP-адрес", "8.8.8.8"),
    EMAIL("Email / DNS", "name@example.org"),
    PHONE("Телефон", "+49123456789"),
    USERNAME("Username", "nickname")
}

object PublicLookup {
    suspend fun run(type: InvestigationType, raw: String): String = withContext(Dispatchers.IO) {
        val value = raw.trim()
        require(value.length <= 253) { "Слишком длинное значение" }
        when (type) {
            InvestigationType.DOMAIN -> rdap("domain", cleanDomain(value))
            InvestigationType.IP -> rdap("ip", value)
            InvestigationType.EMAIL -> emailDns(value)
            InvestigationType.PHONE -> phone(value)
            InvestigationType.USERNAME -> username(value)
        }
    }

    private fun cleanDomain(v: String): String {
        val host = v.removePrefix("https://").removePrefix("http://").substringBefore('/').substringBefore(':')
        require(host.matches(Regex("(?i)[a-z0-9.-]+\\.[a-z]{2,}"))) { "Введите корректный домен" }
        return host
    }

    private fun request(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.requestMethod = "GET"
        c.connectTimeout = 8000
        c.readTimeout = 10000
        c.setRequestProperty("User-Agent", "NEXUS-OSINT/0.1 (public-information-client)")
        return try {
            val stream = if (c.responseCode in 200..299) c.inputStream else c.errorStream
            stream.bufferedReader().use { it.readText().take(18000) }
        } finally { c.disconnect() }
    }

    private fun rdap(type: String, value: String): String {
        require(value.matches(Regex("[A-Za-z0-9.:-]{1,253}"))) { "Недопустимый формат" }
        val json = JSONObject(request("https://rdap.org/$type/$value"))
        val out = StringBuilder("Публичная запись RDAP\n")
        out.append("Handle: ").append(json.optString("handle", "—")).append('\n')
        out.append("Name: ").append(json.optString("name", "—")).append('\n')
        out.append("Status: ").append(json.optJSONArray("status")?.toString() ?: "—").append('\n')
        out.append("Источник: https://rdap.org/$type/$value\n\n")
        val events = json.optJSONArray("events")
        if (events != null) for (i in 0 until events.length()) {
            val e = events.optJSONObject(i) ?: continue
            out.append(e.optString("eventAction")).append(": ").append(e.optString("eventDate")).append('\n')
        }
        out.toString()
    }

    private fun emailDns(value: String): String {
        require(value.length <= 254 && value.matches(Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))) { "Введите корректный email" }
        val domain = value.substringAfter('@')
        val encoded = URLEncoder.encode("MX $domain", "UTF-8")
        val json = JSONObject(request("https://dns.google/resolve?name=$domain&type=MX"))
        val answers = json.optJSONArray("Answer")
        val out = StringBuilder("Email: $value\nДомен: $domain\nDNS MX-записи:\n")
        if (answers == null) out.append("MX-записи не найдены или не опубликованы.\n")
        else for (i in 0 until answers.length()) out.append("• ").append(answers.getJSONObject(i).optString("data")).append('\n')
        out.append("\nИсточник: https://dns.google/query?name=$domain&type=MX")
        out.toString()
    }

    private fun phone(value: String): String {
        val util = PhoneNumberUtil.getInstance()
        val number = util.parse(value, null)
        return buildString {
            append("Нормализованный номер: ").append(util.format(number, PhoneNumberUtil.PhoneNumberFormat.E164)).append('\n')
            append("Возможен: ").append(util.isPossibleNumber(number)).append('\n')
            append("Валиден по плану нумерации: ").append(util.isValidNumber(number)).append('\n')
            append("Страна/регион: ").append(util.getRegionCodeForNumber(number)).append('\n')
            append("Тип линии: ").append(util.getNumberType(number)).append("\n\n")
            append("Это метаданные плана нумерации, а не сведения о владельце или текущем местоположении.")
        }
    }

    private fun username(value: String): String {
        require(value.matches(Regex("^[A-Za-z0-9_.-]{2,40}$"))) { "Допустимы латинские буквы, цифры, точка, дефис и подчёркивание (2–40 символов)" }
        val q = URLEncoder.encode("\"$value\" profile", "UTF-8")
        return "Публичный поиск username: $value\n\nОткройте поисковые запросы для проверки публичных страниц:\nhttps://www.google.com/search?q=$q\nhttps://duckduckgo.com/?q=$q\n\nНаличие совпадения не доказывает, что найденные аккаунты принадлежат одному человеку."
    }
}
