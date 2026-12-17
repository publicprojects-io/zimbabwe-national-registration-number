# zimbabwe-national-registration-number-with-go

Validate the **National Registration Number** of **Zimbabwe** in Go.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The Go twin of the Rust crate [`zimbabwe-national-registration-number`](https://github.com/publicprojects-io/zimbabwe-national-registration-number/tree/main/implementations/rust): same rules, same results.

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
go get github.com/publicprojects-io/zimbabwe-national-registration-number/implementations/go
```

The module needs Go 1.22 or later. Import it as `zimbabwe_national_registration_number "github.com/publicprojects-io/zimbabwe-national-registration-number/implementations/go"`.

## Quick start

```go
// A well-formed value passes.
zimbabwe_national_registration_number.Validate("63-123456B78") // nil
zimbabwe_national_registration_number.IsValid("63-123456B78") // true

// A malformed value fails with the rule it broke.
errors.Is(zimbabwe_national_registration_number.Validate("§3-123456B78"), zimbabwe_national_registration_number.Characters) // true
```

## Tutorial

### 1. Validate what the user typed

```go
package main

import (
	"fmt"

	zimbabwe_national_registration_number "github.com/publicprojects-io/zimbabwe-national-registration-number/implementations/go"
)

func main() {
	typed := "63-123456B78"
	if err := zimbabwe_national_registration_number.Validate(typed); err == nil {
		// Accept the value.
		fmt.Println("accepted")
	}
	// Output:
	// accepted
}
```

### 2. Tell the user what is wrong

```go
package main

import (
	"errors"
	"fmt"

	zimbabwe_national_registration_number "github.com/publicprojects-io/zimbabwe-national-registration-number/implementations/go"
)

func main() {
	message := func(err error) string {
		switch {
		case errors.Is(err, zimbabwe_national_registration_number.Characters):
			return "This number contains characters that are not allowed."
		case errors.Is(err, zimbabwe_national_registration_number.Length):
			return "This number has the wrong number of characters."
		case errors.Is(err, zimbabwe_national_registration_number.Checksum):
			return "This number looks mistyped: its check digit does not match."
		case errors.Is(err, zimbabwe_national_registration_number.Date):
			return "The date of birth in this number is not a real date."
		case errors.Is(err, zimbabwe_national_registration_number.Structure):
			return "This number does not follow the issuing rules."
		}
		return "This number is not valid."
	}

	fmt.Println(message(zimbabwe_national_registration_number.Validate("§3-123456B78")))
	// Output:
	// This number contains characters that are not allowed.
}
```

### 3. Keep the validated value

```go
package main

import (
	"fmt"

	zimbabwe_national_registration_number "github.com/publicprojects-io/zimbabwe-national-registration-number/implementations/go"
)

func main() {
	id, err := zimbabwe_national_registration_number.Parse("63-123456B78")
	if err != nil {
		panic(err)
	}
	fmt.Println(id)
	fmt.Printf("stored %d characters\n", len(id.String()))
	// Output:
	// 63123456B78
	// stored 11 characters
}
```

### 4. Normalize before storing

```go
package main

import (
	"fmt"

	zimbabwe_national_registration_number "github.com/publicprojects-io/zimbabwe-national-registration-number/implementations/go"
)

func main() {
	fmt.Println(zimbabwe_national_registration_number.Compact("63-123456B78"))
	// Output:
	// 63123456B78
}
```

### 5. Check many values at once

```go
package main

import (
	"fmt"

	zimbabwe_national_registration_number "github.com/publicprojects-io/zimbabwe-national-registration-number/implementations/go"
)

func main() {
	inputs := []string{"63-123456B78", "§3-123456B78", ""}
	var accepted []string
	problems := 0
	for _, value := range inputs {
		if zimbabwe_national_registration_number.IsValid(value) {
			accepted = append(accepted, value)
		} else {
			problems++
		}
	}
	fmt.Println(len(accepted), problems)
	// Output:
	// 1 2
}
```

### 6. Catch an invalid value

```go
package main

import (
	"errors"
	"fmt"

	zimbabwe_national_registration_number "github.com/publicprojects-io/zimbabwe-national-registration-number/implementations/go"
)

func main() {
	_, err := zimbabwe_national_registration_number.Parse("§3-123456B78")
	var kind zimbabwe_national_registration_number.ErrorKind
	fmt.Println(errors.As(err, &kind), kind == zimbabwe_national_registration_number.Characters)
	fmt.Println(err)
	// Output:
	// true true
	// characters that cannot appear in this identifier
}
```

## Examples

Every row below is a test in this package.

| Input | Result |
|---|---|
| `63-123456B78` | `nil` |
| `63123456B7` | `zimbabwe_national_registration_number.Length` |
| `63123456778` | `zimbabwe_national_registration_number.Structure` |
| `63-123456C78` | `zimbabwe_national_registration_number.Checksum` |
| `70-128273H70` | `nil` |
| `70-1282730L70` | `nil` |
| `08-123456S08` | `nil` |
| `§3-123456B78` | `zimbabwe_national_registration_number.Characters` |

## Format

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The Registrar-General does not publish it; it is reconstructed from issued numbers.

## Validation rules

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is reconstructed from issued numbers, so a checksum failure deserves a second look.

The rules run in order, and the first one broken is reported:

| Kind | Meaning for this identifier | Example input |
|---|---|---|
| `Characters` | a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol | `§3-123456B78` |
| `Length` | too few or too many characters once separators are removed | `63123456B7` |
| `Structure` | a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued | `63123456778` |
| `Checksum` | the check digit or check letter does not match the rest of the number, which usually means a typing mistake | `63-123456C78` |

Nothing is repaired: a value is never trimmed, padded, re-cased or guessed. A value that breaks a
rule is reported, so the person who typed it can correct it.

## API

| Item | Purpose |
|---|---|
| `Validate(value string) error` | Check a value; on failure, return the `ErrorKind` of the rule it broke. |
| `IsValid(value string) bool` | Check a value when only yes or no matters. |
| `Compact(value string) string` | The normalized form that is validated and stored. |
| `ZimbabweNationalRegistrationNumber` | A validated value: `Parse` (returns an error), `String`, `MarshalText`, `UnmarshalText`; comparable with `==`. |
| `ErrorKind` | `Characters`, `Length`, `Checksum`, `Date`, `Structure`; implements `error`, so `errors.Is` and `errors.As` work. |

Every exported function is total over strings: none panics. Full documentation is in the Go doc comments (`go doc`).

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the Go doc comments and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** `go vet` clean; byte-level ASCII tests, as the Rust crate's.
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
go test ./...   # unit tests, worked examples and the README examples
go vet ./...
```

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- [Specification](spec/index.md)
- Lily Design System `zimbabwe-national-registration-number-input` and `zimbabwe-national-registration-number-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
