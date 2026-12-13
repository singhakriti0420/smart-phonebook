/**
 * Array-based Stack (LIFO) storing recently deleted Contact objects.
 * Fixed capacity of 10 contacts; built manually with a plain array (no java.util).
 */
public class RecycleBin {

    private static final int CAPACITY = 10;

    private final Contact[] stack;
    private int top;

    /**
     * Creates an empty RecycleBin stack of size 10.
     * Time Complexity: O(1)
     */
    public RecycleBin() {
        this.stack = new Contact[CAPACITY];
        this.top = -1;
    }

    /**
     * Pushes a deleted contact onto the top of the recycle bin stack.
     * Prints an error message if the contact is null or the stack is full.
     *
     * Time Complexity: O(1)
     *
     * @return true if pushed successfully, false if null or full
     */
    public boolean push(Contact contact) {
        if (contact == null) {
            System.out.println("Error: Cannot push a null contact to the recycle bin.");
            return false;
        }
        if (isFull()) {
            System.out.println("Error: Recycle bin is full (max " + CAPACITY
                    + " contacts). '" + contact.getName() + "' could not be saved.");
            return false;
        }
        stack[++top] = contact;
        return true;
    }

    /**
     * Pops and returns the most recently deleted contact from the top of the stack.
     *
     * Time Complexity: O(1)
     *
     * @return the last deleted Contact, or null if the recycle bin is empty
     */
    public Contact pop() {
        if (isEmpty()) {
            return null;
        }
        Contact popped = stack[top];
        stack[top] = null; // Clear reference for garbage collection.
        top--;
        return popped;
    }

    /**
     * Checks whether the recycle bin has no contacts.
     * Time Complexity: O(1)
     */
    public boolean isEmpty() {
        return top == -1;
    }

    /**
     * Checks whether the recycle bin has reached its maximum capacity of 10.
     * Time Complexity: O(1)
     */
    public boolean isFull() {
        return top == CAPACITY - 1;
    }

    /**
     * Returns the number of contacts currently in the recycle bin.
     * Time Complexity: O(1)
     */
    public int count() {
        return top + 1;
    }

    /**
     * Displays all deleted contacts from most recently deleted (top) to oldest (bottom).
     * Time Complexity: O(n) where n is the current count (at most 10, so bounded O(1)).
     */
    public void display() {
        if (isEmpty()) {
            System.out.println("Recycle bin is empty.");
            return;
        }
        System.out.println("\n--- Recycle Bin (Most Recently Deleted First) ---");
        int order = 1;
        for (int i = top; i >= 0; i--) {
            System.out.println(order + ". " + stack[i]);
            order++;
        }
        System.out.println("Total in recycle bin: " + count() + "/" + CAPACITY);
    }
}
