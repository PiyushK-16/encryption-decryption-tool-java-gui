package crypto;

/**
 * CaesarCipher - EDUCATIONAL MODE ONLY.
 *
 * This is a classic shift cipher included purely to help beginners
 * visualize what "encryption" means before jumping into AES. It shifts
 * each letter by a fixed number of positions in the alphabet.
 *
 * SECURITY WARNING: The Caesar cipher is NOT secure. It has only 25
 * possible keys and can be broken instantly by brute force or frequency
 * analysis. It must never be used to protect real data. The GUI clearly
 * labels this mode "Educational (Insecure)" and disables it for file
 * encryption.
 */
public final class CaesarCipher {

    private CaesarCipher() {
    }

    public static String encrypt(String text, int shift) {
        return shiftText(text, shift);
    }

    public static String decrypt(String text, int shift) {
        return shiftText(text, 26 - (shift % 26));
    }

    private static String shiftText(String text, int shift) {
        StringBuilder result = new StringBuilder(text.length());
        int normalizedShift = ((shift % 26) + 26) % 26;

        for (char c : text.toCharArray()) {
            if (Character.isUpperCase(c)) {
                result.append((char) ('A' + (c - 'A' + normalizedShift) % 26));
            } else if (Character.isLowerCase(c)) {
                result.append((char) ('a' + (c - 'a' + normalizedShift) % 26));
            } else {
                result.append(c); // leave digits, spaces, punctuation unchanged
            }
        }
        return result.toString();
    }
}
