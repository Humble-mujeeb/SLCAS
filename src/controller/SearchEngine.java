package controller;

import model.LibraryItem;
import java.util.ArrayList;
import java.util.List;

/**
 * SearchEngine contains all search and sort algorithm implementations.
 * This class demonstrates the use of multiple algorithms as required by the project brief:
 *
 * SEARCH ALGORITHMS:
 *  1. Linear Search  - scans every item one by one (works on unsorted lists)
 *  2. Binary Search  - fast search by splitting in half (requires sorted list)
 *  3. Recursive Search - uses recursion to scan items
 *
 * SORT ALGORITHMS (each implemented for Title, Author, and Year):
 *  1. Selection Sort - finds the minimum and swaps it to the front
 *  2. Insertion Sort - picks each item and inserts it in the right position
 *  3. Merge Sort     - splits list in half, sorts each half, then merges
 */
public class SearchEngine {

    // ==================== SEARCH ALGORITHMS ====================

    /**
     * LINEAR SEARCH by title.
     * Checks every item one by one from start to finish.
     * Time complexity: O(n) — has to look at every item in the worst case.
     * Works on both sorted and unsorted lists.
     * Returns all items whose title CONTAINS the keyword (partial match).
     */
    public List<LibraryItem> linearSearchByTitle(List<LibraryItem> items, String keyword) {
        List<LibraryItem> results = new ArrayList<>();
        for (LibraryItem item : items) {
            // toLowerCase() makes the search case-insensitive
            if (item.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                results.add(item);
            }
        }
        return results;
    }

    /**
     * LINEAR SEARCH by author.
     * Same approach as title search but checks the author field.
     */
    public List<LibraryItem> linearSearchByAuthor(List<LibraryItem> items, String keyword) {
        List<LibraryItem> results = new ArrayList<>();
        for (LibraryItem item : items) {
            if (item.getAuthor().toLowerCase().contains(keyword.toLowerCase())) {
                results.add(item);
            }
        }
        return results;
    }

    /**
     * LINEAR SEARCH by item type (Book, Magazine, Journal).
     * Returns all items that match the given type exactly (case-insensitive).
     */
    public List<LibraryItem> linearSearchByType(List<LibraryItem> items, String type) {
        List<LibraryItem> results = new ArrayList<>();
        for (LibraryItem item : items) {
            if (item.getItemType().equalsIgnoreCase(type)) {
                results.add(item);
            }
        }
        return results;
    }

    /**
     * BINARY SEARCH by title.
     * Works by repeatedly splitting the search range in half.
     * IMPORTANT: The list MUST be sorted by title before calling this.
     * Time complexity: O(log n) — much faster than linear on large lists.
     * Returns a single exact match, or null if not found.
     */
    public LibraryItem binarySearchByTitle(List<LibraryItem> sortedItems, String title) {
        int low  = 0;
        int high = sortedItems.size() - 1;

        while (low <= high) {
            int mid = (low + high) / 2; // find the middle index
            String midTitle  = sortedItems.get(mid).getTitle().toLowerCase();
            int comparison   = midTitle.compareTo(title.toLowerCase());

            if (comparison == 0) {
                return sortedItems.get(mid); // exact match found
            } else if (comparison < 0) {
                low = mid + 1;  // target is in the RIGHT half
            } else {
                high = mid - 1; // target is in the LEFT half
            }
        }
        return null; // not found
    }

    /**
     * RECURSIVE SEARCH by title.
     * Uses recursion to move through the list one item at a time.
     * Base case: when index reaches the end of the list, return results.
     * Recursive case: check current item, then call self with index + 1.
     *
     * @param items   - the full list to search
     * @param keyword - search term
     * @param index   - current position in the list (start with 0)
     * @param results - accumulating list of matches (start with empty ArrayList)
     */
    public List<LibraryItem> recursiveSearchByTitle(List<LibraryItem> items,
                                                    String keyword, int index,
                                                    List<LibraryItem> results) {
        // Base case: reached end of list — return what we have
        if (index == items.size()) {
            return results;
        }

        // Check current item for a match
        if (items.get(index).getTitle().toLowerCase().contains(keyword.toLowerCase())) {
            results.add(items.get(index));
        }

        // Recursive call: move to the next item
        return recursiveSearchByTitle(items, keyword, index + 1, results);
    }

    // ==================== SELECTION SORT ====================
    // How it works: scan the unsorted part, find the smallest item, swap it to front.
    // Repeat until all items are sorted.
    // Time complexity: O(n²)

