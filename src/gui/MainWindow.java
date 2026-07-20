package gui;

import crypto.CaesarCipher;
import crypto.CryptoUtils;
import exception.CryptoException;
import service.FileEncryptionService;
import utility.InputValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.io.File;

/**
 * MainWindow - the Swing GUI for the Encryption/Decryption Tool.
 *
 * Layout:
 *  - Top: mode selector (AES-GCM secure mode vs Caesar educational mode)
 *  - Center: plaintext area (top) and ciphertext area (bottom)
 *  - Password field with show/hide toggle
 *  - Encrypt / Decrypt / Copy Output / Clear buttons
 *  - File panel: choose a file, encrypt it, or decrypt it
 *  - Status bar at the bottom for success/error messages
 *
 * All crypto/file work is delegated to CryptoUtils / FileEncryptionService;
 * this class only handles layout and event wiring.
 */
public class MainWindow extends JFrame {

    private final JTextArea plainTextArea = new JTextArea();
    private final JTextArea cipherTextArea = new JTextArea();
    private final JPasswordField passwordField = new JPasswordField();
    private final JCheckBox showPasswordCheckBox = new JCheckBox("Show");
    private final JCheckBox educationalModeCheckBox = new JCheckBox("Educational Caesar Cipher mode (INSECURE - learning only)");
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel selectedFileLabel = new JLabel("No file selected");

    private final FileEncryptionService fileEncryptionService = new FileEncryptionService();
    private File selectedFile;

