/**
 * Validate the National Registration Number of Zimbabwe (National Registration Number).
 *
 * <p>Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a
 * six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the
 * office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The
 * Registrar-General does not publish it; it is reconstructed from issued numbers.
 *
 * <p>Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a
 * six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the
 * office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is
 * Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is
 * reconstructed from issued numbers, so a checksum failure deserves a second look.
 *
 * <p>The rules are tried in order and the first one broken is reported:
 *
 * <ul>
 *   <li>{@link ErrorKind#CHARACTERS}: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.</li>
 *   <li>{@link ErrorKind#LENGTH}: too few or too many characters once separators are removed.</li>
 *   <li>{@link ErrorKind#STRUCTURE}: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.</li>
 *   <li>{@link ErrorKind#CHECKSUM}: the check digit or check letter does not match the rest of the number, which usually means a typing mistake.</li>
 * </ul>
 *
 * <p>Nothing is repaired: a value is never trimmed to length, padded, re-cased or guessed. A
 * value that passes is well formed; it does not prove that the identifier was issued.
 *
 * <p>This package is the Java twin of the Rust crate {@code zimbabwe-national-registration-number}: same rules, same error
 * kinds, same worked examples. The contract is in {@code spec/index.md}.
 */
package io.publicprojects.zimbabwe_national_registration_number;
