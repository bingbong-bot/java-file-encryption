# File Encryption System

A JavaFX desktop application with a file encryption engine and user access controls.

## Features

- AES-256 file encryption
- Argon2 password hashing
- Admin, User and Viewer roles
- Audit log stored in SQLite

## Run

Requires Java 11+ and Maven. See [SETUP.md](SETUP.md).

```bash
mvn clean package
```

## Notes

- Files are encrypted with AES-256-GCM using a random IV, so tampering is detected.
- Data encrypted by earlier versions (ECB mode) cannot be decrypted by this version.
- The Encrypt and Decrypt buttons in the interface are not connected to the engine yet.
