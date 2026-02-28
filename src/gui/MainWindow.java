package gui;

import javax.swing.Timer;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import controller.LibraryManager;
import utils.FileHandler;

/**
 * MainWindow is the ROOT window of the entire application.
 * It extends JFrame — the main Swing window class.
 *
 * Responsibilities:
 *  - Sets up the main window (title, size, layout)
 *  - Creates the navigation tabs (View Items, Borrow/Return, etc.)
 *  - Displays the status bar at the bottom
 *  - Handles auto-save prompt when the user closes the app
 *  - Runs a background timer to remind about borrowed items
 *  - Builds the Reports tab
 */
public class MainWindow extends JFrame {

    private LibraryManager manager;    // central controller - all operations go through this
    private JTabbedPane tabbedPane;    // the tab navigation at the top
    private JLabel statusBar;          // the message bar at the bottom of the window

    /**
     * Constructor - runs when the app starts.
     * Creates the manager, loads saved/sample data, then builds the window.
     */
    public MainWindow() {
        manager = new LibraryManager();

        // Load any previously saved data from .txt files first
        FileHandler.loadItems(manager.getDatabase());
        FileHandler.loadUsers(manager.getDatabase());

        // Load sample data only if the database is still empty after loading
        manager.loadSampleData();

        setupWindow();       // configure the JFrame itself
        setupTabs();         // build all the navigation tabs
        setupStatusBar();    // add the status message bar at the bottom
        setupAutoSave();     // add the save-on-close prompt
        setupOverdueTimer(); // start the background reminder timer
    }

    // ==================== WINDOW SETUP ====================

