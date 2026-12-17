---
title: "Algorithm: National Registration Number (Zimbabwe)"
identifier: zimbabwe-national-registration-number
version: 0.1.0
status: accepted
---

# Algorithm: National Registration Number (Zimbabwe)

This document defines `validate` and `compact` exactly. It is written from the reference
implementation, the Rust crate [`zimbabwe-national-registration-number`](https://github.com/publicprojects-io/zimbabwe-national-registration-number/tree/main/implementations/rust) (validator `zimbabwe-national-registration-number`), and
its comments; an implementation that follows it gives the same result as the Rust crate for every
input ([REQ-11](requirements.md#req-11)).

## Conventions

- Strings are sequences of characters (Unicode scalar values). `len(s)` is the number of
  **bytes** of the UTF-8 encoding of `s`; once a step has established that `s` is all ASCII,
  bytes and characters coincide. Where a length is measured before the ASCII check, the steps
  say so.
- Positions are 0-based. `s[i]` is the character at position `i`; `s[a..b]` is the characters
  at positions `a` to `b - 1`; `s[a..]` runs to the end.
- `report K` stops and returns the error kind `K`; `accept` stops and returns success. `x mod n`
  is the non-negative remainder. Integer arithmetic is exact unless a step says otherwise.
- `code(c)` is the code point of a character; `utf8(s)` is the sequence of bytes of the UTF-8
  encoding of `s`. Character tests are ASCII-only: a digit is `0`-`9`,
  an upper-case letter is `A`-`Z`, and no other Unicode digit or letter qualifies.
- Helpers called by name are defined in [Helpers](#helpers) at the end.

## Overview

```text
function validate(value):
    return validate_compact(compact(value))

function is_valid(value):
    return validate(value) is success
```

Normalization: `compact(value) = strip_separators(value)`: every space, full stop `.`, hyphen-minus `-` and solidus `/` is removed; nothing else is touched. See [strip_separators](#strip_separators).

Summary of the rules: Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is reconstructed from issued numbers, so a checksum failure deserves a second look.

The error kinds this identifier can report, in the order its rules first reach them:

1. `Characters`: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.
2. `Length`: too few or too many characters once separators are removed.
3. `Structure`: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.
4. `Checksum`: the check digit or check letter does not match the rest of the number, which usually means a typing mistake.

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

## Helpers

The shared helpers this algorithm uses, with the same names and meaning as in the reference
implementation.

### strip_separators

`strip_separators(value) -> string`

The value with every space (U+0020), full stop `.`, hyphen-minus `-` and solidus `/` removed. Every
other character, including other whitespace and non-ASCII characters, is kept in order.

```text
function strip_separators(value):
    out = ""
    for each character c of value:
        if c is not one of ' ', '.', '-', '/':
            out = out + c
    return out
```

### is_digits

`is_digits(s) -> boolean`

True when `s` is non-empty and every character is an ASCII digit `0`-`9`.

```text
function is_digits(s):
    return len(s) > 0 and every character of s is in '0'..'9'
```

### is_upper_alnum

`is_upper_alnum(s) -> boolean`

True when `s` is non-empty and every character is an ASCII digit or an ASCII upper-case letter.

```text
function is_upper_alnum(s):
    return len(s) > 0 and every character of s is in '0'..'9' or 'A'..'Z'
```

### modulo

`modulo(digits, n) -> integer`

An all-digit string taken as a decimal number, modulo `n`, computed digit by digit so that a
long number needs no big integers.

```text
function modulo(digits, n):
    r = 0
    for each byte b of utf8(digits):
        r = (r * 10 + (b - 48) mod 256) mod n
    return r
```

## Source

The reference implementation is section `zimbabwe-national-registration-number` of `generator/defs/zimbabwe-national-registration-number/defs/rust.rs` in the Rust
generator, emitted as the crate [`zimbabwe-national-registration-number`](https://github.com/publicprojects-io/zimbabwe-national-registration-number/tree/main/implementations/rust).
