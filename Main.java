import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Console entry point for the Smart Phonebook (DSA Lab - Doubly Linked List & Linear Search).
 * Uses only java.util.Scanner and standard Java arrays/classes.
 */
public class Main {

    public static void main(String[] args) {
        ContactList phonebook = new ContactList();
        preloadSampleContacts(phonebook);
        RecycleBin recycleBin = new RecycleBin();
        RecentCalls recentCalls = new RecentCalls();

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("============================================================");
        System.out.println("      SMART PHONEBOOK (In-Memory | Privacy-First DSA)       ");
        System.out.println("============================================================");
        System.out.println("Preloaded " + phonebook.count() + " sample contacts.");

        try {
            while (running) {
                printMenu();
                int choice = readInt(scanner, "Enter your choice: ");

                switch (choice) {
                    case 1:
                        handleAddContact(scanner, phonebook);
                        break;
                    case 2:
                        handleDeleteContact(scanner, phonebook, recycleBin);
                        break;
                    case 3:
                        handleModifyContact(scanner, phonebook);
                        break;
                    case 4:
                        handleSearchByName(scanner, phonebook);
                        break;
                    case 5:
                        handleSearchByPhone(scanner, phonebook);
                        break;
                    case 6:
                        handleSmartSearch(scanner, phonebook);
                        break;
                    case 7:
                        handleFilterByTag(scanner, phonebook);
                        break;
                    case 8:
                        phonebook.displayForward();
                        break;
                    case 9:
                        phonebook.displayBackward();
                        break;
                    case 10:
                        System.out.println("Total contacts in phonebook: " + phonebook.count());
                        break;
                    case 11:
                        handleRestoreLastDeleted(phonebook, recycleBin);
                        break;
                    case 12:
                        recycleBin.display();
                        break;
                    case 13:
                        handleCallContact(scanner, phonebook, recentCalls);
                        break;
                    case 14:
                        recentCalls.display();
                        break;
                    case 15:
                        handleSortByName(phonebook);
                        break;
                    case 16:
                        handleBinarySearchByName(scanner, phonebook);
                        break;
                    case 17:
                        handleSetFollowUp(scanner, phonebook);
                        break;
                    case 18:
                        handleShowDueFollowUps(phonebook);
                        break;
                    case 19:
                        handleToggleNumbersVisibility(scanner);
                        break;
                    case 20:
                        PrivacyGuard.changePin(scanner);
                        break;
                    case 0:
                        running = false;
                        System.out.println("Exiting Smart Phonebook. All in-memory data cleared.");
                        break;
                    default:
                        System.out.println("Error: Invalid menu choice. Please select 0 to 20.");
                        break;
                }
            }
        } catch (InputEndedException e) {
            System.out.println("Input ended. Exiting.");
        }

        scanner.close();
    }

    /**
     * Preloads 8 sample contacts covering different cities, tags, and business/personal notes.
     * Time Complexity: O(k * n) where k = 8 sample contacts.
     */
    private static void preloadSampleContacts(ContactList phonebook) {
        LocalDate today = LocalDate.now();

        phonebook.insert(new Contact("Ramesh Yadav", "9820112233", "Andheri", "PERSONAL", "plumber"));
        phonebook.insert(new Contact("Sneha Kulkarni", "9819223344", "Dadar", "PAID", "ordered 2 cakes"));

        Contact vikram = new Contact("Vikram Mehta", "9821334455", "Bandra", "LEAD", "wedding catering inquiry");
        vikram.setFollowUpDate(today.minusDays(1)); // Yesterday (overdue)
        phonebook.insert(vikram);

        phonebook.insert(new Contact("Suresh Patil", "9833445566", "Andheri", "NONE", "electrician"));

        Contact priya = new Contact("Priya Sharma", "9845556677", "Pune", "PENDING", "invoice #104 balance due");
        priya.setFollowUpDate(today); // Today (due)
        phonebook.insert(priya);

        phonebook.insert(new Contact("Anil Kapoor", "9867667788", "Thane", "LEAD", "office AC servicing"));
        phonebook.insert(new Contact("Meera Nair", "9892778899", "Kurla", "PAID", "monthly tiffin subscriber"));
        phonebook.insert(new Contact("Karan Joshi", "9811889900", "Powai", "PERSONAL", "college friend Java notes"));
    }

