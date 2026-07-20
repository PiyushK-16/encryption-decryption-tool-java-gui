# Project Guide — Encryption Decryption Tool (Java GUI)

Companion to `README.md`. This covers testing, the GitHub proof-of-work plan, screenshot checklist, and interview preparation.

---

## 1. Concepts, Simply and Technically

**Simple explanation:** Encryption scrambles readable text into gibberish using a password, so only someone with the right password can turn it back into readable text (decryption).

**Technical explanation:** Encryption transforms **plaintext** into **ciphertext** using a cryptographic algorithm (here, AES) and a key derived from a password. AES-GCM additionally produces an authentication **tag**, so decryption can cryptographically verify the ciphertext hasn't been altered and the key is correct — a wrong password fails loudly instead of producing corrupted "plaintext."

**Plaintext vs. ciphertext:** plaintext is the original, human-readable data; ciphertext is the encrypted, unreadable output. Only ciphertext should ever be stored or transmitted when protecting data.

---

## 2. Tech Stack Options (for reference)

| | Option A — Easy | Option B — Recommended (built here) | Option C — Advanced |
|---|---|---|---|
| Stack | Core Java + Swing + Caesar Cipher | Java Swing + AES-GCM | AES-GCM + drag-and-drop + activity log |
| Difficulty | Low | Medium | High |
| Security | None (teaching only) | Strong for a learning project | Strong + UX polish |
| Output | Text-only shift cipher | Text **and** file AES encryption | Same + richer UX/metadata |

This repository implements **Option B**, with the Option A Caesar cipher folded in as an explicitly-labeled "educational mode" toggle — giving you both the simple teaching example and the real AES implementation in one project.

---

## 3. Implementation Phases (what happened, in order)

1. **Setup** — folder structure, packages (`gui`, `crypto`, `service`, `utility`, `exception`, `main`).
2. **GUI layout** — `MainWindow` with plaintext/ciphertext areas, password field, buttons.
3. **Text I/O components** — `JTextArea`, `JPasswordField`, event wiring.
4. **Educational cipher** — `CaesarCipher` for a simple, visualizable example.
5. **AES utility class** — `CryptoUtils`: key derivation, IV/salt generation, encrypt/decrypt.
6. **Validation** — `InputValidator` for empty fields, weak passwords, bad file paths.
7. **File encryption** — `FileEncryptionService` + `JFileChooser` integration.
8. **Save/copy/clear** — clipboard copy, reset button, output file naming.
9. **Error handling** — `CryptoException`, wrong-password detection via GCM tag failure.
10. **Testing** — see section 4 below.
11. **GitHub upload** — see section 5 below.

Common mistakes to avoid at each stage: reusing an IV, hardcoding a password, catching-and-ignoring exceptions instead of surfacing them to the user, and forgetting `SwingUtilities.invokeLater` for GUI startup.

---

## 4. Testing Strategy

### Manual test cases

| # | Case | Steps | Expected Result |
|---|---|---|---|
| 1 | Valid text encryption | Enter text + password, click Encrypt | Base64 ciphertext appears |
| 2 | Valid text decryption | Decrypt with same password | Original text restored exactly |
| 3 | Wrong password | Encrypt with password A, decrypt with password B | Clear error, no plaintext shown |
| 4 | Empty plaintext | Click Encrypt with empty text area | "Plaintext cannot be empty" error |
| 5 | Empty ciphertext | Click Decrypt with empty area | "Ciphertext cannot be empty" error |
| 6 | Empty password | Click Encrypt/Decrypt with no password | "Password cannot be empty" error |
| 7 | Special characters | Encrypt `!@#$%^&*()_+{}:"<>?` | Decrypts back exactly |
| 8 | Unicode text | Encrypt `नमस्ते 日本語 😀` | Decrypts back exactly (UTF-8 safe) |
| 9 | Long text | Encrypt a multi-paragraph block | Succeeds, decrypts correctly |
| 10 | Valid file encryption | Choose sample.txt, Encrypt File | `sample.txt.enc` created in `encrypted_files/` |
| 11 | Valid file decryption | Decrypt the `.enc` file | Restored file byte-identical to original |
| 12 | Missing file | Encrypt File with no file chosen | "No file selected" error |
| 13 | Output file exists | Encrypt the same file twice | Second run overwrites (documented behavior) |
| 14 | Corrupted ciphertext | Manually edit a Base64 character, then decrypt | GCM tag check fails → clean error, no crash |
| 15 | App restart | Close and relaunch the app | GUI opens cleanly, no leftover state |

### Optional JUnit test ideas

- `CryptoUtilsTest`: encrypt-then-decrypt round trip returns original string; wrong password throws `CryptoException`; two encryptions of the same plaintext produce different ciphertext (proves IV/salt randomness).
- `InputValidatorTest`: blank text/password throw; valid input passes silently.
- `CaesarCipherTest`: shift-then-unshift round trip returns original text.

---

## 5. GitHub Strategy

**Suggested repository name:** `encryption-decryption-tool-java-gui`

**Description:** "A Java Swing desktop app for AES-GCM text & file encryption/decryption with password-based key derivation — a Java + applied cybersecurity portfolio project."

**Tags/topics:** `java`, `swing`, `aes`, `cryptography`, `cybersecurity`, `desktop-application`, `encryption`, `decryption`, `pbkdf2`, `student-project`

**Rules:**
- Never commit real passwords, keys, or private files — only the provided `sample.txt`.
- `.gitignore` already excludes compiled classes, IDE metadata, and generated encrypted/decrypted output.
- Keep commits small and meaningful (see day-wise plan below) rather than one giant initial commit.

