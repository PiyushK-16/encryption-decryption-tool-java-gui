package exception;

/**
 * Custom checked exception used across the application whenever an
 * encryption, decryption, key-derivation, or file I/O operation fails.
 *
 * Keeping a dedicated exception type (instead of letting raw
 * java.security / javax.crypto exceptions leak into the GUI layer)
 * lets us show clean, user-friendly error messages while still
 * preserving the original cause for debugging/logging.
 */
public class CryptoException extends Exception {

    public CryptoException(String message) {
        super(message);
    }

    public CryptoException(String message, Throwable cause) {
        super(message, cause);
    }
}
