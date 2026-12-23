# CSE482 Automated Software Testing — Lab Project

Three-part final lab project:

| Part | Topic | Folder |
|------|-------|--------|
| A | Cucumber Behaviour Driven Development (Java, Maven, JUnit 5) | [`part-a-cucumber/`](part-a-cucumber/) |
| B | Cypress End-to-End testing (JavaScript, saucedemo.com) | [`part-b-cypress/`](part-b-cypress/) |
| C | DVWA SQL Injection at High security (report) | [`part-c-dvwa/`](part-c-dvwa/) |

- Combined report: [`report/CSE482-Lab-Project-Report.docx`](report/) (and PDF)
- Demo video scripts: [`videos/demo-video-scripts.md`](videos/)

## Quick start

```bash
# Part A
cd part-a-cucumber && mvn test

# Part B
cd part-b-cypress && npm install && npm run cypress:run
```

Each part has its own README with full instructions and a task-by-task coverage map.
Part C is a written report (every SQL query in order, the hash dump, cracked
plaintexts, and answers to all six questions); it was performed inside a local DVWA
lab only.
