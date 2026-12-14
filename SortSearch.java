/**
 * Manual sorting and searching algorithms on Contact[] arrays.
 * Pure Java with no java.util collections and no Arrays.sort.
 */
public class SortSearch {

    // Stores the comparison count from the most recent search call.
    private static int lastComparisons = 0;

    /**
     * Returns the number of name comparisons performed by the last search call.
     * Time Complexity: O(1)
     */
    public static int getLastComparisons() {
        return lastComparisons;
    }

    /**
     * Copies all contacts from a ContactList into a new Contact[] array.
     *
     * Time Complexity: O(n), where n is the number of contacts in the list.
     */
    public static Contact[] copyToArray(ContactList list) {
        if (list == null) {
            return new Contact[0];
        }
        return list.toArray();
    }

    /**
     * Sorts a Contact[] array in-place by name (case-insensitive, A -> Z)
     * using manual Merge Sort.
     *
     * Time Complexity: O(n log n) in best, average, and worst cases.
     * Space Complexity: O(n) for temporary arrays during merging.
     */
    public static void mergeSort(Contact[] array) {
        if (array == null || array.length <= 1) {
            return;
        }
        mergeSort(array, 0, array.length - 1);
    }

    /**
     * Recursively splits the array into halves and merges the sorted halves.
     *
     * Time Complexity: O(n log n)
     */
    private static void mergeSort(Contact[] array, int left, int right) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(array, left, mid);
        mergeSort(array, mid + 1, right);
        merge(array, left, mid, right);
    }

    /**
     * Merges two sorted subarrays: array[left..mid] and array[mid+1..right].
     * Uses <= so equal names keep their original relative order (stable sort).
     *
     * Time Complexity: O(right - left + 1), which is O(n) per level.
     */
    private static void merge(Contact[] array, int left, int mid, int right) {
        int leftSize = mid - left + 1;
        int rightSize = right - mid;

        Contact[] leftTemp = new Contact[leftSize];
        Contact[] rightTemp = new Contact[rightSize];

        for (int i = 0; i < leftSize; i++) {
            leftTemp[i] = array[left + i];
        }
        for (int j = 0; j < rightSize; j++) {
            rightTemp[j] = array[mid + 1 + j];
        }

        int i = 0;
        int j = 0;
        int k = left;

        while (i < leftSize && j < rightSize) {
            if (compareNamesIgnoreCase(leftTemp[i], rightTemp[j]) <= 0) {
                array[k++] = leftTemp[i++];
            } else {
                array[k++] = rightTemp[j++];
            }
        }

        while (i < leftSize) {
            array[k++] = leftTemp[i++];
        }
        while (j < rightSize) {
            array[k++] = rightTemp[j++];
        }
    }

    /**
     * Compares two contacts by name (case-insensitive), handling null safely.
     * Time Complexity: O(k), where k is the shorter name length.
     */
    private static int compareNamesIgnoreCase(Contact a, Contact b) {
        String nameA = (a == null || a.getName() == null) ? "" : a.getName();
        String nameB = (b == null || b.getName() == null) ? "" : b.getName();
        return nameA.compareToIgnoreCase(nameB);
    }

    /**
     * Performs Binary Search for an exact name (case-insensitive) on an array
     * that is already sorted by name. Counts the number of name comparisons
     * made (retrievable via getLastComparisons()).
     *
     * Time Complexity: O(log n) in worst/average case, O(1) in best case.
     *
     * @return the index of a matching contact in sortedArray, or -1 if not found
     */
    public static int binarySearchByName(Contact[] sortedArray, String name) {
        lastComparisons = 0;
        if (sortedArray == null || sortedArray.length == 0 || name == null || name.trim().isEmpty()) {
            return -1;
        }

        String target = name.trim();
        int low = 0;
        int high = sortedArray.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            Contact candidate = sortedArray[mid];
            String candidateName = (candidate == null || candidate.getName() == null) ? "" : candidate.getName();

            lastComparisons++;
            int cmp = candidateName.compareToIgnoreCase(target);
            if (cmp == 0) {
                return mid;
            } else if (cmp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    /**
     * Performs Linear Search for an exact name (case-insensitive) across an array.
     * Counts the number of name comparisons made (retrievable via getLastComparisons()).
     *
     * Time Complexity: O(n) in worst/average case, O(1) in best case.
     *
     * @return the index of the first matching contact, or -1 if not found
     */
    public static int linearSearchByName(Contact[] array, String name) {
        lastComparisons = 0;
        if (array == null || array.length == 0 || name == null || name.trim().isEmpty()) {
            return -1;
        }

        String target = name.trim();
        for (int i = 0; i < array.length; i++) {
            if (array[i] != null) {
                lastComparisons++;
                if (array[i].getName().equalsIgnoreCase(target)) {
                    return i;
                }
            }
        }
        return -1;
    }
}
