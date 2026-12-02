package org.nexusosint.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class InputValidationTest {
    @Test fun normalizesDomain() {
        assertEquals("example.org", InputValidation.cleanDomain("https://Example.org/path"))
    }

    @Test fun stripsQueryFromDomainInput() {
        assertEquals("example.org", InputValidation.cleanDomain("example.org?x=ignored"))
    }

    @Test fun validatesIpv4() {
        assertEquals("8.8.8.8", InputValidation.validateIp("8.8.8.8"))
    }

    @Test fun validatesIpv6Literal() {
        assertEquals("2001:db8::1", InputValidation.validateIp("2001:db8::1"))
    }

    @Test fun rejectsOutOfRangeIpv4() {
        assertThrows(IllegalArgumentException::class.java) {
            InputValidation.validateIp("999.8.8.8")
        }
    }

    @Test fun extractsEmailDomain() {
        val result = InputValidation.validateEmail("user@example.org")
        assertEquals("user@example.org", result.first)
        assertEquals("example.org", result.second)
    }

    @Test fun rejectsMalformedEmail() {
        assertThrows(IllegalArgumentException::class.java) {
            InputValidation.validateEmail("user@@example.org")
        }
    }

    @Test fun acceptsUsername() {
        assertEquals("test_user-1", InputValidation.validateUsername("test_user-1"))
    }

    @Test fun rejectsUsernameWithSpaces() {
        assertThrows(IllegalArgumentException::class.java) {
            InputValidation.validateUsername("bad name")
        }
    }
}
