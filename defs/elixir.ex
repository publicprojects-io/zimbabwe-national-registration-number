# ==== zimbabwe-national-registration-number
defp validate_compact(s) do
  # The check letters in order of remainder, 0 to 22.
  letters = "ZABCDEFGHJKLMNPQRSTVWXY"

  cond do
    # Only digits and upper-case letters may appear once separators are removed.
    not is_upper_alnum(s) ->
      {:error, :characters}

    # Two office digits, six or seven serial digits, one letter and two district digits.
    byte_size(s) not in 11..12 ->
      {:error, :length}

    true ->
      n = byte_size(s)
      letter = :binary.at(s, n - 3)

      cond do
        # Everything but the third-last character is digits and that character is a letter,
        # else Structure.
        not (is_digits(binary_part(s, 0, n - 3)) and letter in ?A..?Z and
                 is_digits(binary_part(s, n - 2, 2))) ->
          {:error, :structure}

        # The office code and serial as one number, modulo 23, indexes the letter table; a
        # different letter is Checksum.
        :binary.at(letters, modulo(binary_part(s, 0, n - 3), 23)) == letter ->
          :ok

        true ->
          {:error, :checksum}
      end
  end
end
# TESTS
test "covers worked cases" do
  expect("63123456B7", :length)
  expect("63123456778", :structure)
  expect("63-123456C78", :checksum)
  expect("70-128273H70", :ok)
  expect("70-1282730L70", :ok)
  expect("08-123456S08", :ok)
end
