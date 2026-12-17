# ==== zimbabwe-national-registration-number
def validate_compact(s)
  # The check letters in order of remainder, 0 to 22.
  letters = "ZABCDEFGHJKLMNPQRSTVWXY"
  # Only digits and upper-case letters may appear once separators are removed.
  return :characters unless is_upper_alnum(s)
  # Two office digits, six or seven serial digits, one letter and two district digits.
  return :length unless (11..12).cover?(s.length)

  n = s.length
  letter = s[n - 3]
  # Everything but the third-last character is digits and that character is a letter, else
  # Structure.
  return :structure unless is_digits(s[0...(n - 3)]) && is_upper(letter) && is_digits(s[(n - 2)..])

  # The office code and serial as one number, modulo 23, indexes the letter table; a
  # different letter is Checksum.
  letters[modulo(s[0...(n - 3)], 23)] == letter ? nil : :checksum
end
# TESTS
def test_covers_worked_cases
  assert_kind "63123456B7", :length
  assert_kind "63123456778", :structure
  assert_kind "63-123456C78", :checksum
  assert_kind "70-128273H70", nil
  assert_kind "70-1282730L70", nil
  assert_kind "08-123456S08", nil
end
