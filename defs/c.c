// ==== zimbabwe-national-registration-number
// The check letters in order of remainder, 0 to 22.
static const char LETTERS[] = "ZABCDEFGHJKLMNPQRSTVWXY";
static E validate_compact(const char *s, size_t n) {
    // Only digits and upper-case letters may appear once separators are removed.
    if (!is_upper_alnum(s, n)) {
        return E_CHARACTERS;
    }
    // Two office digits, six or seven serial digits, one letter and two district digits.
    if (!(n >= 11 && n <= 12)) {
        return E_LENGTH;
    }
    char letter = s[n - 3];
    // Everything but the third-last character is digits and that character is a letter, else
    // Structure.
    if (!(is_digits(s, n - 3) && is_upper_letter(letter) && is_digits(s + n - 2, 2))) {
        return E_STRUCTURE;
    }
    // The office code and serial as one number, modulo 23, indexes the letter table; a
    // different letter is Checksum.
    size_t index = (size_t)modulo(s, n - 3, 23);
    if (LETTERS[index] == letter) {
        return E_OK;
    }
    return E_CHECKSUM;
}
// TESTS
static void test_covers_worked_cases(void) {
    expect("63123456B7", E_LENGTH);
    expect("63123456778", E_STRUCTURE);
    expect("63-123456C78", E_CHECKSUM);
    expect("70-128273H70", E_OK);
    expect("70-1282730L70", E_OK);
    expect("08-123456S08", E_OK);
}
