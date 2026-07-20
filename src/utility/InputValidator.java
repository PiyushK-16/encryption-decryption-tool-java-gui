package utility;

import exception.CryptoException;

import java.io.File;

/**
 * InputValidator - centralizes all pre-flight checks before an encryption
 * or decryption operation runs. Keeping validation separate from the GUI
 * and crypto code makes it easy to unit test and reuse.
 */
public final class InputValidator {

    private InputValidator() {
    }

    public static void validateText(String text, String fieldName) throws CryptoException {
        if (text == null || text.isBlank()) {
            throw new CryptoException(fieldName + " cannot be empty.");
        }
    }

    public static void validatePassword(char[] password) throws CryptoException {
        if (password == null || password.length == 0) {
            throw new CryptoException("Password cannot be empty.");
        }
        if (password.length < 4) {
            throw new CryptoException("Password is too short. Use at least 4 characters.");
        }
    }

    public static void validateFileForReading(File file) throws CryptoException {
        if (file == null) {
            throw new CryptoException("No file selected.");
        }
        if (!file.exists() || !file.isFile()) {
            throw new CryptoException("Selected file does not exist: " + file.getName());
        }
        if (!file.canRead()) {
            throw new CryptoException("Selected file cannot be read (permission denied): " + file.getName());
        }
    }

    public static void validateOutputPath(File outputFile) throws CryptoException {
        if (outputFile == null) {
            throw new CryptoException("Output file path is not set.");
        }
        File parent = outputFile.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new CryptoException("Could not create output directory: " + parent.getPath());
        }
    }
}
