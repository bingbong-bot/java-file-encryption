# File Encryption System

A JavaFX desktop application with a file encryption engine and user access controls.

## Features

- Password-based AES-256 file encryption and decryption
- Argon2 password hashing
- Admin, User and Viewer roles
- Audit log stored in SQLite

## Run

Requires Java 17+ and Maven. See [SETUP.md](SETUP.md).

```bash
mvn clean package
```

## Notes

- Files are encrypted with AES-256-GCM using a random IV, so tampering is detected.
- Data encrypted by earlier versions (ECB mode) cannot be decrypted by this version.
- The key is derived from your password with PBKDF2-HMAC-SHA256 and a random salt. A forgotten password cannot be recovered.
- Encrypting writes a new `.enc` file and keeps the original. Existing files are never overwritten.
- Files are read fully into memory, so very large files are not supported.
- The audit log is saved to `.file-security-audit.db` in your home folder.
- The Access Control tab shows what each role permits; roles are not enforced on file operations.
