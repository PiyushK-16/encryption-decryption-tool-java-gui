package crypto;

import exception.CryptoException;

import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * CryptoUtils - the security core of the application.
 *
 * ALGORITHM CHOICE
 * -----------------
 * We use AES-GCM (Galois/Counter Mode), which is an "authenticated
 * encryption" mode. Unlike plain AES-CBC, GCM produces an authentication
 * tag alongside the ciphertext. That tag lets decryption detect (and
 * reject) tampering or a wrong password, instead of silently producing
 * garbage plaintext.
 *
 * KEY DERIVATION
 * ---------------
 * We never use a user's password directly as an AES key. Instead we run
 * it through PBKDF2WithHmacSHA256 with a random per-encryption salt and
 * a high iteration count. This slows down brute-force/dictionary attacks
 * and ensures two users with the same password never get the same key.
 *
 * RANDOMNESS
 * -----------
 * Both the salt and the IV (initialization vector / nonce) are generated
 * fresh with SecureRandom for every single encryption operation. Reusing
 * an IV with the same key is a critical mistake in GCM (it can leak the
 * authentication key), so we never do that.
 *
 * OUTPUT FORMAT
 * --------------
 * For text:  Base64( SALT (16 bytes) | IV (12 bytes) | CIPHERTEXT+TAG )
 * For files: raw bytes on disk in the same layout: SALT | IV | CIPHERTEXT+TAG
 *
 * Bundling salt+IV with the ciphertext means the recipient only needs
 * the password to decrypt -- nothing else has to be stored separately.
 */
public final class CryptoUtils {

    private static final String AES_MODE = "AES/GCM/NoPadding";
    private static final String KEY_DERIVATION_ALGO = "PBKDF2WithHmacSHA256";
    private static final int SALT_LENGTH_BYTES = 16;
    private static final int IV_LENGTH_BYTES = 12;      // 96-bit nonce, recommended for GCM
    private static final int GCM_TAG_LENGTH_BITS = 128; // authentication tag length
    private static final int PBKDF2_ITERATIONS = 65_536;
    private static final int AES_KEY_LENGTH_BITS = 256;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private CryptoUtils() {
        // utility class - no instances
    }

    // ---------------------------------------------------------------
    // Key derivation
    // ---------------------------------------------------------------

    /**
     * Derives a 256-bit AES key from a user-supplied password and a salt
     * using PBKDF2WithHmacSHA256. The password char[] is zeroed out after
     * use so it does not linger in memory longer than necessary.
     */
    private static SecretKey deriveKey(char[] password, byte[] salt) throws CryptoException {
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(KEY_DERIVATION_ALGO);
            PBEKeySpec spec = new PBEKeySpec(password, salt, PBKDF2_ITERATIONS, AES_KEY_LENGTH_BITS);
            byte[] keyBytes = factory.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return new SecretKeySpec(keyBytes, "AES");
        } catch (Exception e) {
            throw new CryptoException("Failed to derive encryption key from password.", e);
        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }

    // ---------------------------------------------------------------
    // Text encryption / decryption
    // ---------------------------------------------------------------

    /**
     * Encrypts plain text with a password and returns a single
     * Base64 string containing salt + iv + ciphertext.
     */
    public static String encryptText(String plainText, char[] password) throws CryptoException {
        if (plainText == null) {
            throw new CryptoException("Plaintext cannot be null.");
        }
        byte[] salt = randomBytes(SALT_LENGTH_BYTES);
        byte[] iv = randomBytes(IV_LENGTH_BYTES);
        SecretKey key = deriveKey(password, salt);

        try {
            Cipher cipher = Cipher.getInstance(AES_MODE);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
            byte[] cipherBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            ByteArrayOutputStream combined = new ByteArrayOutputStream();
            combined.write(salt);
            combined.write(iv);
            combined.write(cipherBytes);

            return Base64.getEncoder().encodeToString(combined.toByteArray());
        } catch (Exception e) {
            throw new CryptoException("Encryption failed. Please check your input and try again.", e);
        }
    }

