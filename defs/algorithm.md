## Steps

The input `s` is the compact form of the value (see [Normalization](format.md#normalization)).

`LETTERS` is `ZABCDEFGHJKLMNPQRSTVWXY`, the check letters in order of remainder 0 to 22 (0 is
Z, 1 is A; I, O and U are skipped).

1. **Characters.** `is_upper_alnum(s)` must hold (non-empty, only ASCII digits and upper-case
   letters), else report `Characters`.
2. **Length.** `len(s)` must be 11 or 12, else report `Length` (`s` is ASCII after step 1).
3. **Layout.** With `n = len(s)`: `s[0..n-3]` (the office code and serial, 8 or 9 characters)
   must be all digits (`is_digits`), `s[n-3]` an upper-case letter `A` to `Z`, and
   `s[n-2..n]` (the district code) all digits, else report `Structure`.
4. **Check letter.** `index = modulo(s[0..n-3], 23)`. `LETTERS[index]` must equal `s[n-3]`,
   else report `Checksum`.
5. Accept.

## Pseudocode

```text
function validate_compact(s):
    LETTERS = "ZABCDEFGHJKLMNPQRSTVWXY"
    if not is_upper_alnum(s):
        report Characters                                      # Characters
    if len(s) < 11 or len(s) > 12:
        report Length                                          # Length
    n = len(s)
    letter = s[n - 3]
    if not (is_digits(s[0..n-3]) and "A" <= letter <= "Z" and is_digits(s[n-2..])):
        report Structure                                       # Structure
    index = modulo(s[0..n-3], 23)
    if LETTERS[index] != letter:
        report Checksum                                        # Checksum
    accept
```

## Notes

- Non-ASCII input and lower-case letters fail step 1, so they are always reported as
  `Characters`; so is the empty string. Length is measured after that check, when `s` is ASCII.
- A letter that can never be a check letter (`I`, `O`, `U`) passes step 3 and is reported as
  `Checksum`.
- The table is reconstructed from issued numbers, not published by the Registrar-General.
- Worked examples: `70-128273H70`: 70128273 mod 23 = 8, `LETTERS[8]` = `H`.
  `70-1282730L70`: 701282730 mod 23 = 11, `L`. `08-123456S08`: 08123456 mod 23 = 17, `S`.
  `63-123456C78` is `Checksum` (63123456 mod 23 = 2, `B`).
