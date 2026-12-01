# CipherDesk: A Java Security Toolkit

CipherDesk is a desktop security toolkit written in Java with a Swing interface. It is protected by a master password and bundles three tools: a password strength checker, a hash generator and verifier, and an AES file encryptor. Every action is written to an activity log.

## Features
- Master-password login (the password is stored only as a salted SHA-256 hash)
- Password strength checker with improvement tips
- Hash tool: SHA-256, SHA-1 and MD5 of text or files, with verification
- File encryptor and decryptor: AES-256 (CBC) with a key derived from your password using PBKDF2
- Activity log with date and time for every action

## Requirements
- JDK 17 or newer (developed with JDK 21)
- No external libraries

## How to run
**From VS Code:** open the project folder, open `src/cipherdesk/Main.java` and click Run.

**From the command line (PowerShell):**
```
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out cipherdesk.Main
```

## Package structure
- `cipherdesk.core` — SecurityTool, BaseTool, ToolInput, ToolResult, EventLogger
- `cipherdesk.tools` — PasswordStrengthTool, HashTool, FileCryptoTool
- `cipherdesk.util` — ActivityLogger, AuthService
- `cipherdesk.exceptions` — ToolException and its subclasses
- `cipherdesk.gui` — MainFrame, LoginDialog, ToolPanel and its panels

## Team PrintOOPS
- Sanvi Jannumahanti
- Sai Sathvik Venigalla
- Mohammed Masiuddin
- Gargi Rajaram Gode

Course: Object Oriented Programming (CS F213), BITS Pilani Dubai Campus
