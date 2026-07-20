package service;

import crypto.CryptoUtils;
import exception.CryptoException;
import utility.InputValidator;

import java.io.File;

/**
 * FileEncryptionService - the "business logic" layer for file operations.
 * The GUI never calls CryptoUtils directly for files; it goes through
 * this service, which validates input/output paths first and picks
 * sensible default output file names.
 */
public class FileEncryptionService {

    /**
     * Encrypts inputFile and writes the result next to it (or into the
     * given output directory) with a ".enc" extension appended.
     */
    public File encryptFile(File inputFile, File outputDirectory, char[] password) throws CryptoException {
        InputValidator.validateFileForReading(inputFile);
        InputValidator.validatePassword(password);

        File outputFile = new File(outputDirectory, inputFile.getName() + ".enc");
        InputValidator.validateOutputPath(outputFile);

        CryptoUtils.encryptFile(inputFile, outputFile, password);
        return outputFile;
    }

    /**
     * Decrypts an ".enc" file back to its original form. If the file
     * name ends with ".enc" that suffix is stripped for the output name;
     * otherwise "_decrypted" is appended.
     */
    public File decryptFile(File inputFile, File outputDirectory, char[] password) throws CryptoException {
        InputValidator.validateFileForReading(inputFile);
        InputValidator.validatePassword(password);

        String name = inputFile.getName();
        String restoredName = name.endsWith(".enc")
                ? name.substring(0, name.length() - 4)
                : name + "_decrypted";

        File outputFile = new File(outputDirectory, restoredName);
        InputValidator.validateOutputPath(outputFile);

        CryptoUtils.decryptFile(inputFile, outputFile, password);
        return outputFile;
    }
}
