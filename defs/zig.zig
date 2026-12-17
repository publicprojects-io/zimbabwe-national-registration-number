// ==== zimbabwe-national-registration-number
/// The longest compact form a valid value can have.
const max_compact_length: usize = 12;

// The check letters in order of remainder, 0 to 22.
const check_letters = "ZABCDEFGHJKLMNPQRSTVWXY";

fn validateCompact(s: []const u8) ?ErrorKind {
    // Only digits and upper-case letters may appear once separators are removed.
    if (!isUpperAlnum(s)) return .characters;
    // Two office digits, six or seven serial digits, one letter and two district digits.
    if (!(s.len >= 11 and s.len <= 12)) return .length;
    const n = s.len;
    const letter = s[n - 3];
    // Everything but the third-last character is digits and that character is a letter, else
    // Structure.
    if (!(isDigits(s[0 .. n - 3]) and isAsciiUpper(letter) and isDigits(s[n - 2 ..]))) return .structure;
    // The office code and serial as one number, modulo 23, indexes the letter table; a
    // different letter is Checksum.
    const index: usize = @intCast(modulo(s[0 .. n - 3], 23));
    if (check_letters[index] == letter) return null;
    return .checksum;
}
// TESTS
test "covers_worked_cases" {
    try expect("63123456B7", .length);
    try expect("63123456778", .structure);
    try expect("63-123456C78", .checksum);
    try expect("70-128273H70", null);
    try expect("70-1282730L70", null);
    try expect("08-123456S08", null);
}
