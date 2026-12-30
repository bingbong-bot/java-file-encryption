# File Encryption System

A JavaFX desktop application for encrypting files and managing user access.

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

## Known limitation

Encryption uses the Java default AES mode (ECB), which can reveal patterns in data. Switching to AES-GCM is planned before any real use.
