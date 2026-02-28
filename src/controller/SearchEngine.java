package controller;

import model.LibraryItem;
import java.util.ArrayList;
import java.util.List;

public class SearchEngine {

    // ==================== SEARCH ALGORITHMS ====================

    // 1. LINEAR SEARCH - checks every item one by one
    // Use this when list is NOT sorted
    public List<LibraryItem> linearSearchByTitle(List<LibraryItem> items, String keyword) {
        List<LibraryItem> results = new ArrayList<>();
        for (LibraryItem item : items) {
            if (item.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                results.add(item);
            }
        }
        return results;
    }

    // Linear search by author
    public List<LibraryItem> linearSearchByAuthor(List<LibraryItem> items, String keyword) {
        List<LibraryItem> results = new ArrayList<>();
        for (LibraryItem item : items) {
            if (item.getAuthor().toLowerCase().contains(keyword.toLowerCase())) {
                results.add(item);
            }
        }
        return results;
    }

    // Linear search by type (Book, Magazine, Journal)
    public List<LibraryItem> linearSearchByType(List<LibraryItem> items, String type) {
        List<LibraryItem> results = new ArrayList<>();
        for (LibraryItem item : items) {
            if (item.getItemType().equalsIgnoreCase(type)) {
                results.add(item);
            }
        }
        return results;
    }

    // 2. BINARY SEARCH - fast but list MUST be sorted by title first
    // Returns a single item or null
    public LibraryItem binarySearchByTitle(List<LibraryItem> sortedItems, String title) {
        int low = 0;
        int high = sortedItems.size() - 1;

        while (low <= high) {
            int mid = (low + high) / 2;
            String midTitle = sortedItems.get(mid).getTitle().toLowerCase();
            int comparison = midTitle.compareTo(title.toLowerCase());

            if (comparison == 0) {
                return sortedItems.get(mid); // found it!
            } else if (comparison < 0) {
                low = mid + 1; // search right half
            } else {
                high = mid - 1; // search left half
            }
        }
        return null; // not found
    }

    // 3. RECURSIVE SEARCH - searches using recursion
    public List<LibraryItem> recursiveSearchByTitle(List<LibraryItem> items,
                                                    String keyword, int index,
                                                    List<LibraryItem> results) {
        // Base case - stop when we reach the end
        if (index == items.size()) {
            return results;
        }

        // Check current item
        if (items.get(index).getTitle().toLowerCase().contains(keyword.toLowerCase())) {
            results.add(items.get(index));
        }

        // Recursive call - move to next item
        return recursiveSearchByTitle(items, keyword, index + 1, results);
    }

    // ==================== SORT ALGORITHMS ====================

    // 1. SELECTION SORT - by title
    public List<LibraryItem> selectionSortByTitle(List<LibraryItem> items) {
        List<LibraryItem> list = new ArrayList<>(items); // copy so we don't change original
        int n = list.size();

        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < n; j++) {
                if (list.get(j).getTitle().compareToIgnoreCase(list.get(minIndex).getTitle()) < 0) {
                    minIndex = j;
                }
            }
            // Swap
            LibraryItem temp = list.get(minIndex);
            list.set(minIndex, list.get(i));
            list.set(i, temp);
        }
        return list;
    }

    // 2. INSERTION SORT - by author
    public List<LibraryItem> insertionSortByAuthor(List<LibraryItem> items) {
        List<LibraryItem> list = new ArrayList<>(items);
        int n = list.size();

        for (int i = 1; i < n; i++) {
            LibraryItem key = list.get(i);
            int j = i - 1;

            while (j >= 0 && list.get(j).getAuthor()
                    .compareToIgnoreCase(key.getAuthor()) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
        return list;
    }

    // 3. MERGE SORT - by year (recommended in project brief)
    public List<LibraryItem> mergeSortByYear(List<LibraryItem> items) {
        if (items.size() <= 1) return items; // base case

        int mid = items.size() / 2;
        List<LibraryItem> left  = mergeSortByYear(new ArrayList<>(items.subList(0, mid)));
        List<LibraryItem> right = mergeSortByYear(new ArrayList<>(items.subList(mid, items.size())));

        return merge(left, right);
    }

    private List<LibraryItem> merge(List<LibraryItem> left, List<LibraryItem> right) {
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
    // ==================== EXTRA SORT METHODS ====================

    // Selection Sort by Author
    public List<LibraryItem> selectionSortByAuthor(List<LibraryItem> items) {
        List<LibraryItem> list = new ArrayList<>(items);
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < n; j++) {
                if (list.get(j).getAuthor()
                        .compareToIgnoreCase(list.get(minIndex).getAuthor()) < 0) {
                    minIndex = j;
                }
            }
            LibraryItem temp = list.get(minIndex);
            list.set(minIndex, list.get(i));
            list.set(i, temp);
        }
        return list;
    }

    // Selection Sort by Year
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

    // Insertion Sort by Title
    public List<LibraryItem> insertionSortByTitle(List<LibraryItem> items) {
        List<LibraryItem> list = new ArrayList<>(items);
        int n = list.size();
        for (int i = 1; i < n; i++) {
            LibraryItem key = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j).getTitle()
                    .compareToIgnoreCase(key.getTitle()) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
        return list;
    }

    // Insertion Sort by Year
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

    // Merge Sort by Title
    public List<LibraryItem> mergeSortByTitle(List<LibraryItem> items) {
        if (items.size() <= 1) return items;
        int mid = items.size() / 2;
        List<LibraryItem> left  = mergeSortByTitle(new ArrayList<>(items.subList(0, mid)));
        List<LibraryItem> right = mergeSortByTitle(new ArrayList<>(items.subList(mid, items.size())));
        return mergeByTitle(left, right);
    }

    private List<LibraryItem> mergeByTitle(List<LibraryItem> left, List<LibraryItem> right) {
        List<LibraryItem> result = new ArrayList<>();
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (left.get(i).getTitle().compareToIgnoreCase(right.get(j).getTitle()) <= 0) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
        }
        while (i < left.size())  result.add(left.get(i++));
        while (j < right.size()) result.add(right.get(j++));
        return result;
    }

    // Merge Sort by Author
    public List<LibraryItem> mergeSortByAuthor(List<LibraryItem> items) {
        if (items.size() <= 1) return items;
        int mid = items.size() / 2;
        List<LibraryItem> left  = mergeSortByAuthor(new ArrayList<>(items.subList(0, mid)));
        List<LibraryItem> right = mergeSortByAuthor(new ArrayList<>(items.subList(mid, items.size())));
        return mergeByAuthor(left, right);
    }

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
}