import java.time.LocalDate;

/**
 * Doubly Linked List storing Contact objects in memory.
 * Built manually with a private Node class (no java.util collections used).
 */
public class ContactList {

    /**
     * Doubly linked list node pointing to both previous and next nodes.
     */
    private static class Node {
        Contact data;
        Node prev;
        Node next;

        Node(Contact data) {
            this.data = data;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    /**
     * Creates an empty ContactList.
     * Time Complexity: O(1)
     */
    public ContactList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    /**
     * Inserts a new contact at the end of the doubly linked list.
     * Rejects null contacts or duplicate phone numbers.
     *
     * Time Complexity:
     * - Duplicate phone check (linear search): O(n)
     * - Insertion at tail: O(1)
     * - Overall: O(n)
     *
     * @return true if inserted successfully, false if null or duplicate phone exists
     */
    public boolean insert(Contact contact) {
        if (contact == null) {
            return false;
        }
        // Reject duplicate phone numbers using linear search.
        if (findByExactPhone(contact.getPhone()) != null) {
            return false;
        }

        Node newNode = new Node(contact);
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }
        size++;
        return true;
    }

    /**
     * Deletes the first contact whose phone or name matches the key (case-insensitive).
     * Phone match is checked exactly; name match checks exact name first, then falls back
     * to partial match only if unambiguous? Here we match exact name (case-insensitive)
     * or exact phone so accidental partial deletions do not happen.
     *
     * Time Complexity:
     * - Linear search to locate the node: O(n)
     * - Pointer unlinking in doubly linked list: O(1)
     * - Overall: O(n)
     *
     * @return the deleted Contact, or null if no match was found
     */
    public Contact deleteByNameOrPhone(String key) {
        if (key == null || key.trim().isEmpty()) {
            return null;
        }
        String target = key.trim();

        Node current = head;
        while (current != null) {
            boolean phoneMatches = current.data.getPhone().equals(target);
            boolean nameMatches = current.data.getName().equalsIgnoreCase(target);
            if (phoneMatches || nameMatches) {
                unlinkNode(current);
                return current.data;
            }
            current = current.next;
        }
        return null;
    }

    /**
     * Unlinks a given node from the doubly linked list in O(1) time.
     * Time Complexity: O(1)
     */
    private void unlinkNode(Node node) {
        if (node.prev != null) {
            node.prev.next = node.next;
        } else {
            // Deleting the head node.
            head = node.next;
        }

        if (node.next != null) {
            node.next.prev = node.prev;
        } else {
            // Deleting the tail node.
            tail = node.prev;
        }

        node.prev = null;
        node.next = null;
        size--;
    }

    /**
     * Finds a single contact by exact phone number using linear search.
     * Time Complexity: O(n)
     */
    public Contact findByExactPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        String target = phone.trim();
        Node current = head;
        while (current != null) {
            if (current.data.getPhone().equals(target)) {
                return current.data;
            }
            current = current.next;
        }
        return null;
    }

    /**
     * Finds a single contact by exact name (case-insensitive) or exact phone.
     * Time Complexity: O(n)
     */
    public Contact findByExactNameOrPhone(String key) {
        if (key == null || key.trim().isEmpty()) {
            return null;
        }
        String target = key.trim();
        Node current = head;
        while (current != null) {
            if (current.data.getPhone().equals(target)
                    || current.data.getName().equalsIgnoreCase(target)) {
                return current.data;
            }
            current = current.next;
        }
        return null;
    }

    /**
     * Modifies an existing contact identified by exact name or phone.
     * Pass null or empty string for any field you wish to keep unchanged.
     * Rejects the update if the new phone number already belongs to another contact.
     *
     * Time Complexity: O(n) for finding the contact and checking phone uniqueness.
     *
     * @return true if updated successfully, false if contact not found or phone conflict
     */
    public boolean modify(String key, String newName, String newPhone,
                          String newCity, String newTag, String newNotes) {
        Contact target = findByExactNameOrPhone(key);
        if (target == null) {
            return false;
        }

        // Check duplicate phone if phone is being changed.
        if (newPhone != null && !newPhone.trim().isEmpty()) {
            String trimmedPhone = newPhone.trim();
            if (!trimmedPhone.equals(target.getPhone())) {
                if (findByExactPhone(trimmedPhone) != null) {
                    return false;
                }
                target.setPhone(trimmedPhone);
            }
        }

        if (newName != null && !newName.trim().isEmpty()) {
            target.setName(newName);
        }
        if (newCity != null && !newCity.trim().isEmpty()) {
            target.setCity(newCity);
        }
        if (newTag != null && !newTag.trim().isEmpty()) {
            target.setTag(newTag);
        }
        if (newNotes != null && !newNotes.trim().isEmpty()) {
            target.setNotes(newNotes);
        }
        return true;
    }

    /**
     * Linear search by name (partial, case-insensitive).
     * Uses a two-pass approach so results are returned in a plain array without ArrayList.
     *
     * Time Complexity: O(n)
     */
    public Contact[] searchByName(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new Contact[0];
        }
        String needle = query.trim().toLowerCase();

        // Pass 1: count matches.
        int matchCount = 0;
        Node current = head;
        while (current != null) {
            if (current.data.getName().toLowerCase().contains(needle)) {
                matchCount++;
            }
            current = current.next;
        }

