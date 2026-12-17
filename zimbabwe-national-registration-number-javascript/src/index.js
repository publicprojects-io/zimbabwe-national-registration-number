/**
 * # National Registration Number — Zimbabwe
 *
 * Validate the National Registration Number of Zimbabwe (National Registration Number).
 *
 * Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a
 * six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the
 * office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The
 * Registrar-General does not publish it; it is reconstructed from issued numbers.
 *
 * **Where to find it:** Printed on the Zimbabwean national identity card (metal or plastic) and
 * birth certificate, and on the voters' roll.
 *
 * | | |
 * |---|---|
 * | Country | Zimbabwe (Zimbabwe), ISO 3166 code `ZW` |
 * | Identifier | National Registration Number |
 * | Native name | National Registration Number |
 * | Check digit | yes, verified by this package |
 *
 * ## Format
 *
 * Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a
 * six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the
 * office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The
 * Registrar-General does not publish it; it is reconstructed from issued numbers.
 *
 * ## Validation rules
 *
 * Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a
 * six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the
 * office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is
 * Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is
 * reconstructed from issued numbers, so a checksum failure deserves a second look.
 *
 * The rules are tried in order and the first one broken is reported:
 *
 * - `"Characters"`: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.
 * - `"Length"`: too few or too many characters once separators are removed.
 * - `"Structure"`: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.
 * - `"Checksum"`: the check digit or check letter does not match the rest of the number, which usually means a typing mistake.
 *
 * Nothing is repaired: a value is never trimmed to length, padded, re-cased or guessed. A value
 * that passes is well formed; it does not prove that the identifier was issued.
 *
 * ## Example
 *
 * ```js
 * import { validate, ZimbabweNationalRegistrationNumber } from "@publicprojects/zimbabwe-national-registration-number-with-javascript";
 *
 * validate("63-123456B78"); // { valid: true }
 * ZimbabweNationalRegistrationNumber.parse("63-123456B78").value; // "63123456B78"
 * ```
 *
 * This package is the JavaScript twin of the Rust crate `zimbabwe-national-registration-number`:
 * same rules, same error
 * kinds, same worked examples. The contract is in `spec/index.md`.
 *
 * @module
 */

/**
 * The rule an identifier broke. The kinds are the same in every identifier package of this
 * family, and match the Rust crates' `Error` variants.
 *
 * - `"Characters"`: reported for a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.
 * - `"Length"`: reported for too few or too many characters once separators are removed.
 * - `"Checksum"`: reported for the check digit or check letter does not match the rest of the number, which usually means a typing mistake.
 * - `"Date"`: never reported by this identifier.
 * - `"Structure"`: reported for a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.
 *
 * @typedef {"Characters" | "Length" | "Checksum" | "Date" | "Structure"} ErrorKind
 */

/**
 * The result of {@link validate}: valid, or invalid with the first rule broken.
 *
 * @typedef {{ readonly valid: true } | { readonly valid: false; readonly error: ErrorKind }} ValidationResult
 */

/**
 * A short lower-case description of each {@link ErrorKind}, the same text as the Rust crate's
 * `Display`. Suitable for a log line or as the basis of a user-facing message; it never contains
 * any part of the input.
 *
 * @example
 * ```js
 * ERROR_MESSAGES.Checksum; // "the check digit or check letter does not match"
 * ```
 *
 * @type {Readonly<Record<ErrorKind, string>>}
 */
export const ERROR_MESSAGES = Object.freeze({
    Characters: "characters that cannot appear in this identifier",
    Length: "the wrong number of characters",
    Checksum: "the check digit or check letter does not match",
    Date: "an embedded date that is not a real calendar date",
    Structure: "a structural rule of the scheme is broken",
});

/**
 * Thrown by {@link ZimbabweNationalRegistrationNumber.parse} for a value that {@link validate} rejects. Its `kind` names
 * the rule broken and its `message` is {@link ERROR_MESSAGES}`[kind]`; neither contains any
 * part of the input, so it is safe to log.
 *
 * @example
 * ```js
 * try {
 *     ZimbabweNationalRegistrationNumber.parse("§3-123456B78");
 * } catch (error) {
 *     if (error instanceof IdentifierError) error.kind; // "Characters"
 * }
 * ```
 */
export class IdentifierError extends Error {
    /**
     * @param {ErrorKind} kind - The rule the value broke.
     */
    constructor(kind) {
        super(ERROR_MESSAGES[kind]);
        this.name = "IdentifierError";
        /**
         * The rule the value broke.
         *
         * @readonly
         * @type {ErrorKind}
         */
        this.kind = kind;
    }
}

/**
 * The one valid result, shared because it carries no data.
 *
 * @type {ValidationResult}
 */
const VALID = Object.freeze({ valid: true });

/**
 * A value that is not a string is a programming error, not invalid data, so it throws.
 *
 * @param {unknown} value - The argument to check.
 * @param {string} name - The function name, for the error message.
 * @returns {string} The value, now known to be a string.
 * @throws {TypeError} when `value` is not a string.
 */
