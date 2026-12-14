import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Manages in-memory phone number privacy using a 4-digit PIN.
 * Numbers stay masked by default until the user unlocks them with the correct PIN.
 */
public class PrivacyGuard {

    // Default 4-digit PIN stored in memory only (resets to "1234" when the app restarts).
    private static String pin = "1234";

    // Controls whether phone numbers are shown in full or masked across the console.
    private static boolean numbersVisible = false;

    /**
     * Returns true if phone numbers are currently unmasked, false otherwise.
     * Time Complexity: O(1)
     */
    public static boolean isNumbersVisible() {
        return numbersVisible;
    }

    /**
     * Central helper used whenever a phone number is printed.
     * Returns the full stored phone if numbersVisible is true; otherwise masks it.
     * Does not modify the stored phone number.
     *
     * Time Complexity: O(k) where k is the phone string length.
     */
    public static String formatPhone(String phone) {
        if (numbersVisible) {
            return phone == null ? "" : phone;
        }
        return maskPhone(phone);
    }

    /**
     * Masks a phone number by keeping the first 2 digits, replacing middle characters
     * with asterisks, and keeping the last 2 digits (example: 98******33).
     *
     * Time Complexity: O(k) where k is the phone string length.
     */
    public static String maskPhone(String phone) {
        if (phone == null) {
            return "";
        }
        String trimmed = phone.trim();
        int length = trimmed.length();
        if (length == 0) {
            return "";
        }
        // If a number is 4 characters or shorter, mask all characters safely.
        if (length <= 4) {
            StringBuilder shortMask = new StringBuilder(length);
            for (int i = 0; i < length; i++) {
                shortMask.append('*');
            }
            return shortMask.toString();
        }

        StringBuilder masked = new StringBuilder(length);
        masked.append(trimmed.charAt(0));
        masked.append(trimmed.charAt(1));
        for (int i = 2; i < length - 2; i++) {
            masked.append('*');
        }
        masked.append(trimmed.charAt(length - 2));
        masked.append(trimmed.charAt(length - 1));
        return masked.toString();
    }

    /**
     * Prompts the user for the 4-digit PIN with up to 3 attempts.
     * Sets numbersVisible to true only if the entered PIN matches.
     * After 3 failed attempts, prints an error and keeps numbers masked.
     *
     * Time Complexity: O(1) (at most 3 attempts)
     */
    public static void reveal(Scanner scanner) {
        if (scanner == null) {
            System.out.println("Error: Input scanner is unavailable. Numbers remain masked.");
            return;
        }

        final int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            System.out.print("Enter 4-digit PIN (attempt " + attempt + " of " + maxAttempts + "): ");
            String entered = readTrimmedLine(scanner);
            if (entered == null) {
                System.out.println("Error: Input ended. Phone numbers remain masked.");
                return;
            }

            if (entered.equals(pin)) {
                numbersVisible = true;
                System.out.println("Success: PIN verified. Phone numbers are now visible.");
                return;
            }

            int remaining = maxAttempts - attempt;
            if (remaining > 0) {
                System.out.println("Error: Incorrect PIN. " + remaining + " attempt(s) remaining.");
            }
        }

        numbersVisible = false;
        System.out.println("Error: 3 incorrect PIN attempts. Phone numbers remain masked.");
    }

    /**
     * Hides phone numbers again by setting numbersVisible to false.
     *
     * Time Complexity: O(1)
     */
    public static void hide() {
        numbersVisible = false;
        System.out.println("Success: Phone numbers are now hidden (masked).");
    }

    /**
     * Changes the in-memory PIN after verifying the current PIN.
     * Rejects any new PIN that is not exactly 4 numeric digits.
     *
     * Time Complexity: O(1)
     */
    public static void changePin(Scanner scanner) {
        if (scanner == null) {
            System.out.println("Error: Input scanner is unavailable. PIN was not changed.");
            return;
        }

        System.out.print("Enter current 4-digit PIN: ");
        String oldPin = readTrimmedLine(scanner);
        if (oldPin == null) {
            System.out.println("Error: Input ended. PIN was not changed.");
            return;
        }

        if (!oldPin.equals(pin)) {
            System.out.println("Error: Incorrect current PIN. PIN was not changed.");
            return;
        }

        System.out.print("Enter new 4-digit PIN: ");
        String newPin = readTrimmedLine(scanner);
        if (newPin == null) {
            System.out.println("Error: Input ended. PIN was not changed.");
            return;
        }

        if (!isValidFourDigitPin(newPin)) {
            System.out.println("Error: New PIN must be exactly 4 digits (0-9). PIN was not changed.");
            return;
        }

        pin = newPin;
        System.out.println("Success: PIN changed successfully.");
    }

    /**
     * Checks that a PIN string contains exactly 4 characters and each is a digit 0-9.
     * Time Complexity: O(1)
     */
    private static boolean isValidFourDigitPin(String candidate) {
        if (candidate == null || candidate.length() != 4) {
            return false;
        }
        for (int i = 0; i < 4; i++) {
            char ch = candidate.charAt(i);
            if (ch < '0' || ch > '9') {
                return false;
            }
        }
        return true;
    }

    /**
     * Reads one line safely without crashing if standard input reaches EOF.
     */
    private static String readTrimmedLine(Scanner scanner) {
        try {
            return scanner.nextLine().trim();
        } catch (NoSuchElementException | IllegalStateException e) {
            return null;
        }
    }
}
