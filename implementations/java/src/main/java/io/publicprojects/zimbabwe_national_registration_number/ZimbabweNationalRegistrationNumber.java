package io.publicprojects.zimbabwe_national_registration_number;

import java.util.Objects;
import java.util.Optional;

/**
 * A National Registration Number (Zimbabwe) that has passed validate, held in its compact form,
 * together with the static methods that validate one.
 *
 * <p>Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a
 * six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the
 * office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is
 * Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is
 * reconstructed from issued numbers, so a checksum failure deserves a second look.
 *
 * <p>The constructor is private: the only ways to make a value are {@link #parse(String)} and
 * {@link #tryParse(String)}, and both validate first, so holding one proves the value is well
 * formed. Equality uses the compact form, so two spellings of the same identifier are equal.
 *
 * <pre>{@code
 * ZimbabweNationalRegistrationNumber.validate("63-123456B78"); // Optional.empty
 * ZimbabweNationalRegistrationNumber.parse("63-123456B78").value(); // "63123456B78"
 * }</pre>
 */
public final class ZimbabweNationalRegistrationNumber implements Comparable<ZimbabweNationalRegistrationNumber> {
    private final String value;

    private ZimbabweNationalRegistrationNumber(String value) {
        this.value = value;
    }

    /**
     * Validates a National Registration Number (Zimbabwe). The value is first reduced to
     * its {@link #compact(String)} form; the rules then run in order and the first one broken is
     * returned. The errors this identifier can report, in that order:
     *
     * <ul>
     *   <li>{@link ErrorKind#CHARACTERS}: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.</li>
     *   <li>{@link ErrorKind#LENGTH}: too few or too many characters once separators are removed.</li>
     *   <li>{@link ErrorKind#STRUCTURE}: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.</li>
     *   <li>{@link ErrorKind#CHECKSUM}: the check digit or check letter does not match the rest of the number, which usually means a typing mistake.</li>
     * </ul>
     *
     * @param value the identifier as typed or stored, with or without separators
     * @return empty when every rule passes, otherwise the first rule broken. A passing value is
     *     well formed; it is not proof that the identifier was issued.
     * @throws NullPointerException if {@code value} is null
     */
    public static Optional<ErrorKind> validate(String value) {
        Objects.requireNonNull(value, "value");
        // Separators are removed first, then the identifier's own rules run on what remains.
        return Optional.ofNullable(validateCompact(compactUnchecked(value)));
    }

    /**
     * True when {@link #validate(String)} accepts the identifier.
     *
     * @param value the identifier as typed or stored
     * @return whether the identifier is well formed
     * @throws NullPointerException if {@code value} is null
     */
    public static boolean isValid(String value) {
        return validate(value).isEmpty();
    }

    /**
     * The identifier with its separators (space, dot, dash, slash) removed; nothing else is
     * touched.
     *
     * <p>{@link #validate(String)} calls this first, and {@link ZimbabweNationalRegistrationNumber} stores its result. It
     * never fails on a string: validation, not normalization, decides whether a value is
     * acceptable. Applying it twice gives the same result as applying it once.
     *
     * @param value the identifier as typed or stored
     * @return the compact form
     * @throws NullPointerException if {@code value} is null
     */
    public static String compact(String value) {
        Objects.requireNonNull(value, "value");
        return compactUnchecked(value);
    }

    /**
     * Validates the identifier and keeps its {@link #compact(String)} form.
     *
     * @param value the identifier as typed or stored
     * @return the validated identifier
     * @throws IdentifierException naming the first rule broken
     * @throws NullPointerException if {@code value} is null
     */
    public static ZimbabweNationalRegistrationNumber parse(String value) {
        Objects.requireNonNull(value, "value");
        String normalized = compactUnchecked(value);
        ErrorKind error = validateCompact(normalized);
        if (error != null) {
            throw new IdentifierException(error);
        }
        return new ZimbabweNationalRegistrationNumber(normalized);
    }

    /**
     * Like {@link #parse(String)}, but returns an empty {@code Optional} instead of throwing
     * for an invalid value.
     *
     * @param value the identifier as typed or stored
     * @return the validated identifier, or empty
     * @throws NullPointerException if {@code value} is null
     */
    public static Optional<ZimbabweNationalRegistrationNumber> tryParse(String value) {
        Objects.requireNonNull(value, "value");
        String normalized = compactUnchecked(value);
        return validateCompact(normalized) == null ? Optional.of(new ZimbabweNationalRegistrationNumber(normalized)) : Optional.empty();
    }

    /**
     * The identifier in its {@link #compact(String)} form.
     *
     * @return the compact form
     */
    public String value() {
        return value;
    }

    /** True when both hold the same compact form. */
    @Override
    public boolean equals(Object other) {
        return other instanceof ZimbabweNationalRegistrationNumber that && value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    /** Orders by the compact form. */
    @Override
    public int compareTo(ZimbabweNationalRegistrationNumber other) {
        return value.compareTo(other.value);
    }

    /** The {@link #compact(String)} form, without separators. */
    @Override
    public String toString() {
        return value;
    }

    // -----------------------------------------------------------------------------------------
    // The validator. It receives the compact form and applies the scheme's rules in order,
    // returning the first rule broken, or null when every rule passes. It returns exactly what
    // the Rust crate's validator returns for the same input.

    // The check letters in order of remainder, 0 to 22.
    private static final String LETTERS = "ZABCDEFGHJKLMNPQRSTVWXY";
    private static ErrorKind validateCompact(String s) {
        // Only digits and upper-case letters may appear once separators are removed.
        if (!isUpperAlnum(s)) {
            return ErrorKind.CHARACTERS;
        }
        // Two office digits, six or seven serial digits, one letter and two district digits.
        if (s.length() < 11 || s.length() > 12) {
            return ErrorKind.LENGTH;
        }
        int n = s.length();
        char letter = s.charAt(n - 3);
        // Everything but the third-last character is digits and that character is a letter, else
        // Structure.
        if (!(isDigits(s.substring(0, n - 3)) && letter >= 'A' && letter <= 'Z' && isDigits(s.substring(n - 2)))) {
            return ErrorKind.STRUCTURE;
        }
        // The office code and serial as one number, modulo 23, indexes the letter table; a
        // different letter is Checksum.
        int index = modulo(s.substring(0, n - 3), 23);
        return LETTERS.charAt(index) == letter ? null : ErrorKind.CHECKSUM;
    }

    /** Separators removed; see {@link #compact(String)}. */
    private static String compactUnchecked(String value) {
        return stripSeparators(value);
    }

    // -----------------------------------------------------------------------------------------
    // Private helpers. Each identifier package carries its own copy of the helpers it uses, so
    // the packages share no code and have no dependencies.

    /** The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched. */
    private static String stripSeparators(String value) {
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c != ' ' && c != '.' && c != '-' && c != '/') {
                out.append(c);
            }
        }
        return out.toString();
    }

    /** True when {@code s} is non-empty and every character is an ASCII digit. */
    private static boolean isDigits(String s) {
        if (s.isEmpty()) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    /** True when {@code s} is non-empty and every character is an ASCII digit or upper-case letter. */
    private static boolean isUpperAlnum(String s) {
        if (s.isEmpty()) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'A' && c <= 'Z'))) {
                return false;
            }
        }
        return true;
    }

    /** {@code digits} (an all-digit string) modulo {@code n}, digit by digit, so a long number stays exact. */
    private static int modulo(String digits, int n) {
        int r = 0;
        for (int i = 0; i < digits.length(); i++) {
            r = (r * 10 + (digits.charAt(i) - '0')) % n;
        }
        return r;
    }
}