    /**
     * Configures the main JFrame properties:
     * title, size, close behavior, and the dark blue header banner.
     */
    private void setupWindow() {
        setTitle("Smart Library Circulation & Automation System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // we handle closing manually
        setLocationRelativeTo(null); // centre the window on screen
        setLayout(new BorderLayout());

        // Dark blue header banner at the top
        JPanel header = new JPanel();
        header.setBackground(new Color(13, 43, 91));
        header.setPreferredSize(new Dimension(1000, 60));

        JLabel titleLabel = new JLabel("Smart Library Circulation & Automation System");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        header.add(titleLabel);

        add(header, BorderLayout.NORTH);
    }

    // ==================== TABS SETUP ====================

    /**
     * Creates the main navigation tabs and adds each panel.
     * Each tab is a separate panel class that handles its own content.
     */
    private void setupTabs() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 14));

        tabbedPane.addTab("View Items",    new ViewItemsPanel(manager, this));  // browse all items
        tabbedPane.addTab("Borrow/Return", new BorrowPanel(manager, this));     // borrow/return + queue
        tabbedPane.addTab("Search & Sort", new SearchSortPanel(manager, this)); // search and sort items
        tabbedPane.addTab("Reports",       buildReportsTab());                  // library reports
        tabbedPane.addTab("Admin",         new AdminPanel(manager, this));      // admin tools

        add(tabbedPane, BorderLayout.CENTER);
    }

    // ==================== STATUS BAR ====================

    /**
     * Creates the status bar at the bottom of the window.
     * Other panels call setStatus() to update this message.
     */
    private void setupStatusBar() {
        statusBar = new JLabel(" Welcome to SLCAS - Smart Library System");
        statusBar.setFont(new Font("Arial", Font.PLAIN, 12));
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        statusBar.setPreferredSize(new Dimension(1000, 25));
        add(statusBar, BorderLayout.SOUTH);
    }

    /**
     * Updates the status bar message.
     * Called from any panel to show feedback to the user.
     * @param message - the text to display
     */
    public void setStatus(String message) {
        statusBar.setText(" " + message);
    }

    // ==================== AUTO SAVE ON CLOSE ====================

    /**
     * Intercepts the window close button (X).
     * Asks the user whether to save data before exiting.
     * Three options: Yes (save and exit), No (exit without saving), Cancel (stay).
     */
    private void setupAutoSave() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int choice = JOptionPane.showConfirmDialog(
                        MainWindow.this,
                        "Save data before exiting?",
                        "Exit",
                        JOptionPane.YES_NO_CANCEL_OPTION
                );

                if (choice == JOptionPane.YES_OPTION) {
                    // Save both items and users before closing
                    FileHandler.saveItems(manager.getDatabase().getAllItems());
                    FileHandler.saveUsers(manager.getDatabase().getAllUsers());
                    System.exit(0);
                } else if (choice == JOptionPane.NO_OPTION) {
                    System.exit(0); // exit without saving
                }
                // CANCEL - do nothing, user stays in the app
            }
        });
    }

    // ==================== OVERDUE REMINDER TIMER ====================

    /**
     * Runs a background timer every 30 seconds.
     * If any users have borrowed items, it updates the status bar with a reminder.
     * Uses javax.swing.Timer which runs on the Swing event thread safely.
     */
    private void setupOverdueTimer() {
        // Timer fires every 30,000 milliseconds (30 seconds)
        Timer timer = new Timer(30000, e -> {
            // Count how many users currently have borrowed items
            long borrowedCount = manager.getDatabase().getAllUsers()
                    .stream()
                    .filter(u -> u.getBorrowCount() > 0)
                    .count();

            if (borrowedCount > 0) {
                setStatus("⚠ Reminder: " + borrowedCount +
                        " user(s) currently have borrowed items.");
            }
        });
        timer.start(); // start the timer running in the background
    }

    // ==================== GETTERS ====================

    public LibraryManager getManager()    { return manager; }
    public JTabbedPane    getTabbedPane() { return tabbedPane; }

    // ==================== MAIN METHOD ====================

    /**
     * Entry point of the application.
     * SwingUtilities.invokeLater ensures the GUI is created on the
     * correct Swing Event Dispatch Thread (EDT) for thread safety.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }

    // ==================== REPORTS TAB ====================

    /**
     * Builds the Reports tab panel.
     * Contains 4 report buttons that each generate a different text report
     * displayed in the scrollable text area below the buttons.
     */
    private JPanel buildReportsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Header label
        JLabel heading = new JLabel("Library Reports Dashboard");
        heading.setFont(new Font("Arial", Font.BOLD, 16));
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Text area where report output is displayed
        JTextArea reportArea = new JTextArea();
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        reportArea.setEditable(false); // read-only display
        reportArea.setBackground(new Color(245, 245, 245));
        reportArea.setMargin(new Insets(10, 10, 10, 10));
        reportArea.setPreferredSize(new Dimension(0, 350));

        // Buttons panel - holds all 4 report buttons side by side
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        // ---- BUTTON 1: Most Recently Accessed Items ----
        // Reads from the frequentCache array (most recently borrowed items)
        JButton mostBorrowedBtn = new JButton("Most Accessed Items");
        mostBorrowedBtn.setBackground(new Color(13, 43, 91));
        mostBorrowedBtn.setForeground(Color.WHITE);
        mostBorrowedBtn.setFont(new Font("Arial", Font.BOLD, 13));
        mostBorrowedBtn.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            sb.append("===== MOST RECENTLY ACCESSED ITEMS =====\n\n");
            boolean hasData = false;
            // Iterate through the fixed-size cache array
            for (model.LibraryItem item : manager.getDatabase().getFrequentCache()) {
                if (item != null) {
                    sb.append("  • ").append(item.getTitle())
                            .append(" (").append(item.getItemType()).append(")\n");
                    hasData = true;
                }
            }
            if (!hasData) sb.append("  No items have been borrowed yet.\n");
            reportArea.setText(sb.toString());
            setStatus("Most accessed report generated.");
        });

        // ---- BUTTON 2: Borrowed Items Report ----
        // Lists all users who currently have borrowed items and what they have
        JButton borrowedBtn = new JButton("Borrowed Items Report");
        borrowedBtn.setBackground(new Color(13, 43, 91));
        borrowedBtn.setForeground(Color.WHITE);
        borrowedBtn.setFont(new Font("Arial", Font.BOLD, 13));
        borrowedBtn.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            sb.append("===== USERS WITH BORROWED ITEMS =====\n\n");
            boolean found = false;
            for (model.UserAccount user : manager.getDatabase().getAllUsers()) {
                if (user.getBorrowCount() > 0) {
                    sb.append("  • ").append(user.getName())
                            .append(" (").append(user.getUserId()).append(")")
                            .append(" — ").append(user.getBorrowCount()).append(" item(s)\n");
                    // List each item they currently have
                    for (String itemId : user.getCurrentlyBorrowed()) {
                        model.LibraryItem item = manager.getBorrowController().findItemById(itemId);
                        if (item != null) {
                            sb.append("      → ").append(item.getTitle())
                                    .append(" [").append(itemId).append("]\n");
                        }
                    }
                    found = true;
                }
            }
            if (!found) sb.append("  No borrowed items at the moment.\n");
            reportArea.setText(sb.toString());
            setStatus("Borrowed items report generated.");
        });

        // ---- BUTTON 3: Category Distribution ----
        // Uses recursive countByCategory() to count Books, Magazines, Journals
        // and displays a simple text bar chart
        JButton categoryBtn = new JButton("Category Distribution");
        categoryBtn.setBackground(new Color(13, 43, 91));
        categoryBtn.setForeground(Color.WHITE);
        categoryBtn.setFont(new Font("Arial", Font.BOLD, 13));
        categoryBtn.addActionListener(e -> {
            java.util.List<model.LibraryItem> items = manager.getDatabase().getAllItems();
            // countByCategory uses RECURSION - see LibraryManager.java
            int books     = manager.countByCategory(items, "Book", 0);
            int magazines = manager.countByCategory(items, "Magazine", 0);
            int journals  = manager.countByCategory(items, "Journal", 0);
            int total     = books + magazines + journals;

            StringBuilder sb = new StringBuilder();
            sb.append("===== CATEGORY DISTRIBUTION =====\n\n");
            sb.append("  Books:      ").append(books).append("\n");
            sb.append("  Magazines:  ").append(magazines).append("\n");
            sb.append("  Journals:   ").append(journals).append("\n");
            sb.append("  ─────────────────────\n");
            sb.append("  Total:      ").append(total).append("\n\n");

            // Text bar chart using the barChart() helper
            sb.append("===== VISUAL BREAKDOWN =====\n\n");
            sb.append(barChart("Books",     books,     total));
            sb.append(barChart("Magazines", magazines, total));
            sb.append(barChart("Journals",  journals,  total));

            reportArea.setText(sb.toString());
            setStatus("Category distribution report generated.");
        });

        // ---- BUTTON 4: Full Summary ----
        // Combines all stats into one comprehensive report
        JButton summaryBtn = new JButton("Full Summary");
        summaryBtn.setBackground(new Color(40, 120, 40));
        summaryBtn.setForeground(Color.WHITE);
        summaryBtn.setFont(new Font("Arial", Font.BOLD, 13));
        summaryBtn.addActionListener(e -> {
            java.util.List<model.LibraryItem> items = manager.getDatabase().getAllItems();
            int books     = manager.countByCategory(items, "Book", 0);
            int magazines = manager.countByCategory(items, "Magazine", 0);
            int journals  = manager.countByCategory(items, "Journal", 0);
            // Count users who currently have borrowed items using Java streams
            long borrowedUsers = manager.getDatabase().getAllUsers()
                    .stream().filter(u -> u.getBorrowCount() > 0).count();

            StringBuilder sb = new StringBuilder();
            sb.append("===== LIBRARY FULL SUMMARY =====\n\n");
            sb.append("  Total Items:        ").append(items.size()).append("\n");
            sb.append("  Total Users:        ").append(manager.getDatabase().getAllUsers().size()).append("\n");
            sb.append("  Books:              ").append(books).append("\n");
            sb.append("  Magazines:          ").append(magazines).append("\n");
            sb.append("  Journals:           ").append(journals).append("\n");
            sb.append("  Users with items:   ").append(borrowedUsers).append("\n");
            sb.append("  Queue size:         ")
                    .append(manager.getDatabase().getReservationQueue().size()).append("\n\n");

            sb.append("===== MOST RECENTLY ACCESSED =====\n\n");
            boolean hasCache = false;
            for (model.LibraryItem item : manager.getDatabase().getFrequentCache()) {
                if (item != null) {
                    sb.append("  • ").append(item.getTitle()).append("\n");
                    hasCache = true;
                }
            }
            if (!hasCache) sb.append("  No access history yet.\n");
            reportArea.setText(sb.toString());
            setStatus("Full summary generated.");
        });

        btnPanel.add(mostBorrowedBtn);
        btnPanel.add(borrowedBtn);
        btnPanel.add(categoryBtn);
        btnPanel.add(summaryBtn);

        panel.add(heading,                   BorderLayout.NORTH);
        panel.add(btnPanel,                  BorderLayout.CENTER);
        panel.add(new JScrollPane(reportArea), BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Helper method that draws a simple text-based bar chart row.
     * Scales the number of █ characters proportionally to the total.
     * Max width is 20 characters.
     *
     * @param label - category name e.g. "Books"
     * @param count - number of items in this category
     * @param total - total items across all categories
     */
    private String barChart(String label, int count, int total) {
        int bars = total > 0 ? (count * 20 / total) : 0; // scale to max 20 bars
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  %-12s |", label)); // left-align label in 12 chars
        for (int i = 0; i < bars; i++) sb.append("█");
        sb.append(" ").append(count).append("\n");
        return sb.toString();
    }
}
