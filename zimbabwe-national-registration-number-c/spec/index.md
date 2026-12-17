# Spec: National Registration Number (Zimbabwe) — C

- **Package**: `zimbabwe-national-registration-number-with-c`
- **Source**: [`src/zimbabwe_national_registration_number.c`](../src/zimbabwe_national_registration_number.c)
- **Status**: implemented
- **Twin**: the Rust crate `zimbabwe-national-registration-number`, whose spec has the same rules and worked examples
- **Rules source**: Lily Design System `zimbabwe-national-registration-number` components and validator; [National identification number](https://en.wikipedia.org/wiki/National_identification_number)

This file is the contract for the package and the source of truth. Where the code, the
Doxygen comments, the README or the tests disagree with it, this file wins: fix the other file, or
change this spec on purpose and bring the others, and the Rust twin, into line in the same change.

## Identifier

| | |
|---|---|
| Country | Zimbabwe |
| ISO 3166 code | `ZW` |
| Identifier | National Registration Number |
| Native name | National Registration Number |
| Check digit | yes |

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The Registrar-General does not publish it; it is reconstructed from issued numbers.

Where a person finds it: Printed on the Zimbabwean national identity card (metal or plastic) and birth certificate, and on the voters' roll.

## Format

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The Registrar-General does not publish it; it is reconstructed from issued numbers.

## Normalization

### `size_t zimbabwe_national_registration_number_compact(const char *value, char *out, size_t out_size)`

- The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched.
- Total over strings; `NULL` compacts to the empty string; returns the full length and writes at most `out_size` bytes, NUL included.
- Idempotent: `compact(compact(x)) == compact(x)`.

| Input | `compact` |
|---|---|
| `63-123456B78` | `63123456B78` |
| `63-123456C78` | `63123456C78` |
| `70-128273H70` | `70128273H70` |
| `70-1282730L70` | `701282730L70` |
| `08-123456S08` | `08123456S08` |

## Contract

### `zimbabwe_national_registration_number_result zimbabwe_national_registration_number_validate(const char *value)`

- Validates the compact form; therefore validating `x` and validating `compact(x)` agree.
- Rules: Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is reconstructed from issued numbers, so a checksum failure deserves a second look.
- The rules are tried in this order and the first broken is returned:

1. `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_CHARACTERS`: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.
2. `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_LENGTH`: too few or too many characters once separators are removed.
3. `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_STRUCTURE`: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.
4. `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_CHECKSUM`: the check digit or check letter does not match the rest of the number, which usually means a typing mistake.

- Nothing is repaired: no trimming to length, padding, re-casing or guessing.
- `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_OK` means well formed, not issued.
- For every string, the result is the same as the Rust crate's `validate`
  (`Ok(())` ↔ `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_OK`, `Err(Error::K)` ↔ `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_K`).

- `zimbabwe_national_registration_number_validate` returns `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_OK` (zero) or exactly one of the five error kinds; `NULL` gives `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_CHARACTERS`.
- `zimbabwe_national_registration_number_is_valid(x)` is true exactly when `zimbabwe_national_registration_number_validate(x)` is `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_OK`.
- `zimbabwe_national_registration_number_compact(x, out, size)` returns the length of the compact form and, when `out` is not `NULL` and `size` is not zero, writes as much of it as fits followed by a NUL (as `snprintf` does); `out` may be `NULL` (then nothing is written).
- `zimbabwe_national_registration_number_parse(x, &v)` returns what `zimbabwe_national_registration_number_validate(x)` returns; on `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_OK`, `v.compact` holds the compact form, otherwise the empty string.
- `zimbabwe_national_registration_number_describe(k)` returns the fixed description of `k`, the same text as the Rust crate's `Display`.

### Error kinds

| Kind | Description | Reachable in this package |
|---|---|---|
| `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_CHARACTERS` | `characters that cannot appear in this identifier` | yes |
| `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_LENGTH` | `the wrong number of characters` | yes |
| `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_CHECKSUM` | `the check digit or check letter does not match` | yes |
| `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_DATE` | `an embedded date that is not a real calendar date` | no |
| `ZIMBABWE_NATIONAL_REGISTRATION_NUMBER_STRUCTURE` | `a structural rule of the scheme is broken` | yes |

No error carries any part of the input.

## Worked examples

Each row is asserted by the package's tests, and by the Rust twin's.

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

## Invariants

- Pure: no I/O, no global state, no locale; the same input always gives the same result.
- Total: no string makes validation fail with anything other than an error kind, including empty
  strings, multi-byte characters at any position and strings of any length.
- No runtime dependencies, no code shared with other packages.
- Errors never echo the input.

## Out of scope

- Whether the identifier was issued, is current, or belongs to a particular person.
- Formatting an identifier for display with separators.
- Other identifiers issued by the same authority with a different shape.

## Change workflow

A change to a rule, a signature or an error condition updates, together and in the same change:

1. this file, and the Rust twin's spec;
2. the code in `src/zimbabwe_national_registration_number.c`, and the Rust twin's;
3. the Doxygen comments and the README;
4. the tests, including the worked examples table above.

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- Lily Design System `zimbabwe-national-registration-number-input` and `zimbabwe-national-registration-number-view` component documentation.
