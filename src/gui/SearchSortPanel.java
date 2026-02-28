package gui;

import controller.LibraryManager;
import model.LibraryItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

/**
 * SearchSortPanel provides the Search and Sort interface.
 * It contains two control bars stacked vertically at the top,
 * and a results table below showing matching or sorted items.
 *
 * SEARCH options (5 algorithms):
 *  - Title (Linear)    — partial keyword match, scans all items
 *  - Author (Linear)   — partial keyword match by author
 *  - Type (Linear)     — filters by Book / Magazine / Journal
 *  - Title (Binary)    — exact title match, list sorted first automatically
 *  - Title (Recursive) — recursive keyword match
 *
 * SORT options (3 algorithms × 3 fields = 9 combinations):
 *  - Selection Sort / Insertion Sort / Merge Sort
 *  - By Title / Author / Year
 */
public class SearchSortPanel extends JPanel {

    private LibraryManager manager;
    private MainWindow mainWindow;

    // Search bar components
    private JTextField searchField;        // keyword input
    private JComboBox<String> searchTypeBox; // which algorithm to use

    // Sort bar components
    private JComboBox<String> sortAlgorithmBox; // Selection / Insertion / Merge
    private JComboBox<String> sortByBox;         // Title / Author / Year

    // Results table
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private JLabel resultLabel; // shows "Results: X"

    /**
     * Constructor - builds the panel with search bar, sort bar, and results table.
     */
    public SearchSortPanel(LibraryManager manager, MainWindow mainWindow) {
        this.manager    = manager;
        this.mainWindow = mainWindow;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Stack search bar and sort bar vertically at the top
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.add(buildSearchBar());
        topPanel.add(buildSortBar());

        add(topPanel, BorderLayout.NORTH);
        setupTable();
        refreshTable(manager.getDatabase().getAllItems()); // show all items on load
    }

    // ==================== SEARCH BAR ====================

    /**
     * Builds the search controls:
     * Keyword field, Search By dropdown (algorithm), Search button, Show All button.
     */
    private JPanel buildSearchBar() {
        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Items"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        searchPanel.add(new JLabel("Keyword:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        searchField = new JTextField(20);
        searchField.setToolTipText("Enter search keyword");
        searchPanel.add(searchField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        searchPanel.add(new JLabel("Search By:"), gbc);

        // Dropdown showing all 5 search algorithm options
        gbc.gridx = 3;
        searchTypeBox = new JComboBox<>(new String[]{
                "Title (Linear)",
                "Author (Linear)",
                "Type (Linear)",
                "Title (Binary)",
                "Title (Recursive)"
        });
        searchPanel.add(searchTypeBox, gbc);

        // Search button - runs handleSearch()
        gbc.gridx = 4;
        JButton searchBtn = new JButton("Search");
        searchBtn.setBackground(new Color(13, 43, 91));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setFont(new Font("Arial", Font.BOLD, 13));
        searchBtn.setMnemonic('S'); // Alt+S keyboard shortcut
        searchBtn.addActionListener(e -> handleSearch());
        searchPanel.add(searchBtn, gbc);

        // Show All button - resets results to full list
        gbc.gridx = 5;
        JButton showAllBtn = new JButton("Show All");
        showAllBtn.addActionListener(e -> {
            refreshTable(manager.getDatabase().getAllItems());
            mainWindow.setStatus("Showing all items.");
        });
        searchPanel.add(showAllBtn, gbc);

        return searchPanel;
    }

    // ==================== SORT BAR ====================

    /**
     * Builds the sort controls:
     * Sort By dropdown (field), Algorithm dropdown, Sort button, Reset button.
     */
    private JPanel buildSortBar() {
        JPanel sortPanel = new JPanel(new GridBagLayout());
        sortPanel.setBorder(BorderFactory.createTitledBorder("Sort Items"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        sortPanel.add(new JLabel("Sort By:"), gbc);

        // Field to sort by
        gbc.gridx = 1;
        sortByBox = new JComboBox<>(new String[]{"Title", "Author", "Year"});
        sortPanel.add(sortByBox, gbc);

        gbc.gridx = 2;
        sortPanel.add(new JLabel("Algorithm:"), gbc);

        // Sort algorithm to use
        gbc.gridx = 3;
        sortAlgorithmBox = new JComboBox<>(new String[]{
                "Selection Sort",
                "Insertion Sort",
                "Merge Sort"
        });
        sortPanel.add(sortAlgorithmBox, gbc);

        // Sort button - runs handleSort()
        gbc.gridx = 4;
        JButton sortBtn = new JButton("Sort");
        sortBtn.setBackground(new Color(13, 43, 91));
        sortBtn.setForeground(Color.WHITE);
        sortBtn.setFont(new Font("Arial", Font.BOLD, 13));
        sortBtn.setMnemonic('O'); // Alt+O keyboard shortcut
        sortBtn.addActionListener(e -> handleSort());
        sortPanel.add(sortBtn, gbc);

        // Reset button - restores original unsorted order
        gbc.gridx = 5;
        JButton resetBtn = new JButton("Reset");
        resetBtn.addActionListener(e -> {
            refreshTable(manager.getDatabase().getAllItems());
            mainWindow.setStatus("Reset to original order.");
        });
        sortPanel.add(resetBtn, gbc);

        return sortPanel;
    }

    // ==================== TABLE ====================

    /**
     * Builds the results table shown below the search/sort bars.
     * Read-only with alternating row colours.
     */
    private void setupTable() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Results"));

        String[] columns = {"ID", "Type", "Title", "Author", "Year", "Available"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        resultTable = new JTable(tableModel);
        resultTable.setFont(new Font("Arial", Font.PLAIN, 13));
        resultTable.setRowHeight(25);
        resultTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        resultTable.getTableHeader().setBackground(new Color(13, 43, 91));
        resultTable.getTableHeader().setForeground(Color.WHITE);

        // Alternating row colours
        resultTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 245, 255));
                }
                return c;
            }
        });

        resultLabel = new JLabel("  Results: 0");
        resultLabel.setFont(new Font("Arial", Font.ITALIC, 12));

        tablePanel.add(new JScrollPane(resultTable), BorderLayout.CENTER);
        tablePanel.add(resultLabel, BorderLayout.SOUTH);

        add(tablePanel, BorderLayout.CENTER);
    }

    // ==================== SEARCH HANDLER ====================

    /**
     * Called when the Search button is clicked.
     * Reads the keyword and selected algorithm, calls the appropriate
     * search method on LibraryManager, and shows results in the table.
     */
    private void handleSearch() {
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a search keyword.",
                    "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String selectedSearch     = (String) searchTypeBox.getSelectedItem();
        List<LibraryItem> results = new ArrayList<>();

        // Route to the correct search algorithm based on dropdown selection
        switch (selectedSearch) {
            case "Title (Linear)":
                results = manager.searchByTitle(keyword);   // linear, partial match
                break;
            case "Author (Linear)":
                results = manager.searchByAuthor(keyword);  // linear, partial match
                break;
            case "Type (Linear)":
                results = manager.searchByType(keyword);    // linear, exact type match
                break;
            case "Title (Binary)":
                // Binary search returns a single item (exact match required)
                // LibraryManager sorts the list automatically before searching
                LibraryItem found = manager.binarySearchByTitle(keyword);
                if (found != null) results.add(found);
                break;
            case "Title (Recursive)":
                results = manager.recursiveSearch(keyword); // recursive, partial match
                break;
        }

        refreshTable(results);
        mainWindow.setStatus("Search complete. " + results.size() + " result(s) found.");

        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No items found for: " + keyword,
                    "No Results", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ==================== SORT HANDLER ====================

    /**
     * Called when the Sort button is clicked.
     * Combines the selected algorithm (Selection/Insertion/Merge)
     * and the selected field (Title/Author/Year) to pick the right method
     * from SearchEngine via LibraryManager.
     *
     * 9 total combinations: 3 algorithms × 3 fields.
     */
    private void handleSort() {
        String sortBy    = (String) sortByBox.getSelectedItem();
        String algorithm = (String) sortAlgorithmBox.getSelectedItem();

        controller.SearchEngine se   = manager.getSearchEngine();
        List<LibraryItem> all        = manager.getDatabase().getAllItems();
        List<LibraryItem> sorted;

        // Outer switch: which algorithm
        // Inner switch: which field to sort by
        switch (algorithm) {
            case "Selection Sort":
                switch (sortBy) {
                    case "Title":  sorted = se.selectionSortByTitle(all);  break;
                    case "Author": sorted = se.selectionSortByAuthor(all); break;
                    default:       sorted = se.selectionSortByYear(all);   break;
                }
                break;
            case "Insertion Sort":
                switch (sortBy) {
                    case "Title":  sorted = se.insertionSortByTitle(all);  break;
                    case "Author": sorted = se.insertionSortByAuthor(all); break;
                    default:       sorted = se.insertionSortByYear(all);   break;
                }
                break;
            default: // Merge Sort
                switch (sortBy) {
                    case "Title":  sorted = se.mergeSortByTitle(all);  break;
                    case "Author": sorted = se.mergeSortByAuthor(all); break;
                    default:       sorted = se.mergeSortByYear(all);   break;
                }
                break;
        }

        refreshTable(sorted);
        mainWindow.setStatus("Sorted by " + sortBy + " using " + algorithm + ".");
    }

    // ==================== REFRESH TABLE ====================

    /**
     * Clears the results table and repopulates it with the given list of items.
     * Used by both search and sort handlers to display their results.
     */
    public void refreshTable(List<LibraryItem> items) {
        tableModel.setRowCount(0); // clear existing rows
        for (LibraryItem item : items) {
            tableModel.addRow(new Object[]{
                    item.getItemId(),
                    item.getItemType(),
                    item.getTitle(),
                    item.getAuthor(),
                    item.getYear(),
                    item.isAvailable() ? "Yes" : "No"
            });
        }
        resultLabel.setText("  Results: " + items.size());
    }
}
