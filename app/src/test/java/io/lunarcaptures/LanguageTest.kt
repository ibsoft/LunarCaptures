package io.lunarcaptures
import org.junit.Assert.*
import org.junit.Test

class LanguageTest {
    @Test fun dictionaries() {
        assertEquals(3,copy.size)
        copy.forEach { words ->
            assertEquals(26,words.size)
            assertTrue(words.none { it.isBlank() })
        }
    }
    @Test fun selection() {
        assertEquals(1,languageIndex(0,"el"))
        assertEquals(2,languageIndex(0,"es"))
        assertEquals(0,languageIndex(0,"de"))
        assertEquals(1,languageIndex(2,"es"))
    }
}
