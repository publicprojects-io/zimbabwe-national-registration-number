# Spec: National Registration Number (Zimbabwe) — Swift

- **Package**: `zimbabwe-national-registration-number-with-swift`
- **Source**: [`Sources/PublicProjectsZimbabweNationalRegistrationNumber/ZimbabweNationalRegistrationNumber.swift`](../Sources/PublicProjectsZimbabweNationalRegistrationNumber/ZimbabweNationalRegistrationNumber.swift)
- **Status**: implemented
- **Twin**: the Rust crate `zimbabwe-national-registration-number`, whose spec has the same rules and worked examples
- **Rules source**: Lily Design System `zimbabwe-national-registration-number` components and validator; [National identification number](https://en.wikipedia.org/wiki/National_identification_number)

This file is the contract for the package and the source of truth. Where the code, the
Swift doc comments, the README or the tests disagree with it, this file wins: fix the other file, or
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

### `ZimbabweNationalRegistrationNumber.compact(_ value: String) -> String`

- The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched.
- Total over strings; never traps.
- Idempotent: `compact(compact(x)) == compact(x)`.

| Input | `compact` |
|---|---|
| `63-123456B78` | `63123456B78` |
| `63-123456C78` | `63123456C78` |
| `70-128273H70` | `70128273H70` |
| `70-1282730L70` | `701282730L70` |
| `08-123456S08` | `08123456S08` |

## Contract

### `ZimbabweNationalRegistrationNumber.validate(_ value: String) -> ErrorKind?`

- Validates the compact form; therefore validating `x` and validating `compact(x)` agree.
- Rules: Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is reconstructed from issued numbers, so a checksum failure deserves a second look.
- The rules are tried in this order and the first broken is returned:

1. `.characters`: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.
2. `.length`: too few or too many characters once separators are removed.
3. `.structure`: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.
4. `.checksum`: the check digit or check letter does not match the rest of the number, which usually means a typing mistake.

- Nothing is repaired: no trimming to length, padding, re-casing or guessing.
- `nil` means well formed, not issued.
- For every string, the result is the same as the Rust crate's `validate`
  (`Ok(())` ↔ `nil`, `Err(Error::K)` ↔ `ErrorKind.k`, whose `rawValue` is `"K"`).

- `validate` returns either `nil` or an `ErrorKind`.
- `isValid(x)` is true exactly when `validate(x)` is `nil`.
- `parse(x)` throws `e` exactly when `validate(x)` returns `e`; otherwise it returns a `ZimbabweNationalRegistrationNumber` holding `compact(x)`. `ZimbabweNationalRegistrationNumber(x)` is `nil` exactly when `parse(x)` throws.
- `ZimbabweNationalRegistrationNumber.value` and `description` give the compact form; encoding writes it as a single string and decoding validates as `parse` does; two values are equal when the UTF-8 bytes of their compact forms are equal, and order by those bytes.

### Error kinds

| Kind | Description | Reachable in this package |
|---|---|---|
| `.characters` | `characters that cannot appear in this identifier` | yes |
| `.length` | `the wrong number of characters` | yes |
| `.checksum` | `the check digit or check letter does not match` | yes |
| `.date` | `an embedded date that is not a real calendar date` | no |
| `.structure` | `a structural rule of the scheme is broken` | yes |

No error carries any part of the input.

## Worked examples

Each row is asserted by the package's tests, and by the Rust twin's.

| Input | Result |
|---|---|
| `63-123456B78` | `nil` |
| `63123456B7` | `.length` |
| `63123456778` | `.structure` |
| `63-123456C78` | `.checksum` |
| `70-128273H70` | `nil` |
| `70-1282730L70` | `nil` |
| `08-123456S08` | `nil` |
| `§3-123456B78` | `.characters` |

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
2. the code in `Sources/PublicProjectsZimbabweNationalRegistrationNumber/ZimbabweNationalRegistrationNumber.swift`, and the Rust twin's;
3. the Swift doc comments and the README;
4. the tests, including the worked examples table above.

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- Lily Design System `zimbabwe-national-registration-number-input` and `zimbabwe-national-registration-number-view` component documentation.