function requireString(value, name) {
    if (typeof value !== "string") {
        throw new TypeError(`${name}: expected a string, got ${typeof value}`);
    }
    return value;
}

/**
 * Validates a National Registration Number (Zimbabwe).
 *
 * Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a
 * six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the
 * office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is
 * Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is
 * reconstructed from issued numbers, so a checksum failure deserves a second look.
 *
 * The value is first reduced to its {@link compact} form; the rules then run in order and the
 * first one broken is returned. The errors this identifier can report, in that order:
 *
 * - `"Characters"`: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.
 * - `"Length"`: too few or too many characters once separators are removed.
 * - `"Structure"`: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.
 * - `"Checksum"`: the check digit or check letter does not match the rest of the number, which usually means a typing mistake.
 *
 * @example
 * ```js
 * validate("63-123456B78"); // { valid: true }
 * validate("§3-123456B78"); // { valid: false, error: "Characters" }
 * ```
 *
 * @param {string} value - The identifier as typed or stored, with or without separators.
 * @returns {ValidationResult} `{ valid: true }`, or `{ valid: false, error }` naming the first
 *   rule broken. A valid value is well formed; it is not proof that the identifier was issued.
 * @throws {TypeError} when `value` is not a string.
 */
export function validate(value) {
    // Separators are removed first, then the identifier's own rules run on what remains.
    const error = validateCompact(compactUnchecked(requireString(value, "validate")));
    return error === null ? VALID : Object.freeze({ valid: false, error });
}

/**
 * True when {@link validate} accepts the identifier. Use it where only a yes or no is needed,
 * such as filtering a list; use {@link validate} when the reason matters.
 *
 * @example
 * ```js
 * isValid("63-123456B78"); // true
 * isValid(""); // false
 * ```
 *
 * @param {string} value - The identifier as typed or stored.
 * @returns {boolean} Whether the identifier is well formed.
 * @throws {TypeError} when `value` is not a string.
 */
export function isValid(value) {
    return validateCompact(compactUnchecked(requireString(value, "isValid"))) === null;
}

/**
 * The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched.
 *
 * {@link validate} calls this first, and {@link ZimbabweNationalRegistrationNumber} stores its result. It never fails on
 * a string: validation, not normalization, decides whether a value is acceptable. Applying it
 * twice gives the same result as applying it once.
 *
 * @example
 * ```js
 * compact("63-123456B78"); // "63123456B78"
 * ```
 *
 * @param {string} value - The identifier as typed or stored.
 * @returns {string} The compact form.
 * @throws {TypeError} when `value` is not a string.
 */
export function compact(value) {
    return compactUnchecked(requireString(value, "compact"));
}

/** Proves that a call to the {@link ZimbabweNationalRegistrationNumber} constructor comes from this module. */
const CONSTRUCT = Symbol("ZimbabweNationalRegistrationNumber");

/**
 * A National Registration Number (Zimbabwe) that has passed {@link validate}, held in its
 * {@link compact} form.
 *
 * The constructor is private: the only ways to make one are {@link ZimbabweNationalRegistrationNumber.parse} and
 * {@link ZimbabweNationalRegistrationNumber.tryParse}, and both validate first, so holding a `ZimbabweNationalRegistrationNumber` proves the value
 * is well formed. Two spellings of one identifier give equal values.
 *
 * @example
 * ```js
 * const id = ZimbabweNationalRegistrationNumber.parse("63-123456B78");
 * id.value; // "63123456B78"
 * String(id); // "63123456B78"
 * JSON.stringify({ id }); // "{\"id\":\"63123456B78\"}"
 * ```
 */
export class ZimbabweNationalRegistrationNumber {
    /** @type {string} */
    #value;

    /**
     * Private: use {@link ZimbabweNationalRegistrationNumber.parse} or {@link ZimbabweNationalRegistrationNumber.tryParse}.
     *
     * @private
     * @param {symbol} token - The module's private construction token.
     * @param {string} value - The compact form of a valid identifier.
     * @throws {TypeError} when called from outside this module.
     */
    constructor(token, value) {
        if (token !== CONSTRUCT) {
            throw new TypeError("ZimbabweNationalRegistrationNumber: use ZimbabweNationalRegistrationNumber.parse or ZimbabweNationalRegistrationNumber.tryParse");
        }
        this.#value = value;
    }

    /**
     * Validates the identifier and keeps its {@link compact} form.
     *
     * @example
     * ```js
     * ZimbabweNationalRegistrationNumber.parse("63-123456B78").value; // "63123456B78"
     * ```
     *
     * @param {string} value - The identifier as typed or stored.
     * @returns {ZimbabweNationalRegistrationNumber} The validated identifier.
     * @throws {IdentifierError} naming the first rule broken; see {@link validate}.
     * @throws {TypeError} when `value` is not a string.
     */
    static parse(value) {
        const normalized = compactUnchecked(requireString(value, "ZimbabweNationalRegistrationNumber.parse"));
        const error = validateCompact(normalized);
        if (error !== null) throw new IdentifierError(error);
        return new ZimbabweNationalRegistrationNumber(CONSTRUCT, normalized);
    }

