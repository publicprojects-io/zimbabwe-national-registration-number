// ==== zimbabwe-national-registration-number
inline std::optional<error_kind> validate_compact(std::string_view s) {
    // The check letters in order of remainder, 0 to 22.
    static constexpr std::string_view letters = "ZABCDEFGHJKLMNPQRSTVWXY";
    // Only digits and upper-case letters may appear once separators are removed.
    if (!is_upper_alnum(s)) {
        return error_kind::characters;
    }
    // Two office digits, six or seven serial digits, one letter and two district digits.
    if (s.size() < 11 || s.size() > 12) {
        return error_kind::length;
    }
    const std::size_t n = s.size();
    const char letter = s[n - 3];
    // Everything but the third-last character is digits and that character is a letter, else
    // Structure.
    if (!(is_digits(s.substr(0, n - 3)) && is_ascii_upper(letter) && is_digits(s.substr(n - 2)))) {
        return error_kind::structure;
    }
    // The office code and serial as one number, modulo 23, indexes the letter table; a
    // different letter is Checksum.
    const long long r = modulo(s.substr(0, n - 3), 23);
    const std::size_t index = r >= 0 && r < 23 ? static_cast<std::size_t>(r) : 0;
    if (letters[index] == letter) {
        return std::nullopt;
    }
    return error_kind::checksum;
}
// TESTS
void test_covers_worked_cases() {
    expect("63123456B7", error_kind::length);
    expect("63123456778", error_kind::structure);
    expect("63-123456C78", error_kind::checksum);
    expect("70-128273H70", std::nullopt);
    expect("70-1282730L70", std::nullopt);
    expect("08-123456S08", std::nullopt);
}
