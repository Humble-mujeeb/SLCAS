package controller;

import model.*;
import utils.IDGenerator;
import java.util.List;
import java.util.ArrayList;

/**
 * LibraryManager is the central CONTROLLER of the application.
 * It coordinates all operations between the GUI and the backend.
 *
 * The GUI never talks to the database directly — it always goes through LibraryManager.
 * This is the FACADE pattern: one class that simplifies access to the whole system.
 *
 * It holds references to:
 *  - LibraryDatabase   : where all data is stored
 *  - SearchEngine      : handles all search and sort algorithms
 *  - BorrowController  : handles borrowing and returning items
 *  - UndoManager       : records and reverses admin actions
 */
public class LibraryManager {

    private LibraryDatabase  database;
    private SearchEngine     searchEngine;
    private BorrowController borrowController;
    private UndoManager      undoManager;

    /**
     * Constructor - creates and connects all parts of the system.
     * Called once when the application starts.
     */
    public LibraryManager() {
        this.database         = new LibraryDatabase();
        this.searchEngine     = new SearchEngine();
        this.borrowController = new BorrowController(database);
        this.undoManager      = new UndoManager();
    }

    /**
     * Loads sample data into the system on first launch.
     * Only runs if the database is empty AND no saved data file exists.
     * Uses database.addItem() and database.addUser() DIRECTLY to avoid
     * recording sample data onto the undo stack.
     */
    public void loadSampleData() {
        if (!database.getAllItems().isEmpty()) return; // already has data, skip
        if (utils.FileHandler.userDataExists()) return; // saved data exists, skip

        // Add 5 sample users directly (bypasses undo recording)
        database.addUser(new model.UserAccount(IDGenerator.generateUserId(), "Amara Osei",       "amara.osei@miva.edu.ng"));
        database.addUser(new model.UserAccount(IDGenerator.generateUserId(), "Chidi Nwosu",      "chidi.nwosu@miva.edu.ng"));
        database.addUser(new model.UserAccount(IDGenerator.generateUserId(), "Fatima Al-Hassan", "fatima.hassan@miva.edu.ng"));
        database.addUser(new model.UserAccount(IDGenerator.generateUserId(), "Emeka Adeyemi",    "emeka.adeyemi@miva.edu.ng"));
        database.addUser(new model.UserAccount(IDGenerator.generateUserId(), "Ngozi Eze",        "ngozi.eze@miva.edu.ng"));

        // Add 5 sample books directly (bypasses undo recording)
        database.addItem(new Book(IDGenerator.generateBookId(), "Clean Code",                                 "Robert C. Martin",     2008, "Software Engineering"));
        database.addItem(new Book(IDGenerator.generateBookId(), "Introduction to Algorithms",                 "Thomas H. Cormen",     2009, "Computer Science"));
        database.addItem(new Book(IDGenerator.generateBookId(), "The Pragmatic Programmer",                   "Andrew Hunt",          2019, "Software Engineering"));
        database.addItem(new Book(IDGenerator.generateBookId(), "Artificial Intelligence: A Modern Approach", "Stuart Russell",       2020, "Artificial Intelligence"));
        database.addItem(new Book(IDGenerator.generateBookId(), "Database System Concepts",                   "Abraham Silberschatz", 2019, "Database Systems"));

        // Add 2 sample magazines
        database.addItem(new Magazine(IDGenerator.generateMagazineId(), "IEEE Spectrum",     "IEEE",      2024, 101));
        database.addItem(new Magazine(IDGenerator.generateMagazineId(), "Technology Review", "MIT Press", 2024, 88));

        // Add 3 sample journals
        database.addItem(new Journal(IDGenerator.generateJournalId(), "Journal of Computer Science", "ACM",             2023, "Computer Science"));
        database.addItem(new Journal(IDGenerator.generateJournalId(), "Nature Machine Intelligence", "Springer Nature", 2023, "Artificial Intelligence"));
        database.addItem(new Journal(IDGenerator.generateJournalId(), "ACM Computing Surveys",       "ACM",             2022, "Computing"));
    }

