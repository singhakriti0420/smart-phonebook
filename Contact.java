import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single contact in the Smart Phonebook.
 * Pure Java POJO (Plain Old Java Object) with no java.util dependencies.
 */
public class Contact {
    // Auto-increment counter for unique contact IDs.
    private static int nextId = 1;

    // Allowed business/personal tag values.
    public static final String[] VALID_TAGS = {
        "LEAD", "PAID", "PENDING", "PERSONAL", "NONE"
    };

    // Formatter for displaying lastCalled timestamps cleanly in the console.
    private static final DateTimeFormatter CALL_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final int id;
    private String name;
    private String phone;
    private String city;
    private String tag;
    private String notes;
    private int callCount;
    private LocalDateTime lastCalled;
    private LocalDate followUpDate;

    /**
     * Constructs a new Contact and assigns an auto-incremented ID.
     * Time Complexity: O(1)
     */
    public Contact(String name, String phone, String city, String tag, String notes) {
        this.id = nextId++;
        this.name = cleanText(name);
        this.phone = cleanText(phone);
        this.city = cleanText(city);
        this.tag = normalizeTag(tag);
        this.notes = cleanText(notes);
        this.callCount = 0;
        this.lastCalled = null;
        this.followUpDate = null;
    }

    /**
     * Trims input text and converts null to an empty string.
     * Time Complexity: O(k) where k is the string length (effectively O(1) for short fields).
     */
    private static String cleanText(String value) {
        return value == null ? "" : value.trim();
    }

    /**
     * Checks whether the given tag matches one of the allowed tags (case-insensitive).
     * Time Complexity: O(1) because VALID_TAGS has a fixed size of 5.
     */
    public static boolean isValidTag(String tag) {
        if (tag == null) {
            return false;
        }
        String upper = tag.trim().toUpperCase();
        for (int i = 0; i < VALID_TAGS.length; i++) {
            if (VALID_TAGS[i].equals(upper)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Normalizes a tag to uppercase, defaulting to "NONE" if blank or null.
     * Time Complexity: O(1)
     */
    public static String normalizeTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            return "NONE";
        }
        String upper = tag.trim().toUpperCase();
        return isValidTag(upper) ? upper : "NONE";
    }

    /**
     * Validates a phone number: must contain only digits (after optional trimming)
     * and have length between 7 and 15 digits.
     * Time Complexity: O(k) where k is the phone string length.
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null) {
            return false;
        }
        String trimmed = phone.trim();
        int len = trimmed.length();
        if (len < 7 || len > 15) {
            return false;
        }
        for (int i = 0; i < len; i++) {
            char ch = trimmed.charAt(i);
            if (ch < '0' || ch > '9') {
                return false;
            }
        }
        return true;
    }

    // --- Getters and Setters (all O(1)) ---

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = cleanText(name);
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = cleanText(phone);
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = cleanText(city);
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = normalizeTag(tag);
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = cleanText(notes);
    }

    public int getCallCount() {
        return callCount;
    }

    public void setCallCount(int callCount) {
        this.callCount = callCount < 0 ? 0 : callCount;
    }

    public LocalDateTime getLastCalled() {
        return lastCalled;
    }

    public void setLastCalled(LocalDateTime lastCalled) {
        this.lastCalled = lastCalled;
    }

    public LocalDate getFollowUpDate() {
        return followUpDate;
    }

    public void setFollowUpDate(LocalDate followUpDate) {
        this.followUpDate = followUpDate;
    }

    /**
     * Returns a formatted timestamp of the last call, or "Never" if never called.
     * Time Complexity: O(1)
     */
    public String getFormattedLastCalled() {
        return lastCalled == null ? "Never" : lastCalled.format(CALL_TIME_FORMATTER);
    }

    /**
     * Returns the follow-up date as yyyy-MM-dd, or "None" if no reminder is set.
     * Time Complexity: O(1)
     */
    public String getFormattedFollowUpDate() {
        return followUpDate == null ? "None" : followUpDate.toString();
    }

    /**
     * Displays this contact in a readable context-card format.
     * Phone number visibility is controlled centrally by PrivacyGuard.
     * Time Complexity: O(1)
     */
    public void printCard() {
        System.out.println("------------------------------------------------------------");
        System.out.println("ID         : " + id + " | Name: " + name + " | Phone: " + PrivacyGuard.formatPhone(phone));
        System.out.println("City       : " + (city.isEmpty() ? "-" : city) + " | Tag: [" + tag + "]");
        System.out.println("Notes      : " + (notes.isEmpty() ? "-" : notes));
        System.out.println("Calls made : " + callCount + " | Last spoke: " + getFormattedLastCalled());
        System.out.println("Follow-up  : " + getFormattedFollowUpDate());
        System.out.println("------------------------------------------------------------");
    }

    @Override
    public String toString() {
        return String.format(
            "#%d | %-18s | %-12s | %-12s | %-8s | %s",
            id,
            name,
            PrivacyGuard.formatPhone(phone),
            city.isEmpty() ? "-" : city,
            tag,
            notes.isEmpty() ? "-" : notes
        );
    }
}
