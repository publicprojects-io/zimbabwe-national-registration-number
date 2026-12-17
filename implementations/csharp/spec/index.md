# Spec: National Registration Number (Zimbabwe) — C#

- **Package**: `PublicProjects.ZimbabweNationalRegistrationNumber`
- **Source**: [`src/PublicProjects.ZimbabweNationalRegistrationNumber/ZimbabweNationalRegistrationNumber.cs`](../src/PublicProjects.ZimbabweNationalRegistrationNumber/ZimbabweNationalRegistrationNumber.cs)
- **Status**: implemented
- **Twin**: the Rust crate `zimbabwe-national-registration-number`, whose spec has the same rules and worked examples
- **Rules source**: Lily Design System `zimbabwe-national-registration-number` components and validator; [National identification number](https://en.wikipedia.org/wiki/National_identification_number)

This file is the contract for the package and the source of truth. Where the code, the
XML documentation, the README or the tests disagree with it, this file wins: fix the other file, or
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

### `ZimbabweNationalRegistrationNumber.Compact(string value) : string`

- The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched.
- Total over strings; throws `ArgumentNullException` only for null.
- Idempotent: `Compact(Compact(x)) == Compact(x)`.

| Input | `compact` |
|---|---|
| `63-123456B78` | `63123456B78` |
| `63-123456C78` | `63123456C78` |
| `70-128273H70` | `70128273H70` |
| `70-1282730L70` | `701282730L70` |
| `08-123456S08` | `08123456S08` |

## Contract

### `ZimbabweNationalRegistrationNumber.Validate(string value) : ZimbabweNationalRegistrationNumberError?`

- Validates the compact form; therefore validating `x` and validating `compact(x)` agree.
- Rules: Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is reconstructed from issued numbers, so a checksum failure deserves a second look.
- The rules are tried in this order and the first broken is returned:

1. `ZimbabweNationalRegistrationNumberError.Characters`: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.
2. `ZimbabweNationalRegistrationNumberError.Length`: too few or too many characters once separators are removed.
3. `ZimbabweNationalRegistrationNumberError.Structure`: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.
4. `ZimbabweNationalRegistrationNumberError.Checksum`: the check digit or check letter does not match the rest of the number, which usually means a typing mistake.

- Nothing is repaired: no trimming to length, padding, re-casing or guessing.
- `null` means well formed, not issued.
- For every string, the result is the same as the Rust crate's `validate`
  (`Ok(())` ↔ `null`, `Err(Error::K)` ↔ `ZimbabweNationalRegistrationNumberError.K`).

- `ZimbabweNationalRegistrationNumber.IsValid(x)` is true exactly when `Validate(x)` is null; it is false for null.
- `ZimbabweNationalRegistrationNumber.Parse(x)` throws `ZimbabweNationalRegistrationNumberException` with `Error == e` exactly when `Validate(x) == e`; otherwise it holds `Compact(x)`.
- `ZimbabweNationalRegistrationNumber.TryParse(x, out id)` returns false exactly when `Parse` would throw.
- `Value` and `ToString()` give the compact form; equality and hashing compare it.
- The constructor is private; `default` holds an empty string and was never validated.

### Error kinds

| Kind | Description | Reachable in this package |
|---|---|---|
| `ZimbabweNationalRegistrationNumberError.Characters` | `characters that cannot appear in this identifier` | yes |
| `ZimbabweNationalRegistrationNumberError.Length` | `the wrong number of characters` | yes |
| `ZimbabweNationalRegistrationNumberError.Checksum` | `the check digit or check letter does not match` | yes |
| `ZimbabweNationalRegistrationNumberError.Date` | `an embedded date that is not a real calendar date` | no |
| `ZimbabweNationalRegistrationNumberError.Structure` | `a structural rule of the scheme is broken` | yes |

No error carries any part of the input.

## Worked examples

Each row is asserted by the package's tests, and by the Rust twin's.

| Input | Result |
|---|---|
| `63-123456B78` | `null` |
| `63123456B7` | `ZimbabweNationalRegistrationNumberError.Length` |
| `63123456778` | `ZimbabweNationalRegistrationNumberError.Structure` |
| `63-123456C78` | `ZimbabweNationalRegistrationNumberError.Checksum` |
| `70-128273H70` | `null` |
| `70-1282730L70` | `null` |
| `08-123456S08` | `null` |
| `§3-123456B78` | `ZimbabweNationalRegistrationNumberError.Characters` |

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
2. the code in `src/PublicProjects.ZimbabweNationalRegistrationNumber/ZimbabweNationalRegistrationNumber.cs`, and the Rust twin's;
3. the XML documentation and the README;
4. the tests, including the worked examples table above.

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- Lily Design System `zimbabwe-national-registration-number-input` and `zimbabwe-national-registration-number-view` component documentation.
