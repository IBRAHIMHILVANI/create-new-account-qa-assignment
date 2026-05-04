# Create New Account QA Assignment

This project tests the submit feature for a **Create New Account** page.

Team:

- Ibrahim Hilvani - 221504918
- Nourullah Almohamad - 221504921
It validates these inputs:

- First Name
- Last Name
- E-mail
- Date of Birth `dd/mm/yyyy`
- Password
- Confirm Password

The implementation uses Java and JUnit 5. Tests cover equivalence partitioning, boundary value analysis, security-style invalid inputs, and confirmation matching.

## Run Locally

```bash
bash scripts/test.sh
```

The script downloads the JUnit Platform Console standalone jar, compiles the source and test classes, then runs the automated unit tests.

## Project Structure

```text
src/main/java/com/ibrahim/account/
  CreateNewAccountValidator.java
  RegistrationForm.java
  ValidationResult.java

src/test/java/com/ibrahim/account/
  CreateNewAccountValidatorTest.java

.github/workflows/
  junit-tests.yml
```

## GitHub Actions

The workflow runs automatically on every push and pull request:

```text
.github/workflows/junit-tests.yml
```

It sets up Java, runs `bash scripts/test.sh`, and uploads the JUnit XML reports as a workflow artifact.

## Assignment Evidence

- Repository: <https://github.com/IBRAHIMHILVANI/create-new-account-qa-assignment>
- Pull request: <https://github.com/IBRAHIMHILVANI/create-new-account-qa-assignment/pull/1>
- Automated test result: <https://github.com/IBRAHIMHILVANI/create-new-account-qa-assignment/actions/runs/25275713130>
- Presentation: `presentation/Create_New_Account_QA_Team_Presentation.pptx`
- Speaking script: `PRESENTATION_SCRIPT.md`
