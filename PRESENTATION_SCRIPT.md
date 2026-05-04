# Presentation Speaking Script

This script is only for rehearsal. The PowerPoint slides do not include speaking assignments.

Team:

- Ibrahim Hilvani - 221504918
- Nourullah Almohamad - 221504921

## Speaker Split

- Ibrahim presents slides 1-6.
- Nourullah presents slides 7-14.

## Slide-by-slide Script

### Slide 1 - Ibrahim

Hello, we are Ibrahim Hilvani and Nourullah Almohamad. Our assignment is about testing the Create New Account page. We focused on the submit feature, because all user input reaches the system through this button. We wrote validation logic, automated JUnit tests, and connected the project to GitHub Actions.

### Slide 2 - Ibrahim

The page looks simple, but it accepts six risky inputs: first name, last name, e-mail, date of birth, password, and confirm password. Our idea was to treat the submit button as a quality gate. A valid user should pass, but invalid or dangerous data should be rejected with a clear field error.

### Slide 3 - Ibrahim

The assignment required unit testing, at least 15 test cases, assertions, setup and teardown methods, equivalence partitioning, boundary value analysis, and GitHub Actions. We implemented all of these requirements and wrote 29 tests, so we covered more than the minimum.

### Slide 4 - Ibrahim

This slide shows our team information. We worked as a two-person QA team and focused on proving that the Create New Account submit feature rejects invalid input and accepts valid input.

### Slide 5 - Ibrahim

Every input has specific validation rules. Names are required and limited to safe name characters. E-mail must be a valid address. Date of birth must use dd/MM/yyyy and must be between age 13 and 120. Passwords must be strong, and confirmation must match the original password.

### Slide 6 - Ibrahim

We used equivalence partitioning to separate valid and invalid groups, such as valid e-mails and invalid e-mails. We used boundary value analysis for risky limits like name length, password length, and age. This made the test suite focused instead of random.

### Slide 7 - Nourullah

The final test suite has 29 tests. The tests are grouped by risk area: names, e-mail, date of birth, password, confirmation password, and a defensive null-form case. All tests passed locally and in GitHub Actions.

### Slide 8 - Nourullah

Boundary testing found a real bug. When checking the maximum age, using whole years accepted a user who was 120 years and one day old. We fixed it by comparing exact cutoff dates instead of only using Period.getYears.

### Slide 9 - Nourullah

We also tested bad input, not only normal input. For example, script-like text in the name is rejected, malformed e-mail is rejected, passwords with personal data are rejected, and passwords with spaces are rejected.

### Slide 10 - Nourullah

In JUnit, setup creates a fixed clock and a valid reusable form before every test. Each test changes only one field, so when a test fails we know exactly what rule failed. We also used assertions like assertTrue, assertFalse, assertEquals, and assertAll.

### Slide 11 - Nourullah

This screenshot shows the GitHub repository. The project contains the Java source code, JUnit tests, GitHub Actions workflow, report, presentation, and submission files in one organized repository.

### Slide 12 - Nourullah

This screenshot shows Pull Request number 1. The PR includes our changes and gives the instructor proof of commit history, review workflow, and automated checks.

### Slide 13 - Nourullah

This screenshot shows a successful GitHub Actions run. It proves that the test suite ran automatically in CI, not only on our local computer.

### Slide 14 - Nourullah

For Google Classroom, the best submission is a ZIP containing the project, report, presentation, and a small links document. If only one upload is allowed, we upload the ZIP and add the GitHub repository link in the Classroom comment.