    /**
     * Decrypts a Base64 string produced by encryptText(). Throws
     * CryptoException (wrapping AEADBadTagException) if the password is
     * wrong or the data has been tampered with.
     */
    public static String decryptText(String cipherTextBase64, char[] password) throws CryptoException {
        if (cipherTextBase64 == null || cipherTextBase64.isBlank()) {
            throw new CryptoException("Ciphertext cannot be empty.");
        }
        byte[] combined;
        try {
            combined = Base64.getDecoder().decode(cipherTextBase64.trim());
        } catch (IllegalArgumentException e) {
            throw new CryptoException("Ciphertext is not valid Base64 data.", e);
        }
        if (combined.length < SALT_LENGTH_BYTES + IV_LENGTH_BYTES) {
            throw new CryptoException("Ciphertext is too short or corrupted.");
        }

        byte[] salt = java.util.Arrays.copyOfRange(combined, 0, SALT_LENGTH_BYTES);
        byte[] iv = java.util.Arrays.copyOfRange(combined, SALT_LENGTH_BYTES, SALT_LENGTH_BYTES + IV_LENGTH_BYTES);
        byte[] cipherBytes = java.util.Arrays.copyOfRange(combined, SALT_LENGTH_BYTES + IV_LENGTH_BYTES, combined.length);

        SecretKey key = deriveKey(password, salt);

        try {
            Cipher cipher = Cipher.getInstance(AES_MODE);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
            byte[] plainBytes = cipher.doFinal(cipherBytes);
            return new String(plainBytes, StandardCharsets.UTF_8);
        } catch (AEADBadTagException e) {
            // This is GCM's authentication check failing: either the
            // password is wrong or the ciphertext was modified.
            throw new CryptoException("Decryption failed: wrong password or corrupted data.", e);
        } catch (Exception e) {
            throw new CryptoException("Decryption failed. Please check your ciphertext and password.", e);
        }
    }

    // ---------------------------------------------------------------
    // File encryption / decryption
    // ---------------------------------------------------------------

    /** Encrypts an entire file and writes salt|iv|ciphertext to the output file. */
    public static void encryptFile(File inputFile, File outputFile, char[] password) throws CryptoException {
        byte[] salt = randomBytes(SALT_LENGTH_BYTES);
        byte[] iv = randomBytes(IV_LENGTH_BYTES);
        SecretKey key = deriveKey(password, salt);

        try (InputStream in = new BufferedInputStream(new FileInputStream(inputFile));
             OutputStream out = new BufferedOutputStream(new FileOutputStream(outputFile))) {

            Cipher cipher = Cipher.getInstance(AES_MODE);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));

            out.write(salt);
            out.write(iv);

            byte[] fileBytes = in.readAllBytes();
            byte[] cipherBytes = cipher.doFinal(fileBytes);
            out.write(cipherBytes);
        } catch (IOException e) {
            throw new CryptoException("Could not read or write file: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new CryptoException("File encryption failed.", e);
        }
    }

    /** Decrypts a file produced by encryptFile() back to its original bytes. */
    public static void decryptFile(File inputFile, File outputFile, char[] password) throws CryptoException {
        try (InputStream rawIn = new BufferedInputStream(new FileInputStream(inputFile))) {
            byte[] fileData = rawIn.readAllBytes();
            if (fileData.length < SALT_LENGTH_BYTES + IV_LENGTH_BYTES) {
                throw new CryptoException("Encrypted file is too short or corrupted.");
            }

            byte[] salt = java.util.Arrays.copyOfRange(fileData, 0, SALT_LENGTH_BYTES);
            byte[] iv = java.util.Arrays.copyOfRange(fileData, SALT_LENGTH_BYTES, SALT_LENGTH_BYTES + IV_LENGTH_BYTES);
            byte[] cipherBytes = java.util.Arrays.copyOfRange(fileData, SALT_LENGTH_BYTES + IV_LENGTH_BYTES, fileData.length);

            SecretKey key = deriveKey(password, salt);

            Cipher cipher = Cipher.getInstance(AES_MODE);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
            byte[] plainBytes = cipher.doFinal(cipherBytes);

            try (OutputStream out = new BufferedOutputStream(new FileOutputStream(outputFile))) {
                out.write(plainBytes);
            }
        } catch (AEADBadTagException e) {
            throw new CryptoException("Decryption failed: wrong password or corrupted file.", e);
        } catch (IOException e) {
            throw new CryptoException("Could not read or write file: " + e.getMessage(), e);
        } catch (CryptoException e) {
            throw e;
        } catch (Exception e) {
            throw new CryptoException("File decryption failed.", e);
        }
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private static byte[] randomBytes(int length) {
        byte[] bytes = new byte[length];
        SECURE_RANDOM.nextBytes(bytes);
        return bytes;
    }
}
