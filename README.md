# Online Examination System (Java)

A Spring Boot web application for teachers to create timed online exams from Excel question papers, share an exam link, and review student results. Students sign in with a roll number and password issued by the teacher. Answers are autosaved and the server enforces the exam deadline.

## Features

- Teacher sign-in and dashboard.
- Create exams by uploading `.xlsx` question papers.
- Create student accounts (roll number + password) and assign them to an exam.
- Generate a shareable exam URL for each exam.
- Student login, timed multiple-choice exam, periodic autosave, manual submit, and automatic submission at time expiry.
- Automatic objective marking and result display.
- H2 file-backed database for local persistence.

## Requirements

- Java 17+
- Maven 3.9+
- A modern browser

## Run locally

```bash
mvn spring-boot:run
```

Open <http://localhost:8080>.

**First-run teacher account**
- Username: `professor`
- Password: `ChangeMe123!`

Change these values before deploying. Set environment variables:

```bash
TEACHER_USERNAME=your-teacher-login
TEACHER_PASSWORD=a-long-unique-password
APP_BASE_URL=https://your-public-domain.example
```

You can also build and run the executable jar:

```bash
mvn clean package
java -jar target/online-examination-system-1.0.0.jar
```

## Excel question-paper format

Upload an `.xlsx` file with a worksheet named `Questions` (or use the first worksheet). The first row must contain these column headings:

| question | optionA | optionB | optionC | optionD | correctAnswer |
|---|---|---|---|---|---|
| Capital of France? | Paris | Rome | Madrid | Berlin | A |
| 5 × 6 = ? | 11 | 30 | 56 | 35 | B |

- `correctAnswer` must be `A`, `B`, `C`, or `D`.
- Each row after the header is one question.
- Blank rows are ignored.
- Keep the answer key in the uploaded workbook secure; only question text and options are shown to students.

## Teacher workflow

1. Sign in as the teacher.
2. Create an exam, set its title and duration, and upload the Excel file.
3. Add students by roll number and password. The system displays the generated exam URL.
4. Share that URL and each student's credentials securely.

## Student workflow

1. Open the exam URL.
2. Enter the roll number and password supplied by the teacher.
3. Answer questions. Changes are autosaved periodically and when an answer changes.
4. Submit before the timer ends, or the server automatically finalizes the attempt at expiry.
5. View the result after submission.

## Important deployment/security notes

This is a runnable starter application, not a certified high-stakes examination platform. Before using it for real examinations:
- Use HTTPS and a production database (PostgreSQL/MySQL) with backups.
- Set strong teacher credentials through environment variables and rotate the default password.
- Use a secrets manager for credentials; do not commit secrets.
- Add rate limiting, audit logging, CAPTCHA/lockout policies, monitoring, and institutional privacy/retention controls.
- Configure `APP_BASE_URL` to the externally reachable HTTPS base URL when generating links behind a proxy.
- The teacher session is intentionally simple for a starter project; add institutional SSO / stronger role-based security for production.
- Students can inspect client-side code, so this system does not provide proctoring or cheat prevention.
- Excel import currently supports `.xlsx` files and four-option multiple-choice questions only.

## GitHub

Create a new GitHub repository, extract this ZIP, then run:

```bash
git init
git add .
git commit -m "Initial online examination system"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/YOUR-REPOSITORY.git
git push -u origin main
```

## License

MIT — see `LICENSE`.
