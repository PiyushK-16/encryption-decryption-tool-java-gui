# 🔐 Encryption Decryption Tool — Java GUI

A desktop application built with **Java Swing** that encrypts and decrypts both **text** and **files** using **AES-GCM authenticated encryption** with a **password-derived key (PBKDF2)**. Includes an optional educational Caesar Cipher mode for teaching basic cipher concepts.

> ⚠️ **Educational & defensive use only.** This project is built for learning Java, GUI development, and applied cryptography. It is not a substitute for audited, production-grade security software.

---

## 📌 Project Overview

Sending or storing data safely requires converting readable data (**plaintext**) into an unreadable form (**ciphertext**) that only someone with the correct key can reverse. This project is a hands-on implementation of that idea: a GUI tool where a user types text (or picks a file), supplies a password, and encrypts or decrypts it.

## 🧩 Problem Statement

Plain text files, messages, and documents are readable by anyone who gets access to them — a lost laptop, a leaked backup, or an intercepted message all expose data instantly. This tool demonstrates how a password-based encryption layer prevents that: without the correct password, the protected data is computationally infeasible to read.

## 🏭 Industry Relevance

The same core ideas power real systems:

| Domain | How this concept is used |
|---|---|
| Secure messaging (Signal, WhatsApp) | End-to-end encryption of message content |
| Banking software | Encrypting sensitive account/transaction data at rest |
| Password managers | Encrypting the vault with a master-password-derived key |
| Cloud storage (Drive, S3) | Server-side/client-side encryption of stored files |
| Healthcare systems | HIPAA-driven encryption of patient records |
| Enterprise apps | Encrypting config secrets, tokens, and credentials |

**Why Java, even in an AI-driven era:** Java remains the backbone of enterprise, banking, and backend systems. It ships with a mature, standardized cryptography API (`javax.crypto`), integrates cleanly with cloud platforms, databases, and AI-service APIs, and is a natural fit for the secure backend and desktop tooling that AI-era applications still need around them.

## 🔑 Core Concepts Demonstrated

- **Java & GUI:** classes/objects, encapsulation, Swing components (`JTextArea`, `JPasswordField`, `JButton`, `JFileChooser`), event handling (`ActionListener`), exception handling, file I/O.
- **Cryptography:** AES (Advanced Encryption Standard), GCM mode (authenticated encryption), initialization vectors (IV), secure random number generation, PBKDF2 password-based key derivation, Base64 encoding.

## ✨ Features

**Mandatory:** GUI, plaintext input, ciphertext output, password field, Encrypt/Decrypt buttons, copy output, clear, success/error messages, safe exit.

**Recommended (implemented):** AES-GCM encryption, Base64-encoded ciphertext, file selection via `JFileChooser`, file encryption/decryption, show/hide password, empty-input prevention, wrong-password error handling via GCM's authentication tag.

**Optional (implemented):** Caesar Cipher educational mode (clearly labeled insecure, disabled for files).

## 🏗️ Architecture

```
Input Module        Processing Module              Output Module
------------        ------------------              -------------
Plaintext      -->   Validate input           -->   Encrypted text (Base64)
Password/Key   -->   Derive key (PBKDF2)       -->   Decrypted text
Selected File  -->   Generate random IV+salt   -->   Encrypted file (.enc)
Method choice  -->   AES-GCM encrypt/decrypt   -->   Restored file
                -->   Handle file I/O           -->   Success/error message
```

**Encryption flow:** plaintext/file → validate → generate salt + IV → derive AES key from password (PBKDF2) → AES-GCM encrypt → prepend salt+IV to ciphertext → Base64 (text) or write to disk (file).

**Decryption flow:** ciphertext/file → extract salt+IV → derive key from password → AES-GCM decrypt (tag check) → on success: original data; on failure: "wrong password / corrupted data" error, **no plaintext is ever produced from a bad key**.

## 📂 Folder Structure

```
Encryption-Decryption-Tool-Java-GUI/
├── src/
│   ├── gui/         MainWindow.java       - Swing GUI
│   ├── crypto/      CryptoUtils.java      - AES-GCM + PBKDF2 engine
│   │                CaesarCipher.java     - educational cipher
│   ├── service/     FileEncryptionService.java - file encrypt/decrypt orchestration
│   ├── utility/     InputValidator.java   - input validation
│   ├── exception/   CryptoException.java  - custom exception type
│   └── main/        Main.java             - application entry point
├── sample_files/     sample.txt for demoing file encryption
├── encrypted_files/  generated .enc output (gitignored contents)
├── decrypted_files/  generated restored files (gitignored contents)
├── outputs/          misc generated output
├── screenshots/       proof-of-work screenshots
├── docs/              PROJECT_GUIDE.md — full write-up (explanation, testing, GitHub plan, interview prep)
├── README.md
└── .gitignore
```

## 🔐 Encryption Approach

- **Algorithm:** AES-256 in GCM mode (`AES/GCM/NoPadding`) — authenticated encryption, detects tampering/wrong passwords instead of silently returning garbage.
- **Key derivation:** `PBKDF2WithHmacSHA256`, 65,536 iterations, unique random 16-byte salt per operation.
- **IV:** fresh random 12-byte IV generated per encryption — never reused with the same key.
- **Format:** `salt (16B) | IV (12B) | ciphertext+tag`, Base64-encoded for text, raw bytes for files.
- Passwords are **never** hardcoded, logged, or stored; password `char[]` buffers are zeroed after key derivation.

## ▶️ How to Run

### Command line
```bash
cd Encryption-Decryption-Tool-Java-GUI
mkdir out
javac -d out $(find src -name "*.java")
java -cp out main.Main
```

### IntelliJ IDEA
1. Open the project folder (`File → Open`).
2. Mark `src` as **Sources Root** (right-click → Mark Directory as → Sources Root).
3. Set Project SDK to Java 11+ (`File → Project Structure`).
4. Right-click `Main.java` → **Run 'Main.main()'**.

### Eclipse
1. `File → New → Java Project`, uncheck "use default location" if needed, point it at this folder.
2. `File → Import → Existing Projects` or manually add `src` as the source folder.
3. Right-click `Main.java` → **Run As → Java Application**.

## 🧪 Sample Workflow

1. Type text into the **Plaintext** area, e.g. `Confidential project report`.
2. Enter a password, e.g. `MySecret123`.
3. Click **Encrypt Text** → Base64 ciphertext appears in the output area.
4. Click **Copy Output**, clear the plaintext area, paste the ciphertext back in, click **Decrypt Text** with the same password → original text is restored.
5. Try decrypting with the *wrong* password → the app shows a clear error instead of garbage text.

## ⚠️ Security Limitations (Educational Disclaimer)

This is a **learning project**, not a certified security product:
- No protection against keyloggers or memory-scraping malware on the host machine.
- The Caesar Cipher mode is intentionally insecure and for teaching only.
- No formal security audit has been performed.
- Do not use this tool to protect real sensitive/confidential data.

## 🚀 Future Improvements

- JavaFX version with drag-and-drop file support
- AES-GCM streaming for very large files (currently loads a file fully into memory)
- Password strength meter
- Packaged executable JAR / installer
- Optional recent-activity log (metadata only, never passwords)

## 🎓 Learning Outcomes

Practical experience with Swing GUI development, event-driven programming, the `javax.crypto` API, secure key derivation, defensive input validation, file I/O, and structuring a Java project for real-world readability and GitHub presentation.

## 👤 Author

Student project — built as a Java + Cybersecurity portfolio piece. See `docs/PROJECT_GUIDE.md` for the full explanation, testing strategy, GitHub commit plan, and interview preparation notes.
