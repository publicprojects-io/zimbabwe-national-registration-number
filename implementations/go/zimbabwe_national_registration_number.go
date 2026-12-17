// Package zimbabwe_national_registration_number validates the National Registration Number of
// Zimbabwe (National Registration Number).
//
// Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a
// six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the
// office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The
// Registrar-General does not publish it; it is reconstructed from issued numbers.
//
// Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a
// six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the
// office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is
// Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is
// reconstructed from issued numbers, so a checksum failure deserves a second look.
//
// The rules are tried in order and the first one broken is reported:
//
//   - Characters: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.
//   - Length: too few or too many characters once separators are removed.
//   - Structure: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.
//   - Checksum: the check digit or check letter does not match the rest of the number, which usually means a typing mistake.
//
// Nothing is repaired: a value is never trimmed to length, padded, re-cased or guessed. A value
// that passes is well formed; it does not prove that the identifier was issued.
//
// This module is the Go twin of the Rust crate zimbabwe-national-registration-number: same rules,
// same error kinds, same worked examples. The contract is in spec/index.md.
package zimbabwe_national_registration_number

// ErrorKind is why an identifier failed validation: which rule it broke. It implements error,
// and its message never contains any part of the input, so it is safe to log. The kinds are the
// same in every identifier module of this family, and match the Rust crates' Error variants.
type ErrorKind int

// none is the internal "no rule broken" result of the validator; Validate turns it into nil.
const none ErrorKind = -1

const (
	// Characters: Characters that cannot appear in this identifier. For this identifier: a character
	// outside the identifier's alphabet, such as a letter where only digits belong, a lower-case
	// letter, or a symbol.
	Characters ErrorKind = iota

	// Length: The wrong number of characters. For this identifier: too few or too many characters once
	// separators are removed.
	Length

	// Checksum: The check digit or check letter does not match. For this identifier: the check digit
	// or check letter does not match the rest of the number, which usually means a typing mistake.
	Checksum

	// Date: An embedded date of birth that is not a real calendar date. Never reported by this
	// identifier; it exists so that every identifier package has the same error kinds.
	Date

	// Structure: Another structural rule of the scheme (an unassigned prefix, a reserved block, an
	// impossible serial). For this identifier: a rule of the scheme is broken, such as an unassigned
	// prefix, a reserved block, a region code that does not exist, or a serial that is never issued.
	Structure
)

// Error returns a short lower-case description of the rule, the same text as the Rust crate's
// Display. It never contains any part of the input.
func (k ErrorKind) Error() string {
	switch k {
	case Characters:
		return "characters that cannot appear in this identifier"
	case Length:
		return "the wrong number of characters"
	case Checksum:
		return "the check digit or check letter does not match"
	case Date:
		return "an embedded date that is not a real calendar date"
	case Structure:
		return "a structural rule of the scheme is broken"
	}
	return "unknown error kind"
}

// String returns the kind's name, such as "Checksum".
func (k ErrorKind) String() string {
	switch k {
	case Characters:
		return "Characters"
	case Length:
		return "Length"
	case Checksum:
		return "Checksum"
	case Date:
		return "Date"
	case Structure:
		return "Structure"
	}
	return "ErrorKind(?)"
}

// Validate validates a National Registration Number (Zimbabwe). The value is first reduced to its
// Compact form; the rules then run in order and the first one broken is returned as an ErrorKind.
// It returns nil when every rule passes. A passing value is well formed; it is not proof that the
// identifier was issued.
func Validate(value string) error {
	// Separators are removed first, then the identifier's own rules run on what remains.
	if k := validateCompact(compactUnchecked(value)); k != none {
		return k
	}
	return nil
}

// IsValid reports whether Validate accepts the identifier.
func IsValid(value string) bool {
	return Validate(value) == nil
}

// Compact returns the form that is validated and stored. The identifier with its separators (space,
// dot, dash, slash) removed; nothing else is touched. It never fails: validation, not
// normalization, decides whether a value is acceptable. Applying it twice gives the same result as
// applying it once.
func Compact(value string) string {
	return compactUnchecked(value)
}

