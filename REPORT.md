# Create New Account Page QA Report

Prepared by:

- Ibrahim Hilvani - 221504918
- Nourullah Almohamad - 221504921

## Objective

The goal is to test the submit feature of the Create New Account page before users find bugs. The page accepts first name, last name, e-mail, date of birth, password, and confirm password. The validation logic is tested with automated JUnit tests.

## Tools

- Java
- JUnit 5
- Git and GitHub
- GitHub Actions

## Validation Rules

| Field | Rule |
|---|---|
| First Name | Required, 2-30 characters, letters/spaces/hyphen/apostrophe only |
| Last Name | Required, 2-30 characters, letters/spaces/hyphen/apostrophe only |
| E-mail | Required, valid e-mail format, no consecutive dots, valid domain labels |
| Date of Birth | Required, exact `dd/MM/yyyy` format, real calendar date, not future, age 13-120 |
| Password | Required, 8-64 characters, uppercase, lowercase, digit, special character, no whitespace, no personal data |
| Confirm Password | Required and must match password |

## Test Techniques Used

Equivalence partitioning separates input into valid and invalid groups, such as valid e-mail addresses and invalid e-mail addresses.

Boundary value analysis checks values around limits, such as name length 1, 2, 30, and 31; age exactly 13; one day below 13; exactly 120; and older than 120.

Security-style negative testing checks unsafe values such as script input in name fields and weak passwords containing personal data.

## Test Cases

| ID | Area | Input / Condition | Technique | Expected Result |
|---|---|---|---|---|
| TC01 | Full form | All valid fields | Equivalence partitioning | Form is valid |
| TC02 | First name | Blank first name | Equivalence partitioning | Required error |
| TC03 | First name | 1 character | Boundary value analysis | Length error |
| TC04 | First name | 30 characters | Boundary value analysis | Accepted |
| TC05 | First name | 31 characters | Boundary value analysis | Length error |
| TC06 | First name | `<script>1</script>` | Security negative test | Character error |
| TC07 | Name characters | `Anne-Marie`, `O'Neil` | Equivalence partitioning | Accepted |
| TC08 | E-mail | Missing `@` | Equivalence partitioning | Format error |
| TC09 | E-mail | Consecutive dots | Equivalence partitioning | Format error |
| TC10 | E-mail | Domain starts with hyphen | Equivalence partitioning | Format error |
| TC11 | E-mail | Plus-address format | Equivalence partitioning | Accepted |
| TC12 | Date of birth | `2000-05-03` | Equivalence partitioning | Format error |
| TC13 | Date of birth | `31/04/2000` | Boundary / invalid calendar | Format error |
| TC14 | Date of birth | Future date | Boundary value analysis | Future-date error |
| TC15 | Date of birth | Exactly 13 years old | Boundary value analysis | Accepted |
| TC16 | Date of birth | One day younger than 13 | Boundary value analysis | Minimum-age error |
| TC17 | Date of birth | Exactly 120 years old | Boundary value analysis | Accepted |
| TC18 | Date of birth | Older than 120 years | Boundary value analysis | Maximum-age error |
| TC19 | Password | Fewer than 8 characters | Boundary value analysis | Length error |
| TC20 | Password | More than 64 characters | Boundary value analysis | Length error |
| TC21 | Password | Missing uppercase | Equivalence partitioning | Uppercase error |
| TC22 | Password | Missing lowercase | Equivalence partitioning | Lowercase error |
| TC23 | Password | Missing digit | Equivalence partitioning | Digit error |
| TC24 | Password | Missing special character | Equivalence partitioning | Special-character error |
| TC25 | Password | Contains whitespace | Equivalence partitioning | Whitespace error |
| TC26 | Password | Contains first name | Security negative test | Personal-data error |
| TC27 | Confirm password | Blank confirmation | Equivalence partitioning | Required error |
| TC28 | Confirm password | Does not match | Equivalence partitioning | Match error |
| TC29 | Whole form | Null form object | Defensive negative test | Required errors for all fields |

## Setup and Teardown

The JUnit test class uses:

- `@BeforeEach` to create a validator with a fixed date and a valid reusable form.
- `@AfterEach` to clear the test objects after every test.

The fixed date is `03/05/2026`, which makes age-boundary tests repeatable.

## Assertions

The tests use `assertTrue`, `assertFalse`, `assertEquals`, and `assertAll` to verify valid submissions, specific validation errors, and total error counts.

## Run the Tests

```bash
bash scripts/test.sh
```

Expected local result:

```text
29 tests successful
0 tests failed
```

## GitHub Actions Automation

GitHub Actions is configured in:

```text
.github/workflows/junit-tests.yml
```

The workflow runs on every push and pull request. It checks out the code, sets up Java 21, runs the JUnit test script, and uploads test reports from `target/test-results`.

## GitHub Evidence

Repository:

```text
https://github.com/IBRAHIMHILVANI/create-new-account-qa-assignment
```

Pull request:

```text
https://github.com/IBRAHIMHILVANI/create-new-account-qa-assignment/pull/1
```

Automated test result:

```text
https://github.com/IBRAHIMHILVANI/create-new-account-qa-assignment/actions/runs/25275713130
```

Commit history includes:

- Commit history with validation, test, CI, and documentation commits.
- Pull request for the Create New Account test implementation.
- Automated GitHub Actions result for the pull request.

Presentation file:

```text
presentation/Create_New_Account_QA_Team_Presentation.pptx
```

Speaking script:

```text
PRESENTATION_SCRIPT.md
```