    public MainWindow() {
        super("Encryption Decryption Tool - Java GUI (AES-GCM)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        add(buildTextPanel(), BorderLayout.CENTER);
        add(buildControlPanel(), BorderLayout.SOUTH);

        JPanel root = (JPanel) getContentPane();
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
    }

    // -----------------------------------------------------------
    // UI construction
    // -----------------------------------------------------------

    private JComponent buildTextPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 8, 8));

        plainTextArea.setLineWrap(true);
        plainTextArea.setWrapStyleWord(true);
        cipherTextArea.setLineWrap(true);
        cipherTextArea.setWrapStyleWord(true);

        panel.add(labeledScrollArea("Plaintext (input for Encrypt / output for Decrypt)", plainTextArea));
        panel.add(labeledScrollArea("Ciphertext (output for Encrypt / input for Decrypt)", cipherTextArea));
        return panel;
    }

    private JComponent labeledScrollArea(String title, JTextArea area) {
        JPanel wrapper = new JPanel(new BorderLayout(4, 4));
        wrapper.setBorder(BorderFactory.createTitledBorder(title));
        wrapper.add(new JScrollPane(area), BorderLayout.CENTER);
        return wrapper;
    }

    private JComponent buildControlPanel() {
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));

        container.add(educationalModeCheckBox);
        container.add(buildPasswordRow());
        container.add(Box.createVerticalStrut(6));
        container.add(buildButtonRow());
        container.add(Box.createVerticalStrut(6));
        container.add(buildFileRow());
        container.add(Box.createVerticalStrut(6));
        statusLabel.setForeground(Color.DARK_GRAY);
        container.add(statusLabel);

        return container;
    }

    private JComponent buildPasswordRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.add(new JLabel("Password / Secret Key:"));
        passwordField.setColumns(20);
        row.add(passwordField);
        showPasswordCheckBox.addActionListener(e ->
                passwordField.setEchoChar(showPasswordCheckBox.isSelected() ? (char) 0 : '\u2022'));
        passwordField.setEchoChar('\u2022');
        row.add(showPasswordCheckBox);
        return row;
    }

    private JComponent buildButtonRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton encryptButton = new JButton("Encrypt Text");
        JButton decryptButton = new JButton("Decrypt Text");
        JButton copyButton = new JButton("Copy Output");
        JButton clearButton = new JButton("Clear All");

        encryptButton.addActionListener(this::onEncryptText);
        decryptButton.addActionListener(this::onDecryptText);
        copyButton.addActionListener(this::onCopyOutput);
        clearButton.addActionListener(this::onClearAll);

        row.add(encryptButton);
        row.add(decryptButton);
        row.add(copyButton);
        row.add(clearButton);
        return row;
    }

    private JComponent buildFileRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton chooseFileButton = new JButton("Choose File...");
        JButton encryptFileButton = new JButton("Encrypt File");
        JButton decryptFileButton = new JButton("Decrypt File");

        chooseFileButton.addActionListener(this::onChooseFile);
        encryptFileButton.addActionListener(this::onEncryptFile);
        decryptFileButton.addActionListener(this::onDecryptFile);

        row.add(chooseFileButton);
        row.add(selectedFileLabel);
        row.add(encryptFileButton);
        row.add(decryptFileButton);
        return row;
    }

    // -----------------------------------------------------------
    // Text encryption / decryption handlers
    // -----------------------------------------------------------

    private void onEncryptText(ActionEvent e) {
        try {
            String plainText = plainTextArea.getText();
            InputValidator.validateText(plainText, "Plaintext");
            char[] password = passwordField.getPassword();
            InputValidator.validatePassword(password);

            String result;
            if (educationalModeCheckBox.isSelected()) {
                int shift = simpleShiftFromPassword(password);
                result = CaesarCipher.encrypt(plainText, shift);
            } else {
                result = CryptoUtils.encryptText(plainText, password);
            }

            cipherTextArea.setText(result);
            showStatus("Text encrypted successfully.", false);
        } catch (CryptoException ex) {
            showStatus(ex.getMessage(), true);
        }
    }

    private void onDecryptText(ActionEvent e) {
        try {
            String cipherText = cipherTextArea.getText();
            InputValidator.validateText(cipherText, "Ciphertext");
            char[] password = passwordField.getPassword();
            InputValidator.validatePassword(password);

            String result;
            if (educationalModeCheckBox.isSelected()) {
                int shift = simpleShiftFromPassword(password);
                result = CaesarCipher.decrypt(cipherText, shift);
            } else {
                result = CryptoUtils.decryptText(cipherText, password);
            }

            plainTextArea.setText(result);
            showStatus("Text decrypted successfully.", false);
        } catch (CryptoException ex) {
            showStatus(ex.getMessage(), true);
        }
    }

    /** Educational mode only: turns the password into a 1-25 Caesar shift. */
    private int simpleShiftFromPassword(char[] password) {
        int sum = 0;
        for (char c : password) sum += c;
        return (sum % 25) + 1;
    }

    private void onCopyOutput(ActionEvent e) {
        String text = cipherTextArea.getText();
        if (text.isBlank()) {
            showStatus("Nothing to copy yet.", true);
            return;
        }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        showStatus("Output copied to clipboard.", false);
    }

    private void onClearAll(ActionEvent e) {
        plainTextArea.setText("");
        cipherTextArea.setText("");
        passwordField.setText("");
        selectedFile = null;
        selectedFileLabel.setText("No file selected");
        showStatus("Cleared.", false);
    }

    // -----------------------------------------------------------
    // File encryption / decryption handlers
    // -----------------------------------------------------------

    private void onChooseFile(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        int choice = chooser.showOpenDialog(this);
        if (choice == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            selectedFileLabel.setText(selectedFile.getName());
            showStatus("File selected: " + selectedFile.getName(), false);
        }
    }

    private void onEncryptFile(ActionEvent e) {
        if (educationalModeCheckBox.isSelected()) {
            showStatus("Educational Caesar mode does not support file encryption. Switch to secure mode.", true);
            return;
        }
        try {
            InputValidator.validateFileForReading(selectedFile);
            char[] password = passwordField.getPassword();
            InputValidator.validatePassword(password);

            File outputDir = new File("encrypted_files");
            File result = fileEncryptionService.encryptFile(selectedFile, outputDir, password);
            showStatus("File encrypted -> " + result.getPath(), false);
        } catch (CryptoException ex) {
            showStatus(ex.getMessage(), true);
        }
    }

    private void onDecryptFile(ActionEvent e) {
        if (educationalModeCheckBox.isSelected()) {
            showStatus("Educational Caesar mode does not support file decryption. Switch to secure mode.", true);
            return;
        }
        try {
            InputValidator.validateFileForReading(selectedFile);
            char[] password = passwordField.getPassword();
            InputValidator.validatePassword(password);

            File outputDir = new File("decrypted_files");
            File result = fileEncryptionService.decryptFile(selectedFile, outputDir, password);
            showStatus("File decrypted -> " + result.getPath(), false);
        } catch (CryptoException ex) {
            showStatus(ex.getMessage(), true);
        }
    }

    // -----------------------------------------------------------
    // Status helper
    // -----------------------------------------------------------

    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setForeground(isError ? new Color(180, 0, 0) : new Color(0, 120, 0));
    }
}