// ZimbabweNationalRegistrationNumber is a National Registration Number (Zimbabwe) that has passed
// Validate, held in its Compact form. Make one with Parse; two spellings of one identifier give
// equal values. The zero value holds an empty string and was never validated.
type ZimbabweNationalRegistrationNumber struct {
	value string
}

// Parse validates the identifier and keeps its Compact form. The error, when not nil, is the
// ErrorKind of the first rule broken.
func Parse(value string) (ZimbabweNationalRegistrationNumber, error) {
	normalized := compactUnchecked(value)
	if k := validateCompact(normalized); k != none {
		return ZimbabweNationalRegistrationNumber{}, k
	}
	return ZimbabweNationalRegistrationNumber{value: normalized}, nil
}

// String returns the Compact form, without separators.
func (id ZimbabweNationalRegistrationNumber) String() string {
	return id.value
}

// MarshalText returns the Compact form, so encoding/json writes the identifier as a string.
func (id ZimbabweNationalRegistrationNumber) MarshalText() ([]byte, error) {
	return []byte(id.value), nil
}

// UnmarshalText validates the text as Parse does.
func (id *ZimbabweNationalRegistrationNumber) UnmarshalText(text []byte) error {
	parsed, err := Parse(string(text))
	if err != nil {
		return err
	}
	*id = parsed
	return nil
}

// ---------------------------------------------------------------------------------------------
// The validator. It receives the compact form and applies the scheme's rules in order,
// returning the first rule broken, or none when every rule passes. It returns exactly what the
// Rust crate's validator returns for the same input.

func validateCompact(s string) ErrorKind {
	// The check letters in order of remainder, 0 to 22.
	const letters = "ZABCDEFGHJKLMNPQRSTVWXY"
	// Only digits and upper-case letters may appear once separators are removed.
	if !isUpperAlnum(s) {
		return Characters
	}
	// Two office digits, six or seven serial digits, one letter and two district digits.
	if len(s) < 11 || len(s) > 12 {
		return Length
	}
	n := len(s)
	letter := s[n-3]
	// Everything but the third-last character is digits and that character is a letter, else
	// Structure.
	if !(isDigits(s[:n-3]) && letter >= 'A' && letter <= 'Z' && isDigits(s[n-2:])) {
		return Structure
	}
	// The office code and serial as one number, modulo 23, indexes the letter table; a
	// different letter is Checksum.
	if letters[modulo(s[:n-3], 23)] == letter {
		return none
	}
	return Checksum
}

// compactUnchecked removes separators; see Compact.
func compactUnchecked(value string) string {
	return stripSeparators(value)
}

// ---------------------------------------------------------------------------------------------
// Private helpers. Each identifier module carries its own copy of the helpers it uses, so the
// modules share no code and have no dependencies.

// stripSeparators returns the identifier with its separators (space, dot, dash, slash)
// removed; nothing else is touched.
func stripSeparators(value string) string {
	out := make([]byte, 0, len(value))
	for i := 0; i < len(value); i++ {
		switch value[i] {
		case ' ', '.', '-', '/':
		default:
			out = append(out, value[i])
		}
	}
	return string(out)
}

// isDigits reports whether s is non-empty and every byte is an ASCII digit.
func isDigits(s string) bool {
	if len(s) == 0 {
		return false
	}
	for i := 0; i < len(s); i++ {
		if s[i] < '0' || s[i] > '9' {
			return false
		}
	}
	return true
}

// isUpperAlnum reports whether s is non-empty and every byte is an ASCII digit or upper-case
// letter.
func isUpperAlnum(s string) bool {
	if len(s) == 0 {
		return false
	}
	for i := 0; i < len(s); i++ {
		c := s[i]
		if !((c >= '0' && c <= '9') || (c >= 'A' && c <= 'Z')) {
			return false
		}
	}
	return true
}

// modulo returns digits (an all-digit string) modulo n, digit by digit, so a long number stays
// exact.
func modulo(digits string, n int) int {
	r := 0
	for i := 0; i < len(digits); i++ {
		r = (r*10 + int(digits[i]) - '0') % n
	}
	return r
}
