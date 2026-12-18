# Security Policy

## Reporting a Vulnerability

If you discover a security vulnerability in this project, please **do not** open a public GitHub issue. Instead, report it privately to the repository maintainer (`Gowthamkrishna-72`) with:

- A clear description of the vulnerability and potential impact.
- Steps to reproduce or a minimal proof of concept.
- Any suggested remediation if known.

## Security Practices in This Repository

- Passwords are hashed using **PBKDF2WithHmacSHA256** (120,000 iterations, 16-byte random salt) via `com.college.security.PasswordUtil`.
- Legacy plaintext entries in older `database.ser` files are automatically upgraded to PBKDF2 hashes upon successful login.
- Administrator credentials and runtime paths are configured via environment variables (`.env` / OS env) and are never committed to version control.
- Login attempts are rate-limited (`APP_MAX_LOGIN_ATTEMPTS`, `APP_LOCKOUT_SECONDS`) and use generic error messages to prevent account enumeration.
