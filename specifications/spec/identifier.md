---
title: "Identifier: National Registration Number (Zimbabwe)"
identifier: zimbabwe-national-registration-number
version: 0.1.0
status: accepted
---

# Identifier: National Registration Number (Zimbabwe)

| | |
|---|---|
| Country | Zimbabwe |
| Country (native) | Zimbabwe |
| ISO 3166 code | `ZW` |
| Identifier | National Registration Number |
| Native name | National Registration Number |
| Check digit | yes, verified by `validate` |
| Error kinds reported | `Characters`, `Length`, `Structure`, `Checksum` |

## Description

Eleven or twelve characters, written RR-NNNNNN(N)C-DD: a two-digit registration office code, a six- or seven-digit serial, a check letter and a two-digit district code. The check letter is the office code and serial read as one number, modulo 23, looked up in ZABCDEFGHJKLMNPQRSTVWXY. The Registrar-General does not publish it; it is reconstructed from issued numbers.

## Where it is found

Printed on the Zimbabwean national identity card (metal or plastic) and birth certificate, and on the voters' roll.

## Validation is not verification

A value that passes `validate` is well formed. Only the issuing authority can say whether it was
issued, whether it is current, and to whom it belongs.

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- Lily Design System `zimbabwe-national-registration-number-input` and `zimbabwe-national-registration-number-view` components, whose documented format
  and validator the family follows.
- The reference implementation, the Rust crate [`zimbabwe-national-registration-number`](https://github.com/publicprojects-io/zimbabwe-national-registration-number/tree/main/implementations/rust).
