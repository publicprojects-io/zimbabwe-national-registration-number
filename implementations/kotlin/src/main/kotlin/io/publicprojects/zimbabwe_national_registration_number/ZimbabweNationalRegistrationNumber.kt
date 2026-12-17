package io.publicprojects.zimbabwe_national_registration_number

/**
 * A National Registration Number (Zimbabwe) that has passed validate, held in its compact form; its
 * companion object holds the functions that validate one.
 *
 * Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a
 * six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the
 * office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The
 * Registrar-General does not publish it; it is reconstructed from issued numbers.
 *
 * Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a
 * six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the
 * office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is
 * Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is
 * reconstructed from issued numbers, so a checksum failure deserves a second look.
 *
 * Nothing is repaired: a value is never trimmed to length, padded, re-cased or guessed. A value
 * that passes is well formed; it does not prove that the identifier was issued.
 *
 * The constructor is private: the only ways to make a value are [parse] and [parseOrNull], and
 * both validate first, so holding one proves the value is well formed. Equality uses the compact
 * form, so two spellings of the same identifier are equal. This is a plain class rather than a
 * value class so that Java callers see ordinary method names.
 *
 * This package is the Kotlin twin of the Rust crate `zimbabwe-national-registration-number`: same
 * rules, same error kinds, same worked examples. The contract is in `spec/index.md`.
 *
 * ```kotlin
 * ZimbabweNationalRegistrationNumber.validate("63-123456B78") // null
 * ZimbabweNationalRegistrationNumber.parse("63-123456B78").value // "63123456B78"
 * ```
 *
 * @property value The identifier in its [compact] form.
 */
class ZimbabweNationalRegistrationNumber private constructor(val value: String) : Comparable<ZimbabweNationalRegistrationNumber> {
    /** True when both hold the same compact form. */
    override fun equals(other: Any?): Boolean = other is ZimbabweNationalRegistrationNumber && value == other.value

    override fun hashCode(): Int = value.hashCode()

    /** Orders by the compact form. */
    override fun compareTo(other: ZimbabweNationalRegistrationNumber): Int = value.compareTo(other.value)

    /** The [compact] form, without separators. */
    override fun toString(): String = value

    companion object {
        /**
         * Validates a National Registration Number (Zimbabwe). The value is first
         * reduced to its [compact] form; the rules then run in order and the first one broken is
         * returned. The errors this identifier can report, in that order:
         *
         * - [ErrorKind.CHARACTERS]: a character outside the identifier's alphabet, such as a letter
         *   where only digits belong, a lower-case letter, or a symbol.
         * - [ErrorKind.LENGTH]: too few or too many characters once separators are removed.
         * - [ErrorKind.STRUCTURE]: a rule of the scheme is broken, such as an unassigned prefix, a
         *   reserved block, a region code that does not exist, or a serial that is never issued.
         * - [ErrorKind.CHECKSUM]: the check digit or check letter does not match the rest of the
         *   number, which usually means a typing mistake.
         *
         * @param value the identifier as typed or stored, with or without separators
         * @return null when every rule passes, otherwise the first rule broken. A passing value is
         *     well formed; it is not proof that the identifier was issued.
         */
        @JvmStatic
        fun validate(value: String): ErrorKind? =
            // Separators are removed first, then the identifier's own rules run on what remains.
            validateCompact(compactUnchecked(value))

        /**
         * True when [validate] accepts the identifier.
         *
         * @param value the identifier as typed or stored
         */
        @JvmStatic
        fun isValid(value: String): Boolean = validate(value) == null

        /**
         * The identifier with its separators (space, dot, dash, slash) removed; nothing else is
         * touched.
         *
         * [validate] calls this first, and [ZimbabweNationalRegistrationNumber] stores its result.
         * It never fails on a string: validation, not normalization, decides whether a value is
         * acceptable. Applying it twice gives the same result as applying it once.
         *
         * @param value the identifier as typed or stored
         * @return the compact form
         */
        @JvmStatic
        fun compact(value: String): String = compactUnchecked(value)

        /**
         * Validates the identifier and keeps its [compact] form.
         *
         * @param value the identifier as typed or stored
         * @return the validated identifier
         * @throws IdentifierException naming the first rule broken
         */
        @JvmStatic
        fun parse(value: String): ZimbabweNationalRegistrationNumber {
            validate(value)?.let { throw IdentifierException(it) }
            return ZimbabweNationalRegistrationNumber(compactUnchecked(value))
        }

        /**
         * Like [parse], but returns null instead of throwing for an invalid value.
         *
         * @param value the identifier as typed or stored
         * @return the validated identifier, or null
         */
        @JvmStatic
        fun parseOrNull(value: String): ZimbabweNationalRegistrationNumber? = if (isValid(value)) ZimbabweNationalRegistrationNumber(compactUnchecked(value)) else null

        // -------------------------------------------------------------------------------------
        // The validator. It receives the compact form and applies the scheme's rules in order,
        // returning the first rule broken, or null when every rule passes. It returns exactly
        // what the Rust crate's validator returns for the same input.

        // The check letters in order of remainder, 0 to 22.
        private const val LETTERS = "ZABCDEFGHJKLMNPQRSTVWXY"
        private fun validateCompact(s: String): ErrorKind? {
            // Only digits and upper-case letters may appear once separators are removed.
            if (!isUpperAlnum(s)) {
                return ErrorKind.CHARACTERS
            }
            // Two office digits, six or seven serial digits, one letter and two district digits.
            if (s.length !in 11..12) {
                return ErrorKind.LENGTH
            }
            val n = s.length
            val letter = s[n - 3]
            // Everything but the third-last character is digits and that character is a letter, else
            // Structure.
            if (!(isDigits(s.substring(0, n - 3)) && letter in 'A'..'Z' && isDigits(s.substring(n - 2)))) {
                return ErrorKind.STRUCTURE
            }
            // The office code and serial as one number, modulo 23, indexes the letter table; a
            // different letter is Checksum.
            return if (LETTERS[modulo(s.substring(0, n - 3), 23)] == letter) null else ErrorKind.CHECKSUM
        }

        /** Separators removed; see [compact]. */
        private fun compactUnchecked(value: String): String = stripSeparators(value)
    }
}

// ---------------------------------------------------------------------------------------------
// Private helpers. Each identifier package carries its own copy of the helpers it uses, so the
// packages share no code and have no dependencies beyond the Kotlin standard library.

/** The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched. */
private fun stripSeparators(value: String): String =
    value.filter { it != ' ' && it != '.' && it != '-' && it != '/' }

/** True when [s] is non-empty and every character is an ASCII digit. */
private fun isDigits(s: String): Boolean = s.isNotEmpty() && s.all { it in '0'..'9' }

/** True when [s] is non-empty and every character is an ASCII digit or upper-case letter. */
private fun isUpperAlnum(s: String): Boolean =
    s.isNotEmpty() && s.all { it in '0'..'9' || it in 'A'..'Z' }

/** [digits] (an all-digit string) modulo [n], digit by digit, so a long number stays exact. */
private fun modulo(digits: String, n: Int): Int {
    var r = 0
    for (c in digits) {
        r = (r * 10 + (c - '0')) % n
    }
    return r
}
