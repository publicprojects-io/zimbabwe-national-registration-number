# PublicProjects.ZimbabweNationalRegistrationNumber

Validate the **National Registration Number** of **Zimbabwe** in C#.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The C# twin of the Rust crate [`zimbabwe-national-registration-number`](https://github.com/publicprojects-io/zimbabwe-national-registration-number/tree/main/implementations/rust): same rules, same results.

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

```sh
dotnet add package PublicProjects.ZimbabweNationalRegistrationNumber
```

The package targets .NET 8 or later. Everything is in the `PublicProjects` namespace, under names unique to this identifier, so it can be used alongside the other identifier packages of this family.

## Quick start

```csharp
using PublicProjects;

// A well-formed value passes.
ZimbabweNationalRegistrationNumber.Validate("63-123456B78"); // null
ZimbabweNationalRegistrationNumber.IsValid("63-123456B78"); // true

// A malformed value fails with the rule it broke.
ZimbabweNationalRegistrationNumber.Validate("\u00a73-123456B78"); // ZimbabweNationalRegistrationNumberError.Characters
```

## Tutorial

### 1. Validate what the user typed

```csharp
using PublicProjects;
using Xunit;

var typed = "63-123456B78";
if (ZimbabweNationalRegistrationNumber.Validate(typed) is null)
{
    // Accept the value.
}
Assert.True(ZimbabweNationalRegistrationNumber.IsValid(typed));
```

### 2. Tell the user what is wrong

```csharp
using PublicProjects;
using Xunit;

static string Message(ZimbabweNationalRegistrationNumberError error) => error switch
{
        ZimbabweNationalRegistrationNumberError.Characters => "This number contains characters that are not allowed.",
        ZimbabweNationalRegistrationNumberError.Length => "This number has the wrong number of characters.",
        ZimbabweNationalRegistrationNumberError.Checksum => "This number looks mistyped: its check digit does not match.",
        ZimbabweNationalRegistrationNumberError.Date => "The date of birth in this number is not a real date.",
        ZimbabweNationalRegistrationNumberError.Structure => "This number does not follow the issuing rules.",
    _ => "This number is not valid.",
};

var error = ZimbabweNationalRegistrationNumber.Validate("\u00a73-123456B78");
Assert.Equal("This number contains characters that are not allowed.", error is { } e ? Message(e) : "");
```

### 3. Keep the validated value

```csharp
using PublicProjects;
using Xunit;

static string Record(ZimbabweNationalRegistrationNumber id) => $"stored {id.Value.Length} characters";

var id = ZimbabweNationalRegistrationNumber.Parse("63-123456B78");
Assert.Equal("63123456B78", id.Value);
Assert.Equal("stored 11 characters", Record(id));
```

### 4. Normalize before storing

```csharp
using PublicProjects;
using Xunit;

Assert.Equal("63123456B78", ZimbabweNationalRegistrationNumber.Compact("63-123456B78"));
```

### 5. Check many values at once

```csharp
using PublicProjects;
using Xunit;

string[] inputs = ["63-123456B78", "\u00a73-123456B78", ""];
var accepted = inputs.Where(ZimbabweNationalRegistrationNumber.IsValid).ToArray();
Assert.Equal(new[] { "63-123456B78" }, accepted);

var problems = inputs.Select(ZimbabweNationalRegistrationNumber.Validate).Where(error => error is not null).ToArray();
Assert.Equal(2, problems.Length);
```

### 6. Catch an invalid value

```csharp
using PublicProjects;
using Xunit;

var thrown = Assert.Throws<ZimbabweNationalRegistrationNumberException>(() => ZimbabweNationalRegistrationNumber.Parse("\u00a73-123456B78"));
Assert.Equal(ZimbabweNationalRegistrationNumberError.Characters, thrown.Error);
Assert.False(ZimbabweNationalRegistrationNumber.TryParse("\u00a73-123456B78", out _));
```

## Examples

Every row below is a test in this package.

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

## Format

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The Registrar-General does not publish it; it is reconstructed from issued numbers.

## Validation rules

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is reconstructed from issued numbers, so a checksum failure deserves a second look.

The rules run in order, and the first one broken is reported:

| Kind | Meaning for this identifier | Example input |
|---|---|---|
| `ZimbabweNationalRegistrationNumberError.Characters` | a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol | `§3-123456B78` |
| `ZimbabweNationalRegistrationNumberError.Length` | too few or too many characters once separators are removed | `63123456B7` |
| `ZimbabweNationalRegistrationNumberError.Structure` | a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued | `63123456778` |
| `ZimbabweNationalRegistrationNumberError.Checksum` | the check digit or check letter does not match the rest of the number, which usually means a typing mistake | `63-123456C78` |

Nothing is repaired: a value is never trimmed, padded, re-cased or guessed. A value that breaks a
rule is reported, so the person who typed it can correct it.

## API

| Item | Purpose |
|---|---|
| `ZimbabweNationalRegistrationNumber.Validate(string) : ZimbabweNationalRegistrationNumberError?` | Check a value; on failure, name the rule it broke. |
| `ZimbabweNationalRegistrationNumber.IsValid(string?) : bool` | Check a value when only yes or no matters. |
| `ZimbabweNationalRegistrationNumber.Compact(string) : string` | The normalized form that is validated and stored. |
| `ZimbabweNationalRegistrationNumber` | A validated value: `Parse` (throws), `TryParse`, `Value`, `ToString`, equality; implements `IParsable`. |
| `ZimbabweNationalRegistrationNumberError` | `Characters`, `Length`, `Checksum`, `Date`, `Structure`. |
| `ZimbabweNationalRegistrationNumber.Describe(ZimbabweNationalRegistrationNumberError) : string` | A fixed description of each error kind. |
| `ZimbabweNationalRegistrationNumberException` | Thrown by `Parse`; `Error` names the rule. Extends `FormatException`. |

A null string is a programming error, not invalid data: `Validate`, `Compact` and `Parse` throw `ArgumentNullException`, while `IsValid` and `TryParse` return false. Full documentation is in the XML documentation comments.

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the XML documentation and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** Nullable reference types, warnings as errors, and the recommended .NET analyzers; trimming- and AOT-compatible.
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
dotnet test     # unit tests, worked examples and the README examples
dotnet pack -c Release
```

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- [Specification](spec/index.md)
- Lily Design System `zimbabwe-national-registration-number-input` and `zimbabwe-national-registration-number-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
