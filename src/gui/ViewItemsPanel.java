package gui;

import controller.LibraryManager;
import model.LibraryItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * ViewItemsPanel displays all library items in a table.
 * It is the first tab the user sees when the app opens.
 *
 * Features:
 *  - Scrollable table showing all items with ID, type, title, author, year, availability
 *  - Refresh button to reload the list
 *  - Quick Sort dropdown to sort by Title, Author, or Year without going to Search & Sort tab
 *  - Alternating row colours for readability
 *  - Total item count shown at the bottom
 */
public class ViewItemsPanel extends JPanel {

    private LibraryManager manager;        // used to fetch items and sort them
    private MainWindow mainWindow;         // used to update the status bar
    private JTable itemTable;              // the table that displays all items
    private DefaultTableModel tableModel;  // the data model behind the table
    private JLabel totalLabel;             // shows "Total items: X" at the bottom

    /**
     * Constructor - builds the full panel when the tab is opened.
     */
    public ViewItemsPanel(LibraryManager manager, MainWindow mainWindow) {
        this.manager    = manager;
        this.mainWindow = mainWindow;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        setupTopBar();    // heading, refresh button, quick sort controls
        setupTable();     // the main items table
        setupBottomBar(); // total count label
        refreshTable();   // load all items into the table on open
    }

    // ==================== TOP BAR ====================

    /**
     * Builds the top bar containing:
     *  - "All Library Items" heading
     *  - Refresh button
     *  - Quick Sort dropdown (Original Order / By Title / By Author / By Year)
     *  - Sort button
     */
    private void setupTopBar() {
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JLabel heading = new JLabel("All Library Items");
        heading.setFont(new Font("Arial", Font.BOLD, 16));

        // Refresh button - reloads the full unsorted list
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setToolTipText("Reload the items list");
        refreshBtn.addActionListener(e -> {
            refreshTable();
            mainWindow.setStatus("Items list refreshed.");
        });

        // Quick Sort label and dropdown
        JLabel sortLabel = new JLabel("Quick Sort:");
        sortLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        JComboBox<String> quickSortBox = new JComboBox<>(new String[]{
                "Original Order", "By Title", "By Author", "By Year"
        });

        // Sort button - applies the selected sort and updates the table
        JButton sortBtn = new JButton("Sort");
        sortBtn.setBackground(new Color(13, 43, 91));
        sortBtn.setForeground(Color.WHITE);
        sortBtn.setFont(new Font("Arial", Font.BOLD, 12));
        sortBtn.addActionListener(e -> {
            String selected = (String) quickSortBox.getSelectedItem();
            java.util.List<model.LibraryItem> sorted;

            // Delegate sorting to LibraryManager which uses SearchEngine internally
            switch (selected) {
                case "By Title":  sorted = manager.sortByTitle();  break;
                case "By Author": sorted = manager.sortByAuthor(); break;
                case "By Year":   sorted = manager.sortByYear();   break;
                default:          sorted = manager.getDatabase().getAllItems(); // original order
            }

            // Repopulate the table with sorted results
            tableModel.setRowCount(0); // clear existing rows
            for (model.LibraryItem item : sorted) {
                tableModel.addRow(new Object[]{
                        item.getItemId(), item.getItemType(), item.getTitle(),
                        item.getAuthor(), item.getYear(),
                        item.isAvailable() ? "Yes" : "No"
                });
            }
            totalLabel.setText("Total items: " + sorted.size());
            mainWindow.setStatus("Items sorted " + selected + ".");
        });

        topBar.add(heading);
        topBar.add(Box.createHorizontalStrut(20)); // spacer
        topBar.add(refreshBtn);
        topBar.add(Box.createHorizontalStrut(20));
        topBar.add(sortLabel);
        topBar.add(quickSortBox);
        topBar.add(sortBtn);

        add(topBar, BorderLayout.NORTH);
    }

    // ==================== TABLE ====================

    /**
     * Builds the main items table with 6 columns.
     * The table is read-only - cells cannot be edited directly.
     * Alternating row colours make it easier to read.
     */
    private void setupTable() {
        String[] columns = {"ID", "Type", "Title", "Author", "Year", "Available"};

        // DefaultTableModel manages rows and columns of data
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false; // make all cells read-only
            }
        };

        itemTable = new JTable(tableModel);
        itemTable.setFont(new Font("Arial", Font.PLAIN, 13));
        itemTable.setRowHeight(25);
        itemTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        itemTable.getTableHeader().setBackground(new Color(13, 43, 91)); // dark blue header
        itemTable.getTableHeader().setForeground(Color.WHITE);

        // Custom renderer to alternate row background colours
        itemTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    // Even rows = white, odd rows = light blue
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 245, 255));
                }
                return c;
            }
        });

        add(new JScrollPane(itemTable), BorderLayout.CENTER); // wrap in scroll pane
    }

    // ==================== BOTTOM BAR ====================

    /**
     * Adds the "Total items: X" label at the bottom of the panel.
     */
    private void setupBottomBar() {
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalLabel = new JLabel("Total items: 0");
        totalLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        bottomBar.add(totalLabel);
        add(bottomBar, BorderLayout.SOUTH);
    }

    // ==================== REFRESH TABLE ====================

    /**
     * Clears the table and reloads all items from the database.
     * Called on load and after any data changes.
     */
    public void refreshTable() {
        tableModel.setRowCount(0); // clear all existing rows
        List<LibraryItem> items = manager.getDatabase().getAllItems();

        for (LibraryItem item : items) {
            tableModel.addRow(new Object[]{
                    item.getItemId(),
                    item.getItemType(),
                    item.getTitle(),
                    item.getAuthor(),
                    item.getYear(),
                    item.isAvailable() ? "Yes" : "No" // display boolean as readable text
            });
        }
        totalLabel.setText("Total items: " + items.size());
    }
}
