# zimbabwe-national-registration-number-with-java

Validate the **National Registration Number** of **Zimbabwe** in Java.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The Java twin of the Rust crate [`zimbabwe-national-registration-number`](https://github.com/publicprojects-io/zimbabwe-national-registration-number/tree/main/implementations/rust): same rules, same results.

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

Maven:

```xml
<dependency>
  <groupId>io.publicprojects</groupId>
  <artifactId>zimbabwe-national-registration-number-with-java</artifactId>
  <version>0.1.0</version>
</dependency>
```

Gradle:

```kotlin
implementation("io.publicprojects:zimbabwe-national-registration-number-with-java:0.1.0")
```

The package needs Java 17 or later. Its Java package is `io.publicprojects.zimbabwe_national_registration_number` (the JPMS module has the same name), so it can be used alongside the other identifier packages of this family.

## Quick start

```java
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber;

// A well-formed value passes.
ZimbabweNationalRegistrationNumber.validate("63-123456B78"); // Optional.empty
ZimbabweNationalRegistrationNumber.isValid("63-123456B78"); // true

// A malformed value fails with the rule it broke.
ZimbabweNationalRegistrationNumber.validate("\u00a73-123456B78"); // Optional[CHARACTERS]
```

## Tutorial

### 1. Validate what the user typed

```java
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber;
import io.publicprojects.zimbabwe_national_registration_number.ErrorKind;
import io.publicprojects.zimbabwe_national_registration_number.IdentifierException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

String typed = "63-123456B78";
if (ZimbabweNationalRegistrationNumber.validate(typed).isEmpty()) {
    // Accept the value.
}
assertTrue(ZimbabweNationalRegistrationNumber.isValid(typed));
```

### 2. Tell the user what is wrong

```java
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber;
import io.publicprojects.zimbabwe_national_registration_number.ErrorKind;
import io.publicprojects.zimbabwe_national_registration_number.IdentifierException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

java.util.function.Function<ErrorKind, String> message = error -> switch (error) {
        case CHARACTERS -> "This number contains characters that are not allowed.";
        case LENGTH -> "This number has the wrong number of characters.";
        case CHECKSUM -> "This number looks mistyped: its check digit does not match.";
        case DATE -> "The date of birth in this number is not a real date.";
        case STRUCTURE -> "This number does not follow the issuing rules.";
};

Optional<ErrorKind> error = ZimbabweNationalRegistrationNumber.validate("\u00a73-123456B78");
assertEquals("This number contains characters that are not allowed.", error.map(message).orElse(""));
```

### 3. Keep the validated value

```java
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber;
import io.publicprojects.zimbabwe_national_registration_number.ErrorKind;
import io.publicprojects.zimbabwe_national_registration_number.IdentifierException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

ZimbabweNationalRegistrationNumber id = ZimbabweNationalRegistrationNumber.parse("63-123456B78");
assertEquals("63123456B78", id.value());
assertEquals("stored 11 characters", "stored " + id.value().length() + " characters");
```

### 4. Normalize before storing

```java
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber;
import io.publicprojects.zimbabwe_national_registration_number.ErrorKind;
import io.publicprojects.zimbabwe_national_registration_number.IdentifierException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

assertEquals("63123456B78", ZimbabweNationalRegistrationNumber.compact("63-123456B78"));
```

### 5. Check many values at once

```java
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber;
import io.publicprojects.zimbabwe_national_registration_number.ErrorKind;
import io.publicprojects.zimbabwe_national_registration_number.IdentifierException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

List<String> inputs = List.of("63-123456B78", "\u00a73-123456B78", "");
List<String> accepted = inputs.stream().filter(ZimbabweNationalRegistrationNumber::isValid).toList();
assertEquals(List.of("63-123456B78"), accepted);

long problems = inputs.stream().map(ZimbabweNationalRegistrationNumber::validate).filter(Optional::isPresent).count();
assertEquals(2, problems);
```

### 6. Catch an invalid value

```java
import io.publicprojects.zimbabwe_national_registration_number.ZimbabweNationalRegistrationNumber;
import io.publicprojects.zimbabwe_national_registration_number.ErrorKind;
import io.publicprojects.zimbabwe_national_registration_number.IdentifierException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

IdentifierException thrown = assertThrows(IdentifierException.class, () -> ZimbabweNationalRegistrationNumber.parse("\u00a73-123456B78"));
assertEquals(ErrorKind.CHARACTERS, thrown.kind());
assertTrue(ZimbabweNationalRegistrationNumber.tryParse("\u00a73-123456B78").isEmpty());
```

## Examples

Every row below is a test in this package.

| Input | Result |
|---|---|
| `63-123456B78` | `Optional.empty()` |
| `63123456B7` | `Optional.of(ErrorKind.LENGTH)` |
| `63123456778` | `Optional.of(ErrorKind.STRUCTURE)` |
| `63-123456C78` | `Optional.of(ErrorKind.CHECKSUM)` |
| `70-128273H70` | `Optional.empty()` |
| `70-1282730L70` | `Optional.empty()` |
| `08-123456S08` | `Optional.empty()` |
| `§3-123456B78` | `Optional.of(ErrorKind.CHARACTERS)` |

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
| `ZimbabweNationalRegistrationNumber.validate(String) : Optional<ErrorKind>` | Check a value; on failure, name the rule it broke. |
| `ZimbabweNationalRegistrationNumber.isValid(String) : boolean` | Check a value when only yes or no matters. |
| `ZimbabweNationalRegistrationNumber.compact(String) : String` | The normalized form that is validated and stored. |
| `ZimbabweNationalRegistrationNumber` | A validated value: `parse` (throws), `tryParse` (returns `Optional`), `value`, `toString`, `equals`, `hashCode`, `compareTo`. |
| `ErrorKind` | `CHARACTERS`, `LENGTH`, `CHECKSUM`, `DATE`, `STRUCTURE`; `description()` gives a fixed description. |
| `IdentifierException` | Thrown by `parse`; `kind()` names the rule. Extends `IllegalArgumentException`. |

A null string is a programming error, not invalid data: every method throws `NullPointerException` for it. Full documentation is in the Javadoc.

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the Javadoc and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** Compiled with `-Xlint:all -Werror`; the class is final and immutable.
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
mvn verify        # compile with all lint warnings as errors, then run the tests
mvn javadoc:javadoc
```

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- [Specification](spec/index.md)
- Lily Design System `zimbabwe-national-registration-number-input` and `zimbabwe-national-registration-number-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
