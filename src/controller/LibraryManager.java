package controller;

import model.*;
import utils.IDGenerator;
import java.util.List;
import java.util.ArrayList;

public class LibraryManager {

    private LibraryDatabase database;
    private SearchEngine searchEngine;
    private BorrowController borrowController;
    private UndoManager undoManager;

    // Constructor - sets everything up
    public LibraryManager() {
        this.database         = new LibraryDatabase();
        this.searchEngine     = new SearchEngine();
        this.borrowController = new BorrowController(database);
        this.undoManager = new UndoManager();
    }



    public void loadSampleData() {
        // Only add sample data if no real user data has ever been saved
        if (!database.getAllItems().isEmpty()) return;
        if (utils.FileHandler.userDataExists()) return;

        // ===== 5 USERS =====
        database.addUser(new model.UserAccount(IDGenerator.generateUserId(), "Amara Osei",       "amara.osei@miva.edu.ng"));
        database.addUser(new model.UserAccount(IDGenerator.generateUserId(), "Chidi Nwosu",      "chidi.nwosu@miva.edu.ng"));
        database.addUser(new model.UserAccount(IDGenerator.generateUserId(), "Fatima Al-Hassan", "fatima.hassan@miva.edu.ng"));
        database.addUser(new model.UserAccount(IDGenerator.generateUserId(), "Emeka Adeyemi",    "emeka.adeyemi@miva.edu.ng"));
        database.addUser(new model.UserAccount(IDGenerator.generateUserId(), "Ngozi Eze",        "ngozi.eze@miva.edu.ng"));

        // ===== 10 LIBRARY ITEMS =====

        // Books
        database.addItem(new Book(IDGenerator.generateBookId(),     "Clean Code",                                "Robert C. Martin",     2008, "Software Engineering"));
        database.addItem(new Book(IDGenerator.generateBookId(),     "Introduction to Algorithms",                "Thomas H. Cormen",     2009, "Computer Science"));
        database.addItem(new Book(IDGenerator.generateBookId(),     "The Pragmatic Programmer",                  "Andrew Hunt",          2019, "Software Engineering"));
        database.addItem(new Book(IDGenerator.generateBookId(),     "Artificial Intelligence: A Modern Approach","Stuart Russell",       2020, "Artificial Intelligence"));
        database.addItem(new Book(IDGenerator.generateBookId(),     "Database System Concepts",                  "Abraham Silberschatz", 2019, "Database Systems"));

        // Magazines
        database.addItem(new Magazine(IDGenerator.generateMagazineId(), "IEEE Spectrum",     "IEEE",      2024, 101));
        database.addItem(new Magazine(IDGenerator.generateMagazineId(), "Technology Review", "MIT Press", 2024, 88));

        // Journals
        database.addItem(new Journal(IDGenerator.generateJournalId(),   "Journal of Computer Science",  "ACM",             2023, "Computer Science"));
        database.addItem(new Journal(IDGenerator.generateJournalId(),   "Nature Machine Intelligence",  "Springer Nature", 2023, "Artificial Intelligence"));
        database.addItem(new Journal(IDGenerator.generateJournalId(),   "ACM Computing Surveys",        "ACM",             2022, "Computing"));
    }

    // ==================== GETTERS ====================

    public LibraryDatabase getDatabase()         { return database; }
    public SearchEngine getSearchEngine()         { return searchEngine; }
    public BorrowController getBorrowController() { return borrowController; }

    public String undo() {
        return undoManager.undo(database);
    }

    public UndoManager getUndoManager() {
        return undoManager;
    }

    // ==================== ADD ITEMS ====================

    public void addBook(String title, String author, int year, String genre) {
        String id = IDGenerator.generateBookId();
        Book book = new Book(id, title, author, year, genre);
        database.addItem(book);
        undoManager.recordAdd(book); // record for undo
    }

    public void addMagazine(String title, String author, int year, int issueNumber) {
        String id = IDGenerator.generateMagazineId();
        Magazine magazine = new Magazine(id, title, author, year, issueNumber);
        database.addItem(magazine);
        undoManager.recordAdd(magazine); // record for undo
    }

    public void addJournal(String title, String author, int year, String researchField) {
        String id = IDGenerator.generateJournalId();
        Journal journal = new Journal(id, title, author, year, researchField);
        database.addItem(journal);
        undoManager.recordAdd(journal); // record for undo
    }

    // ==================== ADD USERS ====================

    public void addUser(String name, String email) {
        String id = IDGenerator.generateUserId();
        UserAccount user = new UserAccount(id, name, email);
        database.addUser(user);
    }

    // ==================== BORROW / RETURN ====================

    public boolean borrowItem(String userId, String itemId) {
        return borrowController.borrowItem(userId, itemId);
    }

    public boolean returnItem(String userId, String itemId) {
        return borrowController.returnItem(userId, itemId);
    }

    // ==================== SEARCH ====================

    public List<LibraryItem> searchByTitle(String keyword) {
        return searchEngine.linearSearchByTitle(database.getAllItems(), keyword);
    }

    public List<LibraryItem> searchByAuthor(String keyword) {
        return searchEngine.linearSearchByAuthor(database.getAllItems(), keyword);
    }

    public List<LibraryItem> searchByType(String type) {
        return searchEngine.linearSearchByType(database.getAllItems(), type);
    }

    public LibraryItem binarySearchByTitle(String title) {
        // Sort first, then binary search
        List<LibraryItem> sorted = searchEngine.selectionSortByTitle(database.getAllItems());
        return searchEngine.binarySearchByTitle(sorted, title);
    }

    public List<LibraryItem> recursiveSearch(String keyword) {
        return searchEngine.recursiveSearchByTitle(
                database.getAllItems(), keyword, 0, new ArrayList<>()
        );
    }

    // ==================== SORT ====================

    public List<LibraryItem> sortByTitle() {
        return searchEngine.selectionSortByTitle(database.getAllItems());
    }

    public List<LibraryItem> sortByAuthor() {
        return searchEngine.insertionSortByAuthor(database.getAllItems());
    }

    public List<LibraryItem> sortByYear() {
        return searchEngine.mergeSortByYear(database.getAllItems());
    }

    // ==================== ADMIN ====================

    public void removeItem(String itemId) {
        LibraryItem item = borrowController.findItemById(itemId);
        if (item != null) {
            undoManager.recordDelete(item); // record for undo
        }
        database.removeItem(itemId);
    }

    public void undoLastRemoval() {
        database.undoLastRemoval();
    }

    // ==================== REPORTS ====================

    // Most borrowed - checks borrowing history of all users
    public void printMostBorrowedReport() {
        System.out.println("===== MOST BORROWED ITEMS =====");
        for (LibraryItem item : database.getFrequentCache()) {
            if (item != null) {
                System.out.println(item.getTitle());
            }
        }
    }

    // Users with currently borrowed items
    public void printOverdueReport() {
        System.out.println("===== USERS WITH BORROWED ITEMS =====");
        for (UserAccount user : database.getAllUsers()) {
            if (user.getBorrowCount() > 0) {
                System.out.println(user.getName() +
                        " has " + user.getBorrowCount() + " item(s) borrowed.");
            }
        }
    }

    // Count items by category recursively
    public int countByCategory(List<LibraryItem> items, String type, int index) {
        // Base case
        if (index == items.size()) return 0;

        int count = items.get(index).getItemType()
                .equalsIgnoreCase(type) ? 1 : 0;

        return count + countByCategory(items, type, index + 1);
    }

    // Print category distribution
    public void printCategoryReport() {
        List<LibraryItem> items = database.getAllItems();
        int books     = countByCategory(items, "Book", 0);
        int magazines = countByCategory(items, "Magazine", 0);
        int journals  = countByCategory(items, "Journal", 0);

        System.out.println("===== CATEGORY DISTRIBUTION =====");
        System.out.println("Books: "     + books);
        System.out.println("Magazines: " + magazines);
        System.out.println("Journals: "  + journals);
    }
    public void editItem(String itemId, String title, String author, int year, String extra) {
        LibraryItem item = borrowController.findItemById(itemId);
        if (item == null) return;

        // Save old values BEFORE changing anything
        String oldTitle  = item.getTitle();
        String oldAuthor = item.getAuthor();
        int    oldYear   = item.getYear();
        String oldExtra  = "";
        if (item instanceof Book)     oldExtra = ((Book) item).getGenre();
        else if (item instanceof Magazine) oldExtra = String.valueOf(((Magazine) item).getIssueNumber());
        else if (item instanceof Journal)  oldExtra = ((Journal) item).getResearchField();

        undoManager.recordEdit(item, oldTitle, oldAuthor, oldYear, oldExtra);

        // Now apply new values
        item.setTitle(title);
        item.setAuthor(author);
        item.setYear(year);
        if (item instanceof Book)          ((Book) item).setGenre(extra);
        else if (item instanceof Magazine) {
            try { ((Magazine) item).setIssueNumber(Integer.parseInt(extra)); }
            catch (NumberFormatException ignored) {}
        }
        else if (item instanceof Journal)  ((Journal) item).setResearchField(extra);
    }

    public void removeUser(String userId) {
        model.UserAccount user = database.findUserById(userId);
        if (user != null) {
            undoManager.recordDeleteUser(user);
        }
        database.removeUser(userId);
    }
}