    private static void printMenu() {
        System.out.println("\n---------------------- MENU ----------------------");
        System.out.println(" 1. Add contact");
        System.out.println(" 2. Delete contact (by name or phone)");
        System.out.println(" 3. Modify contact");
        System.out.println(" 4. Search by name (linear)");
        System.out.println(" 5. Search by phone (linear)");
        System.out.println(" 6. Smart search (multi-word)");
        System.out.println(" 7. Filter by tag");
        System.out.println(" 8. Display all (forward)");
        System.out.println(" 9. Display all (backward)");
        System.out.println("10. Count contacts");
        System.out.println("11. Restore last deleted");
        System.out.println("12. View recycle bin");
        System.out.println("13. Call a contact");
        System.out.println("14. View recent calls");
        System.out.println("15. Sort by name and display");
        System.out.println("16. Binary search by name");
        System.out.println("17. Set follow-up reminder");
        System.out.println("18. Show due follow-ups");
        System.out.println("19. Reveal / Hide numbers (" + (PrivacyGuard.isNumbersVisible() ? "Currently Visible" : "Currently Masked") + ")");
        System.out.println("20. Change PIN");
        System.out.println(" 0. Exit");
        System.out.println("--------------------------------------------------");
    }

    private static void handleAddContact(Scanner scanner, ContactList phonebook) {
        String name = readNonEmptyString(scanner, "Enter name: ");
        String phone = readValidPhone(scanner, "Enter phone (7-15 digits): ");

        // Reject duplicates before asking for remaining fields.
        if (phonebook.findByExactPhone(phone) != null) {
            System.out.println("Error: A contact with phone '" + PrivacyGuard.formatPhone(phone) + "' already exists.");
            return;
        }

        System.out.print("Enter city (optional): ");
        String city = readLine(scanner).trim();

        String tag = readValidTag(scanner, "Enter tag (LEAD/PAID/PENDING/PERSONAL/NONE, blank=NONE): ", true);

        System.out.print("Enter notes (one line, optional): ");
        String notes = readLine(scanner).trim();

        Contact contact = new Contact(name, phone, city, tag, notes);
        if (phonebook.insert(contact)) {
            System.out.println("Success: Contact added with ID #" + contact.getId() + ".");
        } else {
            System.out.println("Error: Could not add contact (duplicate phone).");
        }
    }

    private static void handleDeleteContact(Scanner scanner, ContactList phonebook, RecycleBin recycleBin) {
        String key = readNonEmptyString(scanner, "Enter exact name or phone to delete: ");
        Contact deleted = phonebook.deleteByNameOrPhone(key);
        if (deleted == null) {
            System.out.println("Error: No contact found matching '" + key + "'.");
        } else {
            System.out.println("Success: Deleted contact -> " + deleted.getName()
                    + " (" + PrivacyGuard.formatPhone(deleted.getPhone()) + ")");
            if (recycleBin.push(deleted)) {
                System.out.println("Moved contact to recycle bin.");
            }
        }
    }

    private static void handleModifyContact(Scanner scanner, ContactList phonebook) {
        String key = readNonEmptyString(scanner, "Enter exact name or phone to modify: ");
        Contact existing = phonebook.findByExactNameOrPhone(key);
        if (existing == null) {
            System.out.println("Error: No contact found matching '" + key + "'.");
            return;
        }

        System.out.println("Current details:");
        existing.printCard();
        System.out.println("Leave a field blank and press Enter to keep its current value.");

        System.out.print("New name [" + existing.getName() + "]: ");
        String newName = readLine(scanner).trim();

        String newPhone = "";
        while (true) {
            System.out.print("New phone [" + PrivacyGuard.formatPhone(existing.getPhone()) + "]: ");
            String input = readLine(scanner).trim();
            if (input.isEmpty()) {
                break;
            }
            if (!Contact.isValidPhone(input)) {
                System.out.println("Error: Phone must be 7-15 digits only.");
                continue;
            }
            if (!input.equals(existing.getPhone()) && phonebook.findByExactPhone(input) != null) {
                System.out.println("Error: Phone '" + PrivacyGuard.formatPhone(input) + "' already belongs to another contact.");
                continue;
            }
            newPhone = input;
            break;
        }

        System.out.print("New city [" + existing.getCity() + "]: ");
        String newCity = readLine(scanner).trim();

        String newTag = readValidTagOrBlank(
                scanner,
                "New tag [" + existing.getTag() + "] (LEAD/PAID/PENDING/PERSONAL/NONE, blank=keep): "
        );

        System.out.print("New notes [" + existing.getNotes() + "]: ");
        String newNotes = readLine(scanner).trim();

        boolean updated = phonebook.modify(key, newName, newPhone, newCity, newTag, newNotes);
        if (updated) {
            System.out.println("Success: Contact updated.");
            existing.printCard();
        } else {
            System.out.println("Error: Could not update contact.");
        }
    }

    private static void handleSearchByName(Scanner scanner, ContactList phonebook) {
        String query = readNonEmptyString(scanner, "Enter name (or partial name) to search: ");
        Contact[] results = phonebook.searchByName(query);
        printSearchResults(results, "name '" + query + "'");
    }

    private static void handleSearchByPhone(Scanner scanner, ContactList phonebook) {
        String query = readNonEmptyString(scanner, "Enter phone (or digits) to search: ");
        Contact[] results = phonebook.searchByPhone(query);
        printSearchResults(results, "phone '" + query + "'");
    }

    private static void handleSmartSearch(Scanner scanner, ContactList phonebook) {
        String query = readNonEmptyString(scanner, "Enter smart search keywords (e.g., 'plumber andheri'): ");
        Contact[] results = phonebook.smartSearch(query);
        printSearchResults(results, "keywords '" + query + "'");
    }

    private static void handleFilterByTag(Scanner scanner, ContactList phonebook) {
        String tag = readValidTag(scanner, "Enter tag to filter (LEAD/PAID/PENDING/PERSONAL/NONE): ", false);
        Contact[] results = phonebook.filterByTag(tag);
        printSearchResults(results, "tag [" + tag + "]");
    }

    /**
     * Pops the most recently deleted contact from the RecycleBin stack and inserts
     * it back into ContactList, preserving its original tag and notes.
     *
     * Time Complexity: O(1) stack pop + O(n) duplicate-phone check in ContactList.insert -> O(n)
     */
    private static void handleRestoreLastDeleted(ContactList phonebook, RecycleBin recycleBin) {
        if (recycleBin.isEmpty()) {
            System.out.println("Recycle bin empty.");
            return;
        }

        Contact restored = recycleBin.pop();
        if (restored == null) {
            System.out.println("Recycle bin empty.");
            return;
        }

        if (phonebook.insert(restored)) {
            System.out.println("Success: Restored contact '" + restored.getName()
                    + "' (" + PrivacyGuard.formatPhone(restored.getPhone()) + ") [Tag: " + restored.getTag()
                    + ", Notes: " + (restored.getNotes().isEmpty() ? "-" : restored.getNotes()) + "].");
        } else {
            // Keep the contact in the recycle bin so it is not lost on phone conflict.
            recycleBin.push(restored);
            System.out.println("Error: Cannot restore '" + restored.getName()
                    + "' because phone '" + PrivacyGuard.formatPhone(restored.getPhone()) + "' already exists in the phonebook.");
        }
    }

    /**
     * Finds a contact by name, simulates a call, updates callCount and lastCalled,
     * and records the contact in the RecentCalls circular queue.
     *
     * Time Complexity: O(n) linear name search + O(1) circular queue enqueue -> O(n)
     */
    private static void handleCallContact(Scanner scanner, ContactList phonebook, RecentCalls recentCalls) {
        Contact target = selectContactByName(scanner, phonebook, "Enter contact name to call: ", "Call cancelled.");
        if (target == null) {
            return;
        }

        target.setCallCount(target.getCallCount() + 1);
        target.setLastCalled(LocalDateTime.now());
        recentCalls.enqueue(target);

        System.out.println("Success: Calling " + target.getName()
                + " (" + PrivacyGuard.formatPhone(target.getPhone()) + ")...");
        System.out.println("Call ended. Call count: " + target.getCallCount()
                + " | Last spoke: " + target.getFormattedLastCalled());
        target.printCard();
    }

    /**
     * Copies contacts into a plain array, sorts them alphabetically by name
     * using manual Merge Sort, and displays the sorted list.
     *
     * Time Complexity: O(n log n)
     */
    private static void handleSortByName(ContactList phonebook) {
        Contact[] contacts = SortSearch.copyToArray(phonebook);
        if (contacts.length == 0) {
            System.out.println("Phonebook is empty.");
            return;
        }

        SortSearch.mergeSort(contacts);
        System.out.println("\n--- Contacts Sorted by Name (Merge Sort, A -> Z) ---");
        for (int i = 0; i < contacts.length; i++) {
            System.out.println(contacts[i]);
        }
        System.out.println("Success: Sorted and displayed " + contacts.length + " contact(s).");
    }

    /**
     * Copies contacts into an array, sorts by name with Merge Sort, then runs
     * both Linear Search and Binary Search for the same exact name and displays
     * their comparison counts side by side.
     *
     * Time Complexity: O(n log n) sort + O(n) linear search + O(log n) binary search
     */
    private static void handleBinarySearchByName(Scanner scanner, ContactList phonebook) {
        Contact[] contacts = SortSearch.copyToArray(phonebook);
        if (contacts.length == 0) {
            System.out.println("Phonebook is empty. No contacts to search.");
            return;
        }

        SortSearch.mergeSort(contacts);
        String name = readNonEmptyString(scanner, "Enter exact name to search: ");

        int linearIndex = SortSearch.linearSearchByName(contacts, name);
        int linearComparisons = SortSearch.getLastComparisons();

        int binaryIndex = SortSearch.binarySearchByName(contacts, name);
        int binaryComparisons = SortSearch.getLastComparisons();

        if (binaryIndex != -1) {
            System.out.println("Success: Found contact matching '" + name + "' at sorted index " + binaryIndex + ".");
            contacts[binaryIndex].printCard();
        } else {
            System.out.println("Error: No contact found with exact name '" + name + "'.");
        }

        System.out.println("Comparison count summary (" + contacts.length + " contacts):");
        System.out.println("  Linear Search : " + linearComparisons + " comparison(s)"
                + (linearIndex != -1 ? " [index " + linearIndex + "]" : " [not found]"));
        System.out.println("  Binary Search : " + binaryComparisons + " comparison(s)"
                + (binaryIndex != -1 ? " [index " + binaryIndex + "]" : " [not found]"));
    }

    /**
     * Finds a contact by name and sets or clears its followUpDate (yyyy-MM-dd).
     * Rejects invalid dates and allows a blank input to clear the reminder.
     *
     * Time Complexity: O(n) linear name search + O(1) date update
     */
    private static void handleSetFollowUp(Scanner scanner, ContactList phonebook) {
        Contact target = selectContactByName(
                scanner,
                phonebook,
                "Enter contact name for follow-up reminder: ",
                "Follow-up update cancelled."
        );
        if (target == null) {
            return;
        }

        System.out.println("Selected: " + target.getName()
                + " | Current follow-up: " + target.getFormattedFollowUpDate());

        while (true) {
            System.out.print("Enter follow-up date (yyyy-MM-dd, leave blank to clear): ");
            String input = readLine(scanner).trim();
            if (input.isEmpty()) {
                target.setFollowUpDate(null);
                System.out.println("Success: Follow-up reminder cleared for " + target.getName() + ".");
                return;
            }
            try {
                LocalDate parsedDate = LocalDate.parse(input);
                target.setFollowUpDate(parsedDate);
                System.out.println("Success: Follow-up reminder set for " + target.getName()
                        + " on " + parsedDate + ".");
                return;
            } catch (DateTimeParseException e) {
                System.out.println("Error: Invalid date. Use yyyy-MM-dd (e.g., 2026-12-20) or leave blank to clear.");
            }
        }
    }

