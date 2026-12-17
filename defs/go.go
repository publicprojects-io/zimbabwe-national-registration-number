// ==== zimbabwe-national-registration-number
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
// TESTS
func TestCoversWorkedCases(t *testing.T) {
	expect(t, "63123456B7", Length)
	expect(t, "63123456778", Structure)
	expect(t, "63-123456C78", Checksum)
	expect(t, "70-128273H70", none)
	expect(t, "70-1282730L70", none)
	expect(t, "08-123456S08", none)
}