    /** Selection Sort by title (A → Z) */
    public List<LibraryItem> selectionSortByTitle(List<LibraryItem> items) {
        List<LibraryItem> list = new ArrayList<>(items); // work on a copy
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            int minIndex = i; // assume current position has the minimum
            for (int j = i + 1; j < n; j++) {
                // Find the item with the smallest title in the remaining unsorted part
                if (list.get(j).getTitle().compareToIgnoreCase(list.get(minIndex).getTitle()) < 0) {
                    minIndex = j;
                }
            }
            // Swap the found minimum with the current position
            LibraryItem temp = list.get(minIndex);
            list.set(minIndex, list.get(i));
            list.set(i, temp);
        }
        return list;
    }

    /** Selection Sort by author (A → Z) */
    public List<LibraryItem> selectionSortByAuthor(List<LibraryItem> items) {
        List<LibraryItem> list = new ArrayList<>(items);
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < n; j++) {
                if (list.get(j).getAuthor().compareToIgnoreCase(list.get(minIndex).getAuthor()) < 0) {
                    minIndex = j;
                }
            }
            LibraryItem temp = list.get(minIndex);
            list.set(minIndex, list.get(i));
            list.set(i, temp);
        }
        return list;
    }

    /** Selection Sort by year (oldest → newest) */
    public List<LibraryItem> selectionSortByYear(List<LibraryItem> items) {
        List<LibraryItem> list = new ArrayList<>(items);
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < n; j++) {
                if (list.get(j).getYear() < list.get(minIndex).getYear()) {
                    minIndex = j;
                }
            }
            LibraryItem temp = list.get(minIndex);
            list.set(minIndex, list.get(i));
            list.set(i, temp);
        }
        return list;
    }

    // ==================== INSERTION SORT ====================
    // How it works: pick each item and insert it into the correct position
    // in the already-sorted section on the left, like sorting playing cards.
    // Time complexity: O(n²)

    /** Insertion Sort by title (A → Z) */
    public List<LibraryItem> insertionSortByTitle(List<LibraryItem> items) {
        List<LibraryItem> list = new ArrayList<>(items);
        int n = list.size();
        for (int i = 1; i < n; i++) {
            LibraryItem key = list.get(i); // the item we're currently placing
            int j = i - 1;
            // Shift items that are greater than key one position to the right
            while (j >= 0 && list.get(j).getTitle().compareToIgnoreCase(key.getTitle()) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key); // place key in its correct sorted position
        }
        return list;
    }

    /** Insertion Sort by author (A → Z) */
    public List<LibraryItem> insertionSortByAuthor(List<LibraryItem> items) {
        List<LibraryItem> list = new ArrayList<>(items);
        int n = list.size();
        for (int i = 1; i < n; i++) {
            LibraryItem key = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j).getAuthor().compareToIgnoreCase(key.getAuthor()) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
        return list;
    }

    /** Insertion Sort by year (oldest → newest) */
    public List<LibraryItem> insertionSortByYear(List<LibraryItem> items) {
        List<LibraryItem> list = new ArrayList<>(items);
        int n = list.size();
        for (int i = 1; i < n; i++) {
            LibraryItem key = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j).getYear() > key.getYear()) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
        return list;
    }

    // ==================== MERGE SORT ====================
    // How it works: recursively split the list in half until each part has 1 item,
    // then merge the halves back together in sorted order.
    // Time complexity: O(n log n) — most efficient of the three sorts.

    /** Merge Sort by title (A → Z) — uses recursion */
    public List<LibraryItem> mergeSortByTitle(List<LibraryItem> items) {
        if (items.size() <= 1) return items; // base case: already sorted

        int mid = items.size() / 2;
        // Recursively sort left and right halves
        List<LibraryItem> left  = mergeSortByTitle(new ArrayList<>(items.subList(0, mid)));
        List<LibraryItem> right = mergeSortByTitle(new ArrayList<>(items.subList(mid, items.size())));
        return mergeByTitle(left, right); // merge the two sorted halves
    }

    /** Helper: merges two sorted lists into one sorted list (by title) */
    private List<LibraryItem> mergeByTitle(List<LibraryItem> left, List<LibraryItem> right) {
        List<LibraryItem> result = new ArrayList<>();
        int i = 0, j = 0;
        // Compare front items of both halves and take the smaller one
        while (i < left.size() && j < right.size()) {
            if (left.get(i).getTitle().compareToIgnoreCase(right.get(j).getTitle()) <= 0) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
        }
        // Add any remaining items from either half
        while (i < left.size())  result.add(left.get(i++));
        while (j < right.size()) result.add(right.get(j++));
        return result;
    }

    /** Merge Sort by author (A → Z) */
    public List<LibraryItem> mergeSortByAuthor(List<LibraryItem> items) {
        if (items.size() <= 1) return items;
        int mid = items.size() / 2;
        List<LibraryItem> left  = mergeSortByAuthor(new ArrayList<>(items.subList(0, mid)));
        List<LibraryItem> right = mergeSortByAuthor(new ArrayList<>(items.subList(mid, items.size())));
        return mergeByAuthor(left, right);
    }

    /** Helper: merges two sorted lists into one sorted list (by author) */
    private List<LibraryItem> mergeByAuthor(List<LibraryItem> left, List<LibraryItem> right) {
        List<LibraryItem> result = new ArrayList<>();
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (left.get(i).getAuthor().compareToIgnoreCase(right.get(j).getAuthor()) <= 0) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
        }
        while (i < left.size())  result.add(left.get(i++));
        while (j < right.size()) result.add(right.get(j++));
        return result;
    }

    /** Merge Sort by year (oldest → newest) */
    public List<LibraryItem> mergeSortByYear(List<LibraryItem> items) {
        if (items.size() <= 1) return items;
        int mid = items.size() / 2;
        List<LibraryItem> left  = mergeSortByYear(new ArrayList<>(items.subList(0, mid)));
        List<LibraryItem> right = mergeSortByYear(new ArrayList<>(items.subList(mid, items.size())));
        return mergeByYear(left, right);
    }

    /** Helper: merges two sorted lists into one sorted list (by year) */
    private List<LibraryItem> mergeByYear(List<LibraryItem> left, List<LibraryItem> right) {
        List<LibraryItem> result = new ArrayList<>();
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (left.get(i).getYear() <= right.get(j).getYear()) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
        }
        while (i < left.size())  result.add(left.get(i++));
        while (j < right.size()) result.add(right.get(j++));
        return result;
    }
}