    // ==================== GETTERS ====================

    public LibraryDatabase  getDatabase()         { return database; }
    public SearchEngine     getSearchEngine()      { return searchEngine; }
    public BorrowController getBorrowController()  { return borrowController; }
    public UndoManager      getUndoManager()       { return undoManager; }

    /**
     * Triggers the undo of the last admin action.
     * Delegates to UndoManager which handles the logic.
     * @return a message describing what was undone
     */
    public String undo() {
        return undoManager.undo(database);
    }

    // ==================== ADD ITEMS ====================
    // Each add method generates a unique ID, creates the object,
    // adds it to the database, and records the action for undo.

    public void addBook(String title, String author, int year, String genre) {
        String id   = IDGenerator.generateBookId();
        Book book   = new Book(id, title, author, year, genre);
        database.addItem(book);
        undoManager.recordAdd(book); // record so it can be undone
    }

    public void addMagazine(String title, String author, int year, int issueNumber) {
        String id        = IDGenerator.generateMagazineId();
        Magazine magazine = new Magazine(id, title, author, year, issueNumber);
        database.addItem(magazine);
        undoManager.recordAdd(magazine);
    }

    public void addJournal(String title, String author, int year, String researchField) {
        String id      = IDGenerator.generateJournalId();
        Journal journal = new Journal(id, title, author, year, researchField);
        database.addItem(journal);
        undoManager.recordAdd(journal);
    }

    // ==================== ADD USERS ====================

    public void addUser(String name, String email) {
        String id       = IDGenerator.generateUserId();
        UserAccount user = new UserAccount(id, name, email);
        database.addUser(user);
        // Note: adding users is not recorded for undo (only deletions are)
    }

    // ==================== BORROW / RETURN ====================
    // Delegates to BorrowController which handles all the validation

    public boolean borrowItem(String userId, String itemId) {
        return borrowController.borrowItem(userId, itemId);
    }

    public boolean returnItem(String userId, String itemId) {
        return borrowController.returnItem(userId, itemId);
    }

    // ==================== SEARCH ====================
    // All search methods delegate to SearchEngine

    /** Linear search by title — partial keyword match */
    public List<LibraryItem> searchByTitle(String keyword) {
        return searchEngine.linearSearchByTitle(database.getAllItems(), keyword);
    }

    /** Linear search by author — partial keyword match */
    public List<LibraryItem> searchByAuthor(String keyword) {
        return searchEngine.linearSearchByAuthor(database.getAllItems(), keyword);
    }

    /** Linear search by type — exact match e.g. "Book", "Journal" */
    public List<LibraryItem> searchByType(String type) {
        return searchEngine.linearSearchByType(database.getAllItems(), type);
    }

    /**
     * Binary search by exact title.
     * Sorts the list first (required for binary search) then searches.
     */
    public LibraryItem binarySearchByTitle(String title) {
        List<LibraryItem> sorted = searchEngine.selectionSortByTitle(database.getAllItems());
        return searchEngine.binarySearchByTitle(sorted, title);
    }

    /** Recursive search by title — partial keyword match using recursion */
    public List<LibraryItem> recursiveSearch(String keyword) {
        return searchEngine.recursiveSearchByTitle(
                database.getAllItems(), keyword, 0, new ArrayList<>()
        );
    }

    // ==================== SORT ====================
    // Default sort methods (used by ViewItemsPanel quick sort)
    // Selection Sort for Title, Insertion Sort for Author, Merge Sort for Year

    public List<LibraryItem> sortByTitle()  { return searchEngine.selectionSortByTitle(database.getAllItems()); }
    public List<LibraryItem> sortByAuthor() { return searchEngine.insertionSortByAuthor(database.getAllItems()); }
    public List<LibraryItem> sortByYear()   { return searchEngine.mergeSortByYear(database.getAllItems()); }

    // ==================== ADMIN: DELETE ====================

