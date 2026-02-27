package gui;

import javax.swing.Timer;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import controller.LibraryManager;
import utils.FileHandler;

public class MainWindow extends JFrame {

    private LibraryManager manager;
    private JTabbedPane tabbedPane;
    private JLabel statusBar;

    // Constructor
    public MainWindow() {
        manager = new LibraryManager();

        // Load saved data first
        FileHandler.loadItems(manager.getDatabase());
        FileHandler.loadUsers(manager.getDatabase());

        // Comment out below line to disable sample data
        manager.loadSampleData();

        setupWindow();
        setupTabs();
        setupStatusBar();
        setupAutoSave();
        setupOverdueTimer();
    }

    // ==================== WINDOW SETUP ====================

    private void setupWindow() {
        setTitle("Smart Library Circulation & Automation System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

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

    private void setupTabs() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 14));

        tabbedPane.addTab("View Items",    new ViewItemsPanel(manager, this));
        tabbedPane.addTab("Borrow/Return", new BorrowPanel(manager, this));
        tabbedPane.addTab("Search & Sort", new SearchSortPanel(manager, this));
        tabbedPane.addTab("Reports",       buildReportsTab());
        tabbedPane.addTab("Admin",         new AdminPanel(manager, this));

        add(tabbedPane, BorderLayout.CENTER);
    }

    // ==================== STATUS BAR ====================

    private void setupStatusBar() {
        statusBar = new JLabel(" Welcome to SLCAS - Smart Library System");
        statusBar.setFont(new Font("Arial", Font.PLAIN, 12));
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        statusBar.setPreferredSize(new Dimension(1000, 25));
        add(statusBar, BorderLayout.SOUTH);
    }

    // Update status bar message from anywhere
    public void setStatus(String message) {
        statusBar.setText(" " + message);
    }

    // ==================== AUTO SAVE ON CLOSE ====================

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
                    FileHandler.saveItems(manager.getDatabase().getAllItems());
                    FileHandler.saveUsers(manager.getDatabase().getAllUsers());
                    System.exit(0);
                } else if (choice == JOptionPane.NO_OPTION) {
                    System.exit(0);
                }
                // CANCEL - do nothing, stay in app
            }
        });
    }

    // ==================== GETTERS ====================

    public LibraryManager getManager() { return manager; }
    public JTabbedPane getTabbedPane() { return tabbedPane; }

    // ==================== MAIN METHOD ====================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
    private void setupOverdueTimer() {
        Timer timer = new Timer(30000, e -> {
            long borrowedCount = manager.getDatabase().getAllUsers()
                    .stream()
                    .filter(u -> u.getBorrowCount() > 0)
                    .count();

            if (borrowedCount > 0) {
                setStatus("⚠ Reminder: " + borrowedCount +
                        " user(s) currently have borrowed items.");
            }
        });
        timer.start();
    }
    private JPanel buildReportsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Header
        JLabel heading = new JLabel("Library Reports Dashboard");
        heading.setFont(new Font("Arial", Font.BOLD, 16));
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Report area
        JTextArea reportArea = new JTextArea();
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        reportArea.setEditable(false);
        reportArea.setBackground(new Color(245, 245, 245));
        reportArea.setMargin(new Insets(10, 10, 10, 10));

        // Buttons panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        JButton mostBorrowedBtn = new JButton("Most Accessed Items");
        mostBorrowedBtn.setBackground(new Color(13, 43, 91));
        mostBorrowedBtn.setForeground(Color.WHITE);
        mostBorrowedBtn.setFont(new Font("Arial", Font.BOLD, 13));
        mostBorrowedBtn.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            sb.append("===== MOST RECENTLY ACCESSED ITEMS =====\n\n");
            boolean hasData = false;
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

        JButton categoryBtn = new JButton("Category Distribution");
        categoryBtn.setBackground(new Color(13, 43, 91));
        categoryBtn.setForeground(Color.WHITE);
        categoryBtn.setFont(new Font("Arial", Font.BOLD, 13));
        categoryBtn.addActionListener(e -> {
            java.util.List<model.LibraryItem> items = manager.getDatabase().getAllItems();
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

            // Simple text bar chart
            sb.append("===== VISUAL BREAKDOWN =====\n\n");
            sb.append(barChart("Books",     books,     total));
            sb.append(barChart("Magazines", magazines, total));
            sb.append(barChart("Journals",  journals,  total));

            reportArea.setText(sb.toString());
            setStatus("Category distribution report generated.");
        });

        JButton summaryBtn = new JButton("Full Summary");
        summaryBtn.setBackground(new Color(40, 120, 40));
        summaryBtn.setForeground(Color.WHITE);
        summaryBtn.setFont(new Font("Arial", Font.BOLD, 13));
        summaryBtn.addActionListener(e -> {
            java.util.List<model.LibraryItem> items = manager.getDatabase().getAllItems();
            int books     = manager.countByCategory(items, "Book", 0);
            int magazines = manager.countByCategory(items, "Magazine", 0);
            int journals  = manager.countByCategory(items, "Journal", 0);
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

        panel.add(heading, BorderLayout.NORTH);
        panel.add(btnPanel, BorderLayout.CENTER);
        panel.add(new JScrollPane(reportArea), BorderLayout.SOUTH);

        // Make report area bigger
        reportArea.setPreferredSize(new Dimension(0, 350));

        return panel;
    }

    // Helper to draw a simple text bar chart
    private String barChart(String label, int count, int total) {
        int bars = total > 0 ? (count * 20 / total) : 0;
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  %-12s |", label));
        for (int i = 0; i < bars; i++) sb.append("█");
        sb.append(" ").append(count).append("\n");
        return sb.toString();
    }
}