        // Pass 2: collect matches into an exact-sized array.
        Contact[] results = new Contact[matchCount];
        int index = 0;
        current = head;
        while (current != null) {
            if (current.data.getName().toLowerCase().contains(needle)) {
                results[index++] = current.data;
            }
            current = current.next;
        }
        return results;
    }

    /**
     * Linear search by phone (partial or exact).
     * Time Complexity: O(n)
     */
    public Contact[] searchByPhone(String phoneQuery) {
        if (phoneQuery == null || phoneQuery.trim().isEmpty()) {
            return new Contact[0];
        }
        String needle = phoneQuery.trim();

        int matchCount = 0;
        Node current = head;
        while (current != null) {
            if (current.data.getPhone().contains(needle)) {
                matchCount++;
            }
            current = current.next;
        }

        Contact[] results = new Contact[matchCount];
        int index = 0;
        current = head;
        while (current != null) {
            if (current.data.getPhone().contains(needle)) {
                results[index++] = current.data;
            }
            current = current.next;
        }
        return results;
    }

    /**
     * Smart multi-word linear search across name, city, tag, and notes.
     * A contact matches only if EVERY space-separated word in the query appears
     * in at least one of those fields (case-insensitive).
     *
     * Time Complexity: O(n * w), where n is contact count and w is number of query words.
     */
    public Contact[] smartSearch(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new Contact[0];
        }
        String[] words = query.trim().toLowerCase().split("\\s+");

        int matchCount = 0;
        Node current = head;
        while (current != null) {
            if (matchesAllWords(current.data, words)) {
                matchCount++;
            }
            current = current.next;
        }

        Contact[] results = new Contact[matchCount];
        int index = 0;
        current = head;
        while (current != null) {
            if (matchesAllWords(current.data, words)) {
                results[index++] = current.data;
            }
            current = current.next;
        }
        return results;
    }

    private boolean matchesAllWords(Contact contact, String[] words) {
        String searchable = (contact.getName() + " "
                + contact.getCity() + " "
                + contact.getTag() + " "
                + contact.getNotes()).toLowerCase();

        for (int i = 0; i < words.length; i++) {
            if (!searchable.contains(words[i])) {
                return false;
            }
        }
        return true;
    }

    /**
     * Linear search to filter contacts by exact tag (case-insensitive).
     * Time Complexity: O(n)
     */
    public Contact[] filterByTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            return new Contact[0];
        }
        String targetTag = tag.trim().toUpperCase();

        int matchCount = 0;
        Node current = head;
        while (current != null) {
            if (current.data.getTag().equalsIgnoreCase(targetTag)) {
                matchCount++;
            }
            current = current.next;
        }

        Contact[] results = new Contact[matchCount];
        int index = 0;
        current = head;
        while (current != null) {
            if (current.data.getTag().equalsIgnoreCase(targetTag)) {
                results[index++] = current.data;
            }
            current = current.next;
        }
        return results;
    }

    /**
     * Linear scan from head to tail to collect all contacts whose followUpDate
     * is on or before the given date, preserving their order in the list.
     *
     * Time Complexity: O(n)
     */
    public Contact[] getDueFollowUps(LocalDate asOfDate) {
        if (asOfDate == null) {
            return new Contact[0];
        }

        // Pass 1: count contacts with a due or overdue follow-up date.
        int matchCount = 0;
        Node current = head;
        while (current != null) {
            LocalDate due = current.data.getFollowUpDate();
            if (due != null && !due.isAfter(asOfDate)) {
                matchCount++;
            }
            current = current.next;
        }

        // Pass 2: collect matching contacts in head-to-tail list order.
        Contact[] results = new Contact[matchCount];
        int index = 0;
        current = head;
        while (current != null) {
            LocalDate due = current.data.getFollowUpDate();
            if (due != null && !due.isAfter(asOfDate)) {
                results[index++] = current.data;
            }
            current = current.next;
        }
        return results;
    }

    /**
     * Displays all contacts from head to tail (insertion order).
     * Time Complexity: O(n)
     */
    public void displayForward() {
        if (head == null) {
            System.out.println("Phonebook is empty.");
            return;
        }
        System.out.println("\n--- Contacts (Forward: Head -> Tail) ---");
        Node current = head;
        while (current != null) {
            System.out.println(current.data);
            current = current.next;
        }
        System.out.println("Total: " + size);
    }

    /**
     * Displays all contacts from tail to head (reverse insertion order).
     * Demonstrates backward traversal using the doubly linked list's prev pointer.
     * Time Complexity: O(n)
     */
    public void displayBackward() {
        if (tail == null) {
            System.out.println("Phonebook is empty.");
            return;
        }
        System.out.println("\n--- Contacts (Backward: Tail -> Head) ---");
        Node current = tail;
        while (current != null) {
            System.out.println(current.data);
            current = current.prev;
        }
        System.out.println("Total: " + size);
    }

    /**
     * Copies all contacts in head-to-tail order into a plain Contact[] array.
     *
     * Time Complexity: O(n)
     */
    public Contact[] toArray() {
        Contact[] array = new Contact[size];
        Node current = head;
        int index = 0;
        while (current != null) {
            array[index++] = current.data;
            current = current.next;
        }
        return array;
    }

    /**
     * Returns the number of contacts currently stored.
     * Time Complexity: O(1)
     */
    public int count() {
        return size;
    }
}
