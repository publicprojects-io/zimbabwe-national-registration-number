package io.publicprojects.zimbabwe_national_registration_number

import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber.Companion.compact
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber.Companion.isValid
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber.Companion.parse
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber.Companion.parseOrNull
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber.Companion.validate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ZimbabweNationalRegistrationNumberTest {
    /** Every worked example in spec/index.md, with its documented result (null when valid). */
    private val worked: List<Pair<String, ErrorKind?>> = listOf(
            "63-123456B78" to null,
            "63123456B7" to ErrorKind.LENGTH,
            "63123456778" to ErrorKind.STRUCTURE,
            "63-123456C78" to ErrorKind.CHECKSUM,
            "70-128273H70" to null,
            "70-1282730L70" to null,
            "08-123456S08" to null,
            "\u00a73-123456B78" to ErrorKind.CHARACTERS,
    )

    /** Asserts the result of validate for one value; a null expected kind means valid. */
    private fun expect(value: String, expected: ErrorKind?) {
        assertEquals(expected, validate(value), value)
    }

    @Test
    fun exampleIsValidAndEveryConstructorAgrees() {
        expect("63-123456B78", null)
        assertTrue(isValid("63-123456B78"))
        val id = parse("63-123456B78")
        assertEquals(compact("63-123456B78"), id.value)
        assertEquals("63123456B78", id.value)
        assertEquals(id.value, id.toString())
        assertEquals(id, parseOrNull("63-123456B78"))
        assertEquals(id.hashCode(), assertNotNull(parseOrNull("63-123456B78")).hashCode())
        assertEquals(0, id.compareTo(parse("63-123456B78")))
    }

    @Test
    fun workedExamples() {
        for ((value, expected) in worked) {
            expect(value, expected)
            assertEquals(expected == null, isValid(value), value)
            if (expected == null) {
                assertEquals(compact(value), parse(value).value, value)
            } else {
                val thrown = assertFailsWith<IdentifierException>(value) { parse(value) }
                assertEquals(expected, thrown.kind, value)
                assertNull(parseOrNull(value), value)
            }
        }
    }

    @Test
    fun compactIsIdempotent() {
        for ((value, expected) in worked) {
            val once = compact(value)
            assertEquals(once, compact(once), value)
            expect(once, expected)
        }
    }

    @Test
    fun validationIsTotal() {
        val chars = "63-123456B78".codePoints().toArray().map { String(Character.toChars(it)) }
        for (i in chars.indices) {
            for (replacement in listOf("\u00e9", "\u20ac", "\ud835\udfd8", "\u0000", "a", "Z", "-", " ")) {
                val value = chars.toMutableList().also { it[i] = replacement }.joinToString("")
                validate(value)
                compact(value)
            }
        }
        for (i in 0 until chars.size - 1) {
            for (replacement in listOf("\u00e9", "\u00df", "\u00d1", "\ud835\udfd8")) {
                val value = chars.subList(0, i).joinToString("") + replacement +
                    chars.subList(i + 2, chars.size).joinToString("")
                validate(value)
            }
        }
        for (n in 0 until 40) {
            for (c in listOf("0", "9", "A", "\u00e9", "\u20ac", "\u00a7")) {
                validate(c.repeat(n))
            }
        }
    }

    @Test
    fun errorsNameTheRuleAndNeverEchoTheInput() {
        expect("\u00a73-123456B78", ErrorKind.CHARACTERS)
        val thrown = assertFailsWith<IdentifierException> { parse("\u00a73-123456B78") }
        assertEquals(ErrorKind.CHARACTERS, thrown.kind)
        assertEquals(ErrorKind.CHARACTERS.description, thrown.message)
        assertFalse(assertNotNull(thrown.message).contains("\u00a7"))
        assertEquals("the check digit or check letter does not match", ErrorKind.CHECKSUM.description)
        assertEquals(
            listOf(ErrorKind.CHARACTERS, ErrorKind.LENGTH, ErrorKind.CHECKSUM, ErrorKind.DATE, ErrorKind.STRUCTURE),
            ErrorKind.entries.toList(),
        )
    }

    // Scheme-specific cases, ported from the Rust crate's tests.

    @Test
    fun coversWorkedCases() {
        expect("63123456B7", ErrorKind.LENGTH)
        expect("63123456778", ErrorKind.STRUCTURE)
        expect("63-123456C78", ErrorKind.CHECKSUM)
        expect("70-128273H70", null)
        expect("70-1282730L70", null)
        expect("08-123456S08", null)
    }
}