### Day-wise commit plan

| Day | Focus | Files to commit | Commit message | Proof to capture |
|---|---|---|---|---|
| 1 | Setup + GUI skeleton | folder structure, `MainWindow.java` (layout only) | `feat: initial project structure and GUI layout` | Folder structure, blank GUI screenshot |
| 2 | Text I/O + events | text areas, password field, button wiring | `feat: add text input/output components and event handlers` | GUI with fields filled in |
| 3 | Crypto engine | `CryptoUtils.java`, `CaesarCipher.java` | `feat: implement AES-GCM crypto utility and educational cipher` | N/A (internal) |
| 4 | Text encrypt/decrypt wired up | `MainWindow` encrypt/decrypt handlers | `feat: wire text encryption and decryption to GUI` | Encrypted text screenshot, decrypted text screenshot |
| 5 | File encryption | `FileEncryptionService.java`, file GUI row | `feat: add file encryption and decryption support` | File chooser + encrypted file generated screenshots |
| 6 | Validation & errors | `InputValidator.java`, `CryptoException.java` | `feat: add input validation and error handling` | Wrong-password error, empty-field error screenshots |
| 7 | Testing & fixes | any bug fixes found during manual testing | `test: manual testing pass and bug fixes` | Test case results |
| 8 | Docs | `README.md`, `docs/PROJECT_GUIDE.md`, screenshots | `docs: add README, project guide, and screenshots` | README preview, repo homepage |

---

## 6. Screenshot / Proof Checklist

- [ ] Project folder structure (IDE or file explorer view)
- [ ] GUI home screen (empty state)
- [ ] Plaintext entered, before encrypting
- [ ] Encrypted ciphertext output
- [ ] Successful decryption restoring original text
- [ ] Wrong-password error message
- [ ] File selection dialog (`JFileChooser`)
- [ ] Encrypted file generated in `encrypted_files/`
- [ ] Decrypted file restored in `decrypted_files/`
- [ ] Success status message in the status bar
- [ ] Validation error (e.g., empty password)
- [ ] GitHub repository homepage
- [ ] Rendered README preview on GitHub

---

## 7. Interview Preparation

**Q1: Explain your project.**
A: It's a Java Swing desktop application that encrypts and decrypts text and files using AES in GCM mode, with the encryption key derived from a user's password via PBKDF2. I built it to practice GUI event-driven programming, Java's `javax.crypto` API, and secure-by-default patterns like random IVs and authenticated encryption, and structured it as a layered project (GUI, crypto, service, validation layers) for readability.

**Q2: Why AES-GCM instead of plain AES-CBC?**
A: GCM is an authenticated encryption mode — it produces a tag that lets decryption detect a wrong key or tampered ciphertext immediately, instead of silently returning corrupted data like CBC would with the wrong key or a padding-oracle risk.

**Q3: Why derive the key from the password instead of using the password directly?**
A: Passwords are usually short and low-entropy compared to a real AES key. PBKDF2 stretches the password through many hash iterations with a random salt, making brute-force and rainbow-table attacks far more expensive, and ensures identical passwords don't produce identical keys.

**Q4: Why generate a new IV and salt every time instead of reusing one?**
A: Reusing an IV with the same key in GCM is a serious vulnerability — it can leak information used to forge the authentication tag or break confidentiality. A fresh random IV per encryption keeps every ciphertext unique even for identical plaintext/password pairs.

**Q5: How does your app detect a wrong password?**
A: AES-GCM's decryption throws `AEADBadTagException` if the authentication tag doesn't match, which happens whenever the wrong key (i.e., wrong password) or corrupted data is used. I catch that and show a clean "wrong password or corrupted data" message instead of crashing or returning garbled text.

**Q6: What's the difference between symmetric and asymmetric encryption, and which did you use?**
A: Symmetric encryption (what I used, AES) uses the same key for encryption and decryption — fast, and appropriate here since one user encrypts and decrypts their own data. Asymmetric encryption (like RSA) uses a public/private key pair, typically for scenarios involving key exchange between two different parties.

**Q7: Why is the Caesar Cipher mode insecure, and why did you include it anyway?**
A: It only has 25 possible shift values, so it's trivially breakable by brute force. I included it purely as a labeled "educational mode" to visually demonstrate the concept of encryption before introducing the real AES implementation — it's explicitly disabled for file encryption to avoid any chance of misuse.

**Q8: How did you structure the project, and why?**
A: I separated concerns into packages: `crypto` for the pure encryption logic, `service` for file-operation orchestration, `utility` for validation, `exception` for a custom error type, and `gui` for the Swing layer. That keeps the cryptography testable independent of the UI and follows single-responsibility principle.

**Q9: What are the security limitations of this project?**
A: It's a learning project, not an audited product — it doesn't defend against host-level compromise like keyloggers, it loads whole files into memory rather than streaming (a limitation for very large files), and it hasn't been through formal security review. I documented this explicitly in the README.

**Q10: How would you extend this project for production use?**
A: I'd move to streaming encryption for large files, add a password-strength meter, consider hardware-backed key storage where available, add automated tests (JUnit) for the crypto layer, and have the crypto implementation reviewed rather than relying solely on my own judgment.

---

## 8. Educational-Use Disclaimer

This project is provided for learning Java application development and applied cryptography concepts. It is not certified for protecting classified, regulated, or otherwise high-stakes data. Always use vetted, professionally audited tools for real-world security requirements.