    /**
     * Shared helper that searches contacts by name and resolves multiple partial matches
     * by preferring an exact name match or asking the user to pick one.
     *
     * Time Complexity: O(n)
     */
    private static Contact selectContactByName(Scanner scanner, ContactList phonebook,
                                                 String prompt, String cancelMessage) {
        String query = readNonEmptyString(scanner, prompt);
        Contact[] matches = phonebook.searchByName(query);

        if (matches.length == 0) {
            System.out.println("Error: No contact found with name matching '" + query + "'.");
            return null;
        }
        if (matches.length == 1) {
            return matches[0];
        }

        // Prefer an exact case-insensitive name match if multiple partial matches exist.
        for (int i = 0; i < matches.length; i++) {
            if (matches[i].getName().equalsIgnoreCase(query)) {
                return matches[i];
            }
        }

        System.out.println("Multiple contacts matched '" + query + "':");
        for (int i = 0; i < matches.length; i++) {
            System.out.println((i + 1) + ". " + matches[i].getName()
                    + " (" + PrivacyGuard.formatPhone(matches[i].getPhone()) + ")");
        }
        while (true) {
            int selection = readInt(scanner, "Select contact number (0 to cancel): ");
            if (selection == 0) {
                System.out.println(cancelMessage);
                return null;
            }
            if (selection >= 1 && selection <= matches.length) {
                return matches[selection - 1];
            }
            System.out.println("Error: Please enter a number between 0 and " + matches.length + ".");
        }
    }

    /**
     * Linearly scans ContactList and displays contacts whose followUpDate is today
     * or earlier, preserving their insertion order in the doubly linked list.
     *
     * Time Complexity: O(n)
     */
    private static void handleShowDueFollowUps(ContactList phonebook) {
        LocalDate today = LocalDate.now();
        Contact[] dueContacts = phonebook.getDueFollowUps(today);

        if (dueContacts.length == 0) {
            System.out.println("No follow-ups due on or before " + today + ".");
            return;
        }

        System.out.println("\n--- Due Follow-Ups (as of " + today + ") ---");
        for (int i = 0; i < dueContacts.length; i++) {
            Contact contact = dueContacts[i];
            String status = contact.getFollowUpDate().isBefore(today) ? "OVERDUE" : "DUE TODAY";
            System.out.println((i + 1) + ". [" + status + "] Follow-up: " + contact.getFollowUpDate());
            contact.printCard();
        }
        System.out.println("Total due follow-ups: " + dueContacts.length);
    }

    /**
     * Toggles phone number visibility: asks for PIN to reveal if hidden,
     * or hides numbers again if currently visible.
     */
    private static void handleToggleNumbersVisibility(Scanner scanner) {
        if (PrivacyGuard.isNumbersVisible()) {
            PrivacyGuard.hide();
        } else {
            PrivacyGuard.reveal(scanner);
        }
    }

    private static void printSearchResults(Contact[] results, String label) {
        if (results.length == 0) {
            System.out.println("No contacts found for " + label + ".");
            return;
        }
        System.out.println("Found " + results.length + " contact(s) for " + label + ":");
        for (int i = 0; i < results.length; i++) {
            results[i].printCard();
        }
    }

    // --- Input Validation Helpers ---

    private static class InputEndedException extends RuntimeException {
    }

    /**
     * Reads one line from the Scanner, converting EOF (NoSuchElementException)
     * into InputEndedException so callers exit cleanly instead of crashing.
     */
    private static String readLine(Scanner scanner) {
        try {
            return scanner.nextLine();
        } catch (NoSuchElementException e) {
            throw new InputEndedException();
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = readLine(scanner).trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid integer.");
            }
        }
    }

    private static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = readLine(scanner).trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Error: Input cannot be empty.");
        }
    }

    private static String readValidPhone(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String phone = readLine(scanner).trim();
            if (Contact.isValidPhone(phone)) {
                return phone;
            }
            System.out.println("Error: Invalid phone number. Enter 7 to 15 digits only.");
        }
    }

    private static String readValidTag(Scanner scanner, String prompt, boolean allowBlank) {
        while (true) {
            System.out.print(prompt);
            String tag = readLine(scanner).trim();
            if (tag.isEmpty() && allowBlank) {
                return "NONE";
            }
            if (Contact.isValidTag(tag)) {
                return tag.toUpperCase();
            }
            System.out.println("Error: Invalid tag. Choose LEAD, PAID, PENDING, PERSONAL, or NONE.");
        }
    }

    private static String readValidTagOrBlank(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String tag = readLine(scanner).trim();
            if (tag.isEmpty()) {
                return "";
            }
            if (Contact.isValidTag(tag)) {
                return tag.toUpperCase();
            }
            System.out.println("Error: Invalid tag. Choose LEAD, PAID, PENDING, PERSONAL, or NONE.");
        }
    }
}
