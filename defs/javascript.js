// ==== zimbabwe-national-registration-number
function validateCompact(s) {
    // The check letters in order of remainder, 0 to 22.
    const LETTERS = "ZABCDEFGHJKLMNPQRSTVWXY";
    // Only digits and upper-case letters may appear once separators are removed.
    if (!isUpperAlnum(s)) return "Characters";
    // Two office digits, six or seven serial digits, one letter and two district digits.
    if (s.length < 11 || s.length > 12) return "Length";
    const n = s.length;
    const letter = s.slice(n - 3, n - 2);
    // Everything but the third-last character is digits and that character is a letter, else
    // Structure.
    if (!(isDigits(s.slice(0, n - 3)) && isUpper(letter) && isDigits(s.slice(n - 2)))) return "Structure";
    // The office code and serial as one number, modulo 23, indexes the letter table; a
    // different letter is Checksum.
    const index = modulo(s.slice(0, n - 3), 23);
    return LETTERS[index] === letter ? null : "Checksum";
}
// TESTS
test("covers worked cases", () => {
    assert.deepEqual(validate("63123456B7"), { valid: false, error: "Length" });
    assert.deepEqual(validate("63123456778"), { valid: false, error: "Structure" });
    assert.deepEqual(validate("63-123456C78"), { valid: false, error: "Checksum" });
    assert.deepEqual(validate("70-128273H70"), { valid: true });
    assert.deepEqual(validate("70-1282730L70"), { valid: true });
    assert.deepEqual(validate("08-123456S08"), { valid: true });
});