    /**
     * Removes an item from the library.
     * Records the action in UndoManager before removing so it can be restored.
     */
    public void removeItem(String itemId) {
        LibraryItem item = borrowController.findItemById(itemId);
        if (item != null) {
            undoManager.recordDelete(item); // save it before deleting
        }
        database.removeItem(itemId);
    }

    /**
     * Legacy undo method (kept for compatibility).
     * The new system uses undo() which calls UndoManager instead.
     */
    public void undoLastRemoval() {
        database.undoLastRemoval();
    }

    // ==================== ADMIN: EDIT ====================

    /**
     * Edits an existing library item's fields.
     * Saves ALL old values to UndoManager BEFORE applying changes,
     * so the edit can be fully reversed if needed.
     */
    public void editItem(String itemId, String title, String author, int year, String extra) {
        LibraryItem item = borrowController.findItemById(itemId);
        if (item == null) return;

        // Capture old values before changing anything
        String oldTitle  = item.getTitle();
        String oldAuthor = item.getAuthor();
        int    oldYear   = item.getYear();
        String oldExtra  = "";
        if      (item instanceof Book)     oldExtra = ((Book) item).getGenre();
        else if (item instanceof Magazine) oldExtra = String.valueOf(((Magazine) item).getIssueNumber());
        else if (item instanceof Journal)  oldExtra = ((Journal) item).getResearchField();

        // Record the edit with old values (for undo)
        undoManager.recordEdit(item, oldTitle, oldAuthor, oldYear, oldExtra);

        // Now apply the new values
        item.setTitle(title);
        item.setAuthor(author);
        item.setYear(year);
        if      (item instanceof Book)     ((Book) item).setGenre(extra);
        else if (item instanceof Magazine) {
            try { ((Magazine) item).setIssueNumber(Integer.parseInt(extra)); }
            catch (NumberFormatException ignored) {}
        }
        else if (item instanceof Journal)  ((Journal) item).setResearchField(extra);
    }

    // ==================== ADMIN: DELETE USER ====================

    /**
     * Removes a user from the system.
     * Records the deletion in UndoManager before removing so they can be restored.
     */
    public void removeUser(String userId) {
        model.UserAccount user = database.findUserById(userId);
        if (user != null) {
            undoManager.recordDeleteUser(user); // save before deleting
        }
        database.removeUser(userId);
    }

    // ==================== REPORTS ====================

    /**
     * Recursively counts how many items in the list match the given type.
     * Base case: when index reaches end of list, return 0.
     * Recursive case: count current item (1 if match, 0 if not) + count rest.
     */
    public int countByCategory(List<LibraryItem> items, String type, int index) {
        if (index == items.size()) return 0; // base case

        int count = items.get(index).getItemType().equalsIgnoreCase(type) ? 1 : 0;
        return count + countByCategory(items, type, index + 1); // recursive call
    }

    /** Prints a summary of items borrowed per user to the console */
    public void printOverdueReport() {
        System.out.println("===== USERS WITH BORROWED ITEMS =====");
        for (UserAccount user : database.getAllUsers()) {
            if (user.getBorrowCount() > 0) {
                System.out.println(user.getName() + " has " + user.getBorrowCount() + " item(s) borrowed.");
            }
        }
    }

    /** Prints the most recently accessed items from the cache */
    public void printMostBorrowedReport() {
        System.out.println("===== MOST RECENTLY ACCESSED ITEMS =====");
        for (LibraryItem item : database.getFrequentCache()) {
            if (item != null) System.out.println(item.getTitle());
        }
    }

    /** Prints item counts per category to the console */
    public void printCategoryReport() {
        List<LibraryItem> items = database.getAllItems();
        System.out.println("Books: "     + countByCategory(items, "Book", 0));
        System.out.println("Magazines: " + countByCategory(items, "Magazine", 0));
        System.out.println("Journals: "  + countByCategory(items, "Journal", 0));
    }
    public void editUser(String userId, String name, String email) {
        model.UserAccount user = database.findUserById(userId);
        if (user == null) return;
        user.setName(name);
        user.setEmail(email);
    }
}
