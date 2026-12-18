# Contributing

Thank you for your interest in contributing to the **College Course Registration System**.

## Development Setup

1. Ensure **JDK 25** (or compatible Java SE 25 JDK) is installed.
2. Clone the repository and copy `.env.example` to `.env`.
3. Build and run the test suite before making changes:
   - **Windows (PowerShell):** `.\scripts\test.ps1`
   - **Linux / macOS:** `./scripts/test.sh`

## Branch & Pull Request Workflow

1. Create a feature branch from `main` (e.g., `feat/course-waitlist` or `fix/schedule-overlap`).
2. Keep commits focused and descriptive.
3. Add or update unit tests in `test/com/college/TestRunner.java` for any new behavior or bug fix.
4. Ensure `./scripts/test.sh` / `.\scripts\test.ps1` passes with zero failures before opening a pull request.
5. Never commit `.env`, `*.ser` database files, `logs/`, or compiled `bin/` / `build/` artifacts.
