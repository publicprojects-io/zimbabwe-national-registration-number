<?php

declare(strict_types=1);

namespace PublicProjects\ZimbabweNationalRegistrationNumber;

use JsonSerializable;
use Stringable;

/**
 * A National Registration Number (Zimbabwe) that has passed validate(), held in its compact form,
 * together with the static methods that validate one.
 *
 * National Registration Number (Zimbabwe). Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a
 * two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit
 * district code. The check letter is the office code and serial read as one number, modulo 23,
 * looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is Z, 1 is A, and I, O and U are skipped). The
 * Registrar-General does not publish it; it is reconstructed from issued numbers, so a checksum
 * failure deserves a second look.
 *
 * The constructor is private: the only ways to make a value are parse() and tryParse(), and both
 * validate first, so holding one proves the value is well formed. Equality uses the compact
 * form, so two spellings of the same identifier are equal.
 *
 * Nothing is repaired: a value is never trimmed to length, padded, re-cased or guessed. A value
 * that passes is well formed; it does not prove that the identifier was issued.
 *
 * This package is the PHP twin of the Rust crate zimbabwe-national-registration-number: same rules,
 * same error kinds, same worked examples. The contract is in spec/index.md.
 *
 * ```php
 * ZimbabweNationalRegistrationNumber::validate('63-123456B78'); // null
 * ZimbabweNationalRegistrationNumber::parse('63-123456B78')->value(); // '63123456B78'
 * ```
 */
final class ZimbabweNationalRegistrationNumber implements JsonSerializable, Stringable
{
    private function __construct(private readonly string $value)
    {
    }

    /**
     * Validates a National Registration Number (Zimbabwe). The value is first reduced to its
     * compact() form; the rules then run in order and the first one broken is returned. The errors
     * this identifier can report, in that order:
     *
     * - ErrorKind::Characters: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.
     * - ErrorKind::Length: too few or too many characters once separators are removed.
     * - ErrorKind::Structure: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.
     * - ErrorKind::Checksum: the check digit or check letter does not match the rest of the number, which usually means a typing mistake.
     *
     * @param string $value the identifier as typed or stored, with or without separators
     * @return ErrorKind|null null when every rule passes, otherwise the first rule broken. A
     *     passing value is well formed; it is not proof that the identifier was issued.
     */
    public static function validate(string $value): ?ErrorKind
    {
        // Separators are removed first, then the identifier's own rules run on what remains.
        return self::validateCompact(self::compactUnchecked($value));
    }

    /**
     * True when validate() accepts the identifier.
     *
     * @param string $value the identifier as typed or stored
     */
    public static function isValid(string $value): bool
    {
        return self::validate($value) === null;
    }

    /**
     * The identifier with its separators (space, dot, dash, slash) removed; nothing else is
     * touched.
     *
     * validate() calls this first, and ZimbabweNationalRegistrationNumber stores its result. It never fails on a string:
     * validation, not normalization, decides whether a value is acceptable. Applying it twice
     * gives the same result as applying it once.
     *
     * @param string $value the identifier as typed or stored
     */
    public static function compact(string $value): string
    {
        return self::compactUnchecked($value);
    }

    /**
     * Validates the identifier and keeps its compact() form.
     *
     * @param string $value the identifier as typed or stored
     * @throws IdentifierException naming the first rule broken
     */
    public static function parse(string $value): self
    {
        $error = self::validate($value);
        if ($error !== null) {
            throw new IdentifierException($error);
        }
        return new self(self::compactUnchecked($value));
    }

    /**
     * Like parse(), but returns null instead of throwing for an invalid value.
     *
     * @param string $value the identifier as typed or stored
     */
    public static function tryParse(string $value): ?self
    {
        return self::isValid($value) ? new self(self::compactUnchecked($value)) : null;
    }

    /**
     * The identifier in its compact() form.
     */
    public function value(): string
    {
        return $this->value;
    }

