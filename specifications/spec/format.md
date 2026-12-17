---
title: "Format: National Registration Number (Zimbabwe)"
identifier: zimbabwe-national-registration-number
version: 0.1.1
status: accepted
---

# Format: National Registration Number (Zimbabwe)

## Written format

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The Registrar-General does not publish it; it is reconstructed from issued numbers.

## Rules in brief

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY (0 is Z, 1 is A, and I, O and U are skipped). The Registrar-General does not publish it; it is reconstructed from issued numbers, so a checksum failure deserves a second look.

The rules are defined exactly, and in order, in [algorithm.md](algorithm.md).

## Normalization

`compact(value)` returns the form that is validated and stored.

The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched.

Precisely: every space (U+0020), full stop `.`, hyphen-minus `-` and solidus `/` is removed, wherever it appears; every other character, including other whitespace, letters of any case and non-ASCII characters, is kept in order. See [`strip_separators`](algorithm.md#strip_separators).

`compact` is total (it returns for every string and never fails) and idempotent
(`compact(compact(x)) == compact(x)`). It decides nothing: whether the value is acceptable is
decided by `validate`, which reads `compact(value)`.

| Example | Input | `compact(input)` |
|---|---|---|
| [CV-1](test-vectors.md#cv-1) | `63-123456B78` | `63123456B78` |
| [CV-2](test-vectors.md#cv-2) | `63-123456C78` | `63123456C78` |
| [CV-3](test-vectors.md#cv-3) | `70-128273H70` | `70128273H70` |
| [CV-4](test-vectors.md#cv-4) | `70-1282730L70` | `701282730L70` |
| [CV-5](test-vectors.md#cv-5) | `08-123456S08` | `08123456S08` |

## Example

`63-123456B78` is valid; its compact form is `63123456B78`.
