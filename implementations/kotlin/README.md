# zimbabwe-national-registration-number-with-kotlin

Validate the **National Registration Number** of **Zimbabwe** in Kotlin.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The Kotlin twin of the Rust crate [`zimbabwe-national-registration-number`](https://github.com/publicprojects-io/zimbabwe-national-registration-number/tree/main/implementations/rust): same rules, same results.

## Introduction

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The Registrar-General does not publish it; it is reconstructed from issued numbers.

**Where to find it:** Printed on the Zimbabwean national identity card (metal or plastic) and birth certificate, and on the voters' roll.

| | |
|---|---|
| Country | Zimbabwe, ISO 3166 code `ZW` |
| Identifier | National Registration Number |
| Native name | National Registration Number |
| Check digit | yes, verified by this package |

People mistype identifiers. A check digit, where the scheme has one, catches most single-digit
mistakes and swapped neighbours; format and date rules catch much of the rest. Validating at
the point of entry turns a silent data-quality problem into an immediate, specific message.

Validation is not verification. A valid value is well formed; only the issuing authority can say
whether it was issued, and to whom.

## Installation

Gradle (Kotlin DSL):

```kotlin
implementation("io.publicprojects:zimbabwe-national-registration-number-with-kotlin:0.1.0")
```

Maven:

```xml
<dependency>
  <groupId>io.publicprojects</groupId>
  <artifactId>zimbabwe-national-registration-number-with-kotlin</artifactId>
  <version>0.1.0</version>
</dependency>
```

The package targets the JVM, Java 17 or later, and its only runtime dependency is the Kotlin standard library. Its Kotlin package is `io.publicprojects.zimbabwe_national_registration_number`, so it can be used alongside the other identifier packages of this family. It is usable from Java too: the companion functions are `@JvmStatic`.

## Quick start

```kotlin
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber

// A well-formed value passes.
ZimbabweNationalRegistrationNumber.validate("63-123456B78") // null
ZimbabweNationalRegistrationNumber.isValid("63-123456B78") // true

// A malformed value fails with the rule it broke.
ZimbabweNationalRegistrationNumber.validate("\u00a73-123456B78") // ErrorKind.CHARACTERS
```

## Tutorial

### 1. Validate what the user typed

```kotlin
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber
import io.publicprojects.zimbabwe_national_registration_number.ErrorKind
import io.publicprojects.zimbabwe_national_registration_number.IdentifierException
import kotlin.test.*

val typed = "63-123456B78"
if (ZimbabweNationalRegistrationNumber.validate(typed) == null) {
    // Accept the value.
}
assertTrue(ZimbabweNationalRegistrationNumber.isValid(typed))
```

### 2. Tell the user what is wrong

```kotlin
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber
import io.publicprojects.zimbabwe_national_registration_number.ErrorKind
import io.publicprojects.zimbabwe_national_registration_number.IdentifierException
import kotlin.test.*

fun message(error: ErrorKind): String = when (error) {
    ErrorKind.CHARACTERS -> "This number contains characters that are not allowed."
    ErrorKind.LENGTH -> "This number has the wrong number of characters."
    ErrorKind.CHECKSUM -> "This number looks mistyped: its check digit does not match."
    ErrorKind.DATE -> "The date of birth in this number is not a real date."
    ErrorKind.STRUCTURE -> "This number does not follow the issuing rules."
}

val error = ZimbabweNationalRegistrationNumber.validate("\u00a73-123456B78")
assertEquals("This number contains characters that are not allowed.", error?.let { message(it) })
```

### 3. Keep the validated value

```kotlin
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber
import io.publicprojects.zimbabwe_national_registration_number.ErrorKind
import io.publicprojects.zimbabwe_national_registration_number.IdentifierException
import kotlin.test.*

val id = ZimbabweNationalRegistrationNumber.parse("63-123456B78")
assertEquals("63123456B78", id.value)
assertEquals("stored 11 characters", "stored ${id.value.length} characters")
```

### 4. Normalize before storing

```kotlin
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber
import io.publicprojects.zimbabwe_national_registration_number.ErrorKind
import io.publicprojects.zimbabwe_national_registration_number.IdentifierException
import kotlin.test.*

assertEquals("63123456B78", ZimbabweNationalRegistrationNumber.compact("63-123456B78"))
```

### 5. Check many values at once

```kotlin
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber
import io.publicprojects.zimbabwe_national_registration_number.ErrorKind
import io.publicprojects.zimbabwe_national_registration_number.IdentifierException
import kotlin.test.*

val inputs = listOf("63-123456B78", "\u00a73-123456B78", "")
val accepted = inputs.filter { ZimbabweNationalRegistrationNumber.isValid(it) }
assertEquals(listOf("63-123456B78"), accepted)

val problems = inputs.mapNotNull { ZimbabweNationalRegistrationNumber.validate(it) }
assertEquals(2, problems.size)
```

### 6. Catch an invalid value

```kotlin
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber
import io.publicprojects.zimbabwe_national_registration_number.ErrorKind
import io.publicprojects.zimbabwe_national_registration_number.IdentifierException
import kotlin.test.*

val thrown = assertFailsWith<IdentifierException> { ZimbabweNationalRegistrationNumber.parse("\u00a73-123456B78") }
assertEquals(ErrorKind.CHARACTERS, thrown.kind)
assertNull(ZimbabweNationalRegistrationNumber.parseOrNull("\u00a73-123456B78"))
```

## Examples

Every row below is a test in this package.

| Input | Result |
|---|---|
| `63-123456B78` | `null` |
| `63123456B7` | `ErrorKind.LENGTH` |
| `63123456778` | `ErrorKind.STRUCTURE` |
| `63-123456C78` | `ErrorKind.CHECKSUM` |
| `70-128273H70` | `null` |
| `70-1282730L70` | `null` |
| `08-123456S08` | `null` |
| `§3-123456B78` | `ErrorKind.CHARACTERS` |

## Format

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The Registrar-General does not publish it; it is reconstructed from issued numbers.

## Validation rules

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is reconstructed from issued numbers, so a checksum failure deserves a second look.

The rules run in order, and the first one broken is reported:

| Kind | Meaning for this identifier | Example input |
|---|---|---|
| `ErrorKind.CHARACTERS` | a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol | `§3-123456B78` |
| `ErrorKind.LENGTH` | too few or too many characters once separators are removed | `63123456B7` |
| `ErrorKind.STRUCTURE` | a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued | `63123456778` |
| `ErrorKind.CHECKSUM` | the check digit or check letter does not match the rest of the number, which usually means a typing mistake | `63-123456C78` |

Nothing is repaired: a value is never trimmed, padded, re-cased or guessed. A value that breaks a
rule is reported, so the person who typed it can correct it.

## API

| Item | Purpose |
|---|---|
| `ZimbabweNationalRegistrationNumber.validate(value: String): ErrorKind?` | Check a value; on failure, name the rule it broke (`null` means valid). |
| `ZimbabweNationalRegistrationNumber.isValid(value: String): Boolean` | Check a value when only yes or no matters. |
| `ZimbabweNationalRegistrationNumber.compact(value: String): String` | The normalized form that is validated and stored. |
| `ZimbabweNationalRegistrationNumber` | A validated value: `parse` (throws), `parseOrNull`, `value`, `toString`, `equals`, `hashCode`, `compareTo`. |
| `ErrorKind` | `CHARACTERS`, `LENGTH`, `CHECKSUM`, `DATE`, `STRUCTURE`; `description` gives a fixed description. |
| `IdentifierException` | Thrown by `parse`; `kind` names the rule. Extends `IllegalArgumentException`. |

Parameters are non-null `String`s; a Java caller passing null gets a `NullPointerException`, a programming error rather than invalid data. Full documentation is in the KDoc.

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the KDoc and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** Compiled with all warnings as errors; `ZimbabweNationalRegistrationNumber` is a final, immutable class (a plain class rather than a value class, so that Java callers see ordinary, unmangled method names).
- **Same as Rust.** Results match the Rust crate `zimbabwe-national-registration-number` for every input.

## Privacy and security

A national identifier is personal data, and in many countries a sensitive one. Validate it where
it is entered; store it only where it is needed; keep it out of logs, URLs, analytics and error
messages. This package never logs, stores or transmits anything, and its errors carry no part
of the input.

## Limitations

- A valid value is well formed, not necessarily issued, current or belonging to the person who
  presents it. Only the issuing authority can confirm that.
- Only published rules are applied. The check digit is verified.
- Rules follow the scheme as documented in the references below; issuing practice can change.

## Development

```sh
mvn verify        # compile with all warnings (and -Wextra checks) as errors, then run the tests
```

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- [Specification](spec/index.md)
- Lily Design System `zimbabwe-national-registration-number-input` and `zimbabwe-national-registration-number-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