    /**
     * True when $other is a ZimbabweNationalRegistrationNumber holding the same compact form.
     */
    public function equals(mixed $other): bool
    {
        return $other instanceof self && $other->value === $this->value;
    }

    /**
     * The compact() form, without separators.
     */
    public function __toString(): string
    {
        return $this->value;
    }

    /**
     * The compact() form, so json_encode() writes the identifier as a string.
     */
    public function jsonSerialize(): string
    {
        return $this->value;
    }

    // -----------------------------------------------------------------------------------------
    // The validator. It receives the compact form and applies the scheme's rules in order,
    // returning the first rule broken, or null when every rule passes. It returns exactly what
    // the Rust crate's validator returns for the same input.

    private static function validateCompact(string $s): ?ErrorKind
    {
        // The check letters in order of remainder, 0 to 22.
        $letters = 'ZABCDEFGHJKLMNPQRSTVWXY';
        // Only digits and upper-case letters may appear once separators are removed.
        if (!self::isUpperAlnum($s)) {
            return ErrorKind::Characters;
        }
        // Two office digits, six or seven serial digits, one letter and two district digits.
        $n = strlen($s);
        if ($n < 11 || $n > 12) {
            return ErrorKind::Length;
        }
        $letter = $s[$n - 3];
        // Everything but the third-last character is digits and that character is a letter, else
        // Structure.
        if (!(self::isDigits(substr($s, 0, $n - 3)) && self::isUpper($letter) && self::isDigits(substr($s, $n - 2)))) {
            return ErrorKind::Structure;
        }
        // The office code and serial as one number, modulo 23, indexes the letter table; a
        // different letter is Checksum.
        $index = self::modulo(substr($s, 0, $n - 3), 23);
        return $letters[$index] === $letter ? null : ErrorKind::Checksum;
    }

    /**
     * Separators removed; see compact().
     */
    private static function compactUnchecked(string $value): string
    {
        return self::stripSeparators($value);
    }

    // -----------------------------------------------------------------------------------------
    // Private helpers. Each identifier package carries its own copy of the helpers it uses, so
    // the packages share no code and have no dependencies.

    /**
     * The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched.
     */
    private static function stripSeparators(string $value): string
    {
        return str_replace([' ', '.', '-', '/'], '', $value);
    }

    /**
     * True when $s is non-empty and every byte is an ASCII digit.
     */
    private static function isDigits(string $s): bool
    {
        $n = strlen($s);
        if ($n === 0) {
            return false;
        }
        for ($i = 0; $i < $n; $i++) {
            $b = ord($s[$i]);
            if ($b < 0x30 || $b > 0x39) {
                return false;
            }
        }
        return true;
    }

    /**
     * True when $s is non-empty and every byte is an ASCII upper-case letter.
     */
    private static function isUpper(string $s): bool
    {
        $n = strlen($s);
        if ($n === 0) {
            return false;
        }
        for ($i = 0; $i < $n; $i++) {
            $b = ord($s[$i]);
            if ($b < 0x41 || $b > 0x5A) {
                return false;
            }
        }
        return true;
    }

    /**
     * True when $s is non-empty and every byte is an ASCII digit or upper-case letter.
     */
    private static function isUpperAlnum(string $s): bool
    {
        $n = strlen($s);
        if ($n === 0) {
            return false;
        }
        for ($i = 0; $i < $n; $i++) {
            $b = ord($s[$i]);
            if (!(($b >= 0x30 && $b <= 0x39) || ($b >= 0x41 && $b <= 0x5A))) {
                return false;
            }
        }
        return true;
    }

    /**
     * $digits (an all-digit string) modulo $n, digit by digit, so a long number stays exact.
     */
    private static function modulo(string $digits, int $n): int
    {
        $r = 0;
        $len = strlen($digits);
        for ($i = 0; $i < $len; $i++) {
            $r = ($r * 10 + ((ord($digits[$i]) - 0x30) & 0xFF)) % $n;
        }
        return $r;
    }
}
