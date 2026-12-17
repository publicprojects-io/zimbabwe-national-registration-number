# zimbabwe-national-registration-number-with-ruby

Validate the **National Registration Number** of **Zimbabwe** in Ruby.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The Ruby twin of the Rust crate [`zimbabwe-national-registration-number`](https://github.com/publicprojects-io/zimbabwe-national-registration-number/tree/main/implementations/rust): same rules, same results.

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
gem install publicprojects-zimbabwe-national-registration-number
```

Or in a Gemfile:

```ruby
gem "publicprojects-zimbabwe-national-registration-number"
```

The gem needs Ruby 3.0 or later and has no dependencies. Load it with `require "publicprojects/zimbabwe_national_registration_number"`; everything lives in the module `PublicProjects::ZimbabweNationalRegistrationNumber`, so gems of this family can be loaded together.

## Quick start

```ruby
require "publicprojects/zimbabwe_national_registration_number"

# A well-formed value passes.
PublicProjects::ZimbabweNationalRegistrationNumber.validate("63-123456B78") # => nil
PublicProjects::ZimbabweNationalRegistrationNumber.valid?("63-123456B78") # => true

# A malformed value fails with the rule it broke.
PublicProjects::ZimbabweNationalRegistrationNumber.validate("§3-123456B78") # => :characters
```

## Tutorial

### 1. Validate what the user typed

```ruby
require "publicprojects/zimbabwe_national_registration_number"

typed = "63-123456B78"
PublicProjects::ZimbabweNationalRegistrationNumber.validate(typed) # => nil
PublicProjects::ZimbabweNationalRegistrationNumber.valid?(typed) # => true
```

### 2. Tell the user what is wrong

```ruby
require "publicprojects/zimbabwe_national_registration_number"

messages = {
  characters: "This number contains characters that are not allowed.",
  length: "This number has the wrong number of characters.",
  checksum: "This number looks mistyped: its check digit does not match.",
  date: "The date of birth in this number is not a real date.",
  structure: "This number does not follow the issuing rules."
}

error = PublicProjects::ZimbabweNationalRegistrationNumber.validate("§3-123456B78")
error # => :characters
messages.fetch(error) # => "This number contains characters that are not allowed."
```

### 3. Keep the validated value

```ruby
require "publicprojects/zimbabwe_national_registration_number"

number = PublicProjects::ZimbabweNationalRegistrationNumber::Identifier.parse("63-123456B78")
number.value # => "63123456B78"
number.to_s # => "63123456B78"
"stored #{number.value.length} characters" # => "stored 11 characters"
```

### 4. Normalize before storing

```ruby
require "publicprojects/zimbabwe_national_registration_number"

PublicProjects::ZimbabweNationalRegistrationNumber.compact("63-123456B78") # => "63123456B78"
```

### 5. Check many values at once

```ruby
require "publicprojects/zimbabwe_national_registration_number"

inputs = ["63-123456B78", "§3-123456B78", ""]
inputs.select { |value| PublicProjects::ZimbabweNationalRegistrationNumber.valid?(value) } # => ["63-123456B78"]
inputs.count { |value| PublicProjects::ZimbabweNationalRegistrationNumber.validate(value) } # => 2
```

### 6. Catch an invalid value

```ruby
require "publicprojects/zimbabwe_national_registration_number"

error =
  begin
    PublicProjects::ZimbabweNationalRegistrationNumber::Identifier.parse("§3-123456B78")
  rescue PublicProjects::ZimbabweNationalRegistrationNumber::Error => e
    e
  end
error.kind # => :characters
error.message # => "characters that cannot appear in this identifier"
PublicProjects::ZimbabweNationalRegistrationNumber.describe(:characters) # => "characters that cannot appear in this identifier"

PublicProjects::ZimbabweNationalRegistrationNumber::Identifier.try_parse("§3-123456B78") # => nil
```

## Examples

Every row below is a test in this package.

| Input | Result |
|---|---|
| `63-123456B78` | `nil` |
| `63123456B7` | `:length` |
| `63123456778` | `:structure` |
| `63-123456C78` | `:checksum` |
| `70-128273H70` | `nil` |
| `70-1282730L70` | `nil` |
| `08-123456S08` | `nil` |
| `§3-123456B78` | `:characters` |

## Format

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The Registrar-General does not publish it; it is reconstructed from issued numbers.

## Validation rules

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is reconstructed from issued numbers, so a checksum failure deserves a second look.

The rules run in order, and the first one broken is reported:

| Kind | Meaning for this identifier | Example input |
|---|---|---|
| `:characters` | a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol | `§3-123456B78` |
| `:length` | too few or too many characters once separators are removed | `63123456B7` |
| `:structure` | a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued | `63123456778` |
| `:checksum` | the check digit or check letter does not match the rest of the number, which usually means a typing mistake | `63-123456C78` |

Nothing is repaired: a value is never trimmed, padded, re-cased or guessed. A value that breaks a
rule is reported, so the person who typed it can correct it.

## API

| Item | Purpose |
|---|---|
| `PublicProjects::ZimbabweNationalRegistrationNumber.validate(value) -> Symbol or nil` | Check a value; on failure, name the rule it broke. |
| `PublicProjects::ZimbabweNationalRegistrationNumber.valid?(value) -> true or false` | Check a value when only yes or no matters. |
| `PublicProjects::ZimbabweNationalRegistrationNumber.compact(value) -> String` | The normalized form that is validated and stored. |
| `PublicProjects::ZimbabweNationalRegistrationNumber.describe(kind) -> String` | A fixed description of an error kind. |
| `PublicProjects::ZimbabweNationalRegistrationNumber::Identifier` | A validated, frozen value: `.parse(value)` or `.new(value)` (raise `Error`), `.try_parse(value)` (returns `nil`), `#value`, `#to_s`; `==`, `eql?`, `hash` and `<=>` use the compact form. |
| `PublicProjects::ZimbabweNationalRegistrationNumber::Error` | Raised by `parse`; `#kind` names the rule (`:characters`, `:length`, `:checksum`, `:date`, `:structure`). Subclass of `ArgumentError`. |
| `PublicProjects::ZimbabweNationalRegistrationNumber::KINDS` | The five error kinds, in order. |

A value that is not a `String` is a programming error, not invalid data: every function raises `TypeError` for it. Input is read as UTF-8: a string in another encoding is converted, and invalid bytes never raise (they are reported as `:characters` like any other character outside the scheme). Full documentation is in the YARD comments (`yard doc`).

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the YARD documentation comments and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** Warning-free under `ruby -w`; frozen string literals; ASCII-only character tests (explicit ranges such as `[0-9]`, never `[[:digit:]]`, which accepts other scripts), as the Rust crate's byte tests.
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
rake test               # unit tests, worked examples and the README examples
ruby -wc lib/**/*.rb     # syntax and warnings
gem build *.gemspec
```

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- [Specification](spec/index.md)
- Lily Design System `zimbabwe-national-registration-number-input` and `zimbabwe-national-registration-number-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
