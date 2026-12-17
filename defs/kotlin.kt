// ==== zimbabwe-national-registration-number
// The check letters in order of remainder, 0 to 22.
private const val LETTERS = "ZABCDEFGHJKLMNPQRSTVWXY"
private fun validateCompact(s: String): ErrorKind? {
    // Only digits and upper-case letters may appear once separators are removed.
    if (!isUpperAlnum(s)) {
        return ErrorKind.CHARACTERS
    }
    // Two office digits, six or seven serial digits, one letter and two district digits.
    if (s.length !in 11..12) {
        return ErrorKind.LENGTH
    }
    val n = s.length
    val letter = s[n - 3]
    // Everything but the third-last character is digits and that character is a letter, else
    // Structure.
    if (!(isDigits(s.substring(0, n - 3)) && letter in 'A'..'Z' && isDigits(s.substring(n - 2)))) {
        return ErrorKind.STRUCTURE
    }
    // The office code and serial as one number, modulo 23, indexes the letter table; a
    // different letter is Checksum.
    return if (LETTERS[modulo(s.substring(0, n - 3), 23)] == letter) null else ErrorKind.CHECKSUM
}
// TESTS
@Test
fun coversWorkedCases() {
    expect("63123456B7", ErrorKind.LENGTH)
    expect("63123456778", ErrorKind.STRUCTURE)
    expect("63-123456C78", ErrorKind.CHECKSUM)
    expect("70-128273H70", null)
    expect("70-1282730L70", null)
    expect("08-123456S08", null)
}
