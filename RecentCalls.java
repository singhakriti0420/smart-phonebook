/**
 * Circular Queue (FIFO) backed by a fixed array of size 5 to track recent calls.
 * When full, the oldest call is automatically dequeued before enqueueing the new call.
 * Built manually without any java.util collections.
 */
public class RecentCalls {

    private static final int CAPACITY = 5;

    private final Contact[] queue;
    private int front;
    private int rear;
    private int size;

    /**
     * Creates an empty RecentCalls circular queue of capacity 5.
     * Time Complexity: O(1)
     */
    public RecentCalls() {
        this.queue = new Contact[CAPACITY];
        this.front = 0;
        this.rear = -1;
        this.size = 0;
    }

    /**
     * Adds a called contact to the circular queue.
     * If the queue is already full, dequeues the oldest entry first to make room.
     *
     * Time Complexity: O(1)
     */
    public void enqueue(Contact contact) {
        if (contact == null) {
            return;
        }
        if (isFull()) {
            dequeue();
        }
        rear = (rear + 1) % CAPACITY;
        queue[rear] = contact;
        size++;
    }

    /**
     * Removes and returns the oldest contact from the front of the circular queue.
     *
     * Time Complexity: O(1)
     *
     * @return the oldest Contact, or null if the queue is empty
     */
    public Contact dequeue() {
        if (isEmpty()) {
            return null;
        }
        Contact oldest = queue[front];
        queue[front] = null; // Clear reference for garbage collection.
        front = (front + 1) % CAPACITY;
        size--;
        return oldest;
    }

    /**
     * Checks whether no recent calls are stored.
     * Time Complexity: O(1)
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Checks whether the circular queue has reached its capacity of 5.
     * Time Complexity: O(1)
     */
    public boolean isFull() {
        return size == CAPACITY;
    }

    /**
     * Returns the number of recent calls currently stored.
     * Time Complexity: O(1)
     */
    public int count() {
        return size;
    }

    /**
     * Displays recent calls in order from most recent (rear) to oldest (front),
     * showing contact name, phone number, and last spoke time.
     *
     * Time Complexity: O(n) where n is the current count (at most 5, so bounded O(1)).
     */
    public void display() {
        if (isEmpty()) {
            System.out.println("No recent calls.");
            return;
        }
        System.out.println("\n--- Recent Calls (Most Recent First) ---");
        // Walk backwards from rear to front using modulo arithmetic so newest appears first.
        int index = rear;
        for (int i = 0; i < size; i++) {
            Contact c = queue[index];
            System.out.printf(
                "%d. %-18s | %-12s | Last spoke: %s | Calls: %d%n",
                i + 1,
                c.getName(),
                PrivacyGuard.formatPhone(c.getPhone()),
                c.getFormattedLastCalled(),
                c.getCallCount()
            );
            index = (index - 1 + CAPACITY) % CAPACITY;
        }
        System.out.println("Showing " + size + " of max " + CAPACITY + " recent call(s).");
    }
}
