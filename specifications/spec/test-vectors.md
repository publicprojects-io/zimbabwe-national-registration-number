---
title: "Test vectors: National Registration Number (Zimbabwe)"
identifier: zimbabwe-national-registration-number
version: 0.1.1
status: accepted
---

# Test vectors: National Registration Number (Zimbabwe)

Every row is a test that an implementation MUST pass ([REQ-30](requirements.md#req-30),
[REQ-31](requirements.md#req-31)). The same vectors are in
[test-vectors.json](../test-vectors.json). Each comes from the reference implementation's
documentation and tests and is checked against it. Inputs are shown in backticks;
"(empty string)" is the empty string, and `\|` stands for a vertical bar.

## Worked examples

`Expected` is `Ok` (valid) or the error kind `validate(input)` reports. `Compact form` is
`compact(input)`.

| ID | Input | Expected | Compact form |
|---|---|---|---|
| <a id="tv-1"></a>TV-1 | `63-123456B78` | `Ok` | `63123456B78` |
| <a id="tv-2"></a>TV-2 | `63123456B7` | `Length` | `63123456B7` |
| <a id="tv-3"></a>TV-3 | `63123456778` | `Structure` | `63123456778` |
| <a id="tv-4"></a>TV-4 | `63-123456C78` | `Checksum` | `63123456C78` |
| <a id="tv-5"></a>TV-5 | `70-128273H70` | `Ok` | `70128273H70` |
| <a id="tv-6"></a>TV-6 | `70-1282730L70` | `Ok` | `701282730L70` |
| <a id="tv-7"></a>TV-7 | `08-123456S08` | `Ok` | `08123456S08` |
| <a id="tv-8"></a>TV-8 | `§3-123456B78` | `Characters` | `§3123456B78` |

## Compact examples

| ID | Input | `compact(input)` |
|---|---|---|
| <a id="cv-1"></a>CV-1 | `63-123456B78` | `63123456B78` |
| <a id="cv-2"></a>CV-2 | `63-123456C78` | `63123456C78` |
| <a id="cv-3"></a>CV-3 | `70-128273H70` | `70128273H70` |
| <a id="cv-4"></a>CV-4 | `70-1282730L70` | `701282730L70` |
| <a id="cv-5"></a>CV-5 | `08-123456S08` | `08123456S08` |
