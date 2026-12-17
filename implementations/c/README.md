# zimbabwe-national-registration-number-with-c

Validate the **National Registration Number** of **Zimbabwe** in C.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The C twin of the Rust crate [`zimbabwe-national-registration-number`](https://github.com/publicprojects-io/zimbabwe-national-registration-number/tree/main/implementations/rust): same rules, same results.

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

Copy `include/zimbabwe_national_registration_number.h` and `src/zimbabwe_national_registration_number.c` into your project, or build the static library:

```sh
make            # build/libzimbabwe_national_registration_number.a
make test       # unit tests, worked examples, README examples, and a sanitizer run
```

or with CMake:

```sh
cmake -S . -B build/cmake && cmake --build build/cmake && ctest --test-dir build/cmake
```

The library needs a C11 compiler and nothing else: no allocation in the common case, no global state, no locale. Include it as `#include "zimbabwe_national_registration_number.h"`.

## Quick start

```c
#include "zimbabwe_national_registration_number.h"

/* A well-formed value passes. */
zimbabwe_national_registration_number_validate("63-123456B78"); /* ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_OK */
zimbabwe_national_registration_number_is_valid("63-123456B78"); /* true */

/* A malformed value fails with the rule it broke. */
zimbabwe_national_registration_number_validate("§3-123456B78"); /* ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_CHARACTERS */
```

## Tutorial

### 1. Validate what the user typed

```c
#include <assert.h>
#include "zimbabwe_national_registration_number.h"

void example_validate(void) {
    const char *typed = "63-123456B78";
    if (zimbabwe_national_registration_number_validate(typed) == ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_OK) {
        /* Accept the value. */
    }
    assert(zimbabwe_national_registration_number_is_valid(typed));
}
```

### 2. Tell the user what is wrong

```c
#include <assert.h>
#include <string.h>
#include "zimbabwe_national_registration_number.h"

static const char *message(zimbabwe_national_registration_number_result result) {
    switch (result) {
    case ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_OK:
        return "";
    case ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_CHARACTERS:
        return "This number contains characters that are not allowed.";
    case ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_LENGTH:
        return "This number has the wrong number of characters.";
    case ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_CHECKSUM:
        return "This number looks mistyped: its check digit does not match.";
    case ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_DATE:
        return "The date of birth in this number is not a real date.";
    case ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_STRUCTURE:
        return "This number does not follow the issuing rules.";
    }
    return "This number is not valid.";
}

void example_message(void) {
    assert(strcmp(message(zimbabwe_national_registration_number_validate("§3-123456B78")), "This number contains characters that are not allowed.") == 0);
}
```

### 3. Keep the validated value

```c
#include <assert.h>
#include <string.h>
#include "zimbabwe_national_registration_number.h"

void example_parse(void) {
    zimbabwe_national_registration_number_value id;
    if (zimbabwe_national_registration_number_parse("63-123456B78", &id) == ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_OK) {
        /* id.compact holds the compact form, ready to store. */
        assert(strcmp(id.compact, "63123456B78") == 0);
    }
}
```

### 4. Normalize before storing

```c
#include <assert.h>
#include <string.h>
#include "zimbabwe_national_registration_number.h"

void example_compact(void) {
    char out[64];
    /* Returns the length the compact form needs, like snprintf. */
    size_t needed = zimbabwe_national_registration_number_compact("63-123456B78", out, sizeof out);
    assert(needed < sizeof out);
    assert(strcmp(out, "63123456B78") == 0);
}
```

### 5. Check many values at once

```c
#include <assert.h>
#include "zimbabwe_national_registration_number.h"

void example_many(void) {
    const char *inputs[] = {"63-123456B78", "§3-123456B78", ""};
    size_t accepted = 0;
    size_t problems = 0;
    for (size_t i = 0; i < sizeof inputs / sizeof inputs[0]; i++) {
        if (zimbabwe_national_registration_number_is_valid(inputs[i])) {
            accepted++;
        } else {
            problems++;
        }
    }
    assert(accepted == 1 && problems == 2);
}
```

### 6. Describe an invalid value

```c
#include <assert.h>
#include <string.h>
#include "zimbabwe_national_registration_number.h"

void example_describe(void) {
    zimbabwe_national_registration_number_result result = zimbabwe_national_registration_number_validate("§3-123456B78");
    assert(result == ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_CHARACTERS);
    /* The description names the rule; it never contains any part of the input. */
    assert(strcmp(zimbabwe_national_registration_number_describe(result), "characters that cannot appear in this identifier") == 0);
}
```

## Examples

Every row below is a test in this package.

| Input | Result |
|---|---|
| `63-123456B78` | `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_OK` |
| `63123456B7` | `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_LENGTH` |
| `63123456778` | `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_STRUCTURE` |
| `63-123456C78` | `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_CHECKSUM` |
| `70-128273H70` | `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_OK` |
| `70-1282730L70` | `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_OK` |
| `08-123456S08` | `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_OK` |
| `§3-123456B78` | `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_CHARACTERS` |

## Format

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The Registrar-General does not publish it; it is reconstructed from issued numbers.

## Validation rules

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is reconstructed from issued numbers, so a checksum failure deserves a second look.

The rules run in order, and the first one broken is reported:

| Kind | Meaning for this identifier | Example input |
|---|---|---|
| `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_CHARACTERS` | a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol | `§3-123456B78` |
| `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_LENGTH` | too few or too many characters once separators are removed | `63123456B7` |
| `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_STRUCTURE` | a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued | `63123456778` |
| `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_CHECKSUM` | the check digit or check letter does not match the rest of the number, which usually means a typing mistake | `63-123456C78` |

Nothing is repaired: a value is never trimmed, padded, re-cased or guessed. A value that breaks a
rule is reported, so the person who typed it can correct it.

## API

| Item | Purpose |
|---|---|
| `zimbabwe_national_registration_number_result zimbabwe_national_registration_number_validate(const char *value)` | Check a value: `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_OK`, or the kind of the first rule it broke. |
| `bool zimbabwe_national_registration_number_is_valid(const char *value)` | Check a value when only yes or no matters. |
| `size_t zimbabwe_national_registration_number_compact(const char *value, char *out, size_t out_size)` | Write the normalized form that is validated and stored; returns the length it needs, like `snprintf`. |
| `zimbabwe_national_registration_number_validate_n`, `zimbabwe_national_registration_number_is_valid_n`, `zimbabwe_national_registration_number_compact_n` | The same, for a string given by pointer and length (which may hold NUL bytes). |
| `zimbabwe_national_registration_number_result zimbabwe_national_registration_number_parse(const char *value, zimbabwe_national_registration_number_value *out)` | Validate and keep the compact form in a `zimbabwe_national_registration_number_value`. |
| `const char *zimbabwe_national_registration_number_describe(zimbabwe_national_registration_number_result result)` | A short description of the rule, which never contains any part of the input. |
| `zimbabwe_national_registration_number_result` | `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_OK` (0), `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_CHARACTERS`, `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_LENGTH`, `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_CHECKSUM`, `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_DATE`, `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_STRUCTURE`. |

Every function is total over NUL-terminated strings, of any length and any bytes, and never reads or writes out of bounds. A `NULL` value is rejected as `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_CHARACTERS` (and compacts to the empty string). Every public symbol starts with `zimbabwe_national_registration_number_` or `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_`, so this library links together with the other libraries of its family. Full documentation is in the Doxygen comments of `include/zimbabwe_national_registration_number.h`.

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the Doxygen comments and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** Built with `-std=c11 -Wall -Wextra -Wpedantic -Werror -Wconversion -Wsign-conversion`, and tested under AddressSanitizer and UndefinedBehaviorSanitizer; byte-level ASCII tests, as the Rust crate's.
- **No allocation in the common case.** The compact form is built in a 256-byte stack buffer; only a compact form longer than that (far beyond any identifier) is built on the heap, so even a very long string gets exactly the Rust crate's answer.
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
make test    # unit tests, worked examples, README examples, sanitizer run
make clean
```

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- [Specification](spec/index.md)
- Lily Design System `zimbabwe-national-registration-number-input` and `zimbabwe-national-registration-number-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