    /**
     * Like {@link ZimbabweNationalRegistrationNumber.parse}, but returns `undefined` instead of throwing for an invalid
     * value.
     *
     * @example
     * ```js
     * ZimbabweNationalRegistrationNumber.tryParse("§3-123456B78"); // undefined
     * ```
     *
     * @param {string} value - The identifier as typed or stored.
     * @returns {ZimbabweNationalRegistrationNumber | undefined} The validated identifier, or `undefined` when it is invalid.
     * @throws {TypeError} when `value` is not a string.
     */
    static tryParse(value) {
        const normalized = compactUnchecked(requireString(value, "ZimbabweNationalRegistrationNumber.tryParse"));
        return validateCompact(normalized) === null ? new ZimbabweNationalRegistrationNumber(CONSTRUCT, normalized) : undefined;
    }

    /**
     * The identifier in its {@link compact} form.
     *
     * @returns {string}
     */
    get value() {
        return this.#value;
    }

    /**
     * True when both hold the same identifier (compared in {@link compact} form).
     *
     * @param {unknown} other - The identifier to compare with.
     * @returns {boolean}
     */
    equals(other) {
        return other instanceof ZimbabweNationalRegistrationNumber && this.#value === other.#value;
    }

    /**
     * The {@link compact} form, without separators.
     *
     * @returns {string}
     */
    toString() {
        return this.#value;
    }

    /**
     * The {@link compact} form, so `JSON.stringify` writes the identifier as a string.
     *
     * @returns {string}
     */
    toJSON() {
        return this.#value;
    }
}

// ---------------------------------------------------------------------------------------------
// The validator. It receives the compact form and applies the scheme's rules in order,
// returning the first rule broken, or null when every rule passes. It returns exactly what the
// Rust crate's validator returns for the same input.

/**
 * The scheme's rules, applied in order to the compact form: the first rule broken, or `null`
 * when every rule passes. Returns exactly what the Rust crate's `validate_compact` returns.
 *
 * @param {string} s
 * @returns {ErrorKind | null}
 */
function validateCompact(s) {
    // The check letters in order of remainder, 0 to 22.
    const LETTERS = "ZABCDEFGHJKLMNPQRSTVWXY";
    // Only digits and upper-case letters may appear once separators are removed.
    if (!isUpperAlnum(s)) return "Characters";
    // Two office digits, six or seven serial digits, one letter and two district digits.
    if (s.length < 11 || s.length > 12) return "Length";
    const n = s.length;
    const letter = s.slice(n - 3, n - 2);
    // Everything but the third-last character is digits and that character is a letter, else
    // Structure.
    if (!(isDigits(s.slice(0, n - 3)) && isUpper(letter) && isDigits(s.slice(n - 2)))) return "Structure";
    // The office code and serial as one number, modulo 23, indexes the letter table; a
    // different letter is Checksum.
    const index = modulo(s.slice(0, n - 3), 23);
    return LETTERS[index] === letter ? null : "Checksum";
}

/**
 * Separators removed; see the exported `compact`.
 *
 * @param {string} value
 * @returns {string}
 */
function compactUnchecked(value) {
    return stripSeparators(value);
}

// ---------------------------------------------------------------------------------------------
// Private helpers. Each identifier package carries its own copy of the helpers it uses, so the
// packages share no code and have no dependencies.

/**
 * The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched.
 *
 * @param {string} value
 * @returns {string}
 */
function stripSeparators(value) {
    return value.replace(/[ .\-/]/g, "");
}

/**
 * True when `s` is non-empty and every character is an ASCII digit.
 *
 * @param {string} s
 * @returns {boolean}
 */
function isDigits(s) {
    return /^[0-9]+$/.test(s);
}

/**
 * True when `s` is non-empty and every character is an ASCII upper-case letter.
 *
 * @param {string} s
 * @returns {boolean}
 */
function isUpper(s) {
    return /^[A-Z]+$/.test(s);
}

/**
 * True when `s` is non-empty and every character is an ASCII digit or upper-case letter.
 *
 * @param {string} s
 * @returns {boolean}
 */
function isUpperAlnum(s) {
    return /^[0-9A-Z]+$/.test(s);
}

/**
 * `digits` (an all-digit string) modulo `n`, digit by digit, so a long number stays exact.
 *
 * @param {string} digits
 * @param {number} n
 * @returns {number}
 */
function modulo(digits, n) {
    let r = 0;
    for (let i = 0; i < digits.length; i++) r = (r * 10 + (digits.charCodeAt(i) - 48)) % n;
    return r;
}
