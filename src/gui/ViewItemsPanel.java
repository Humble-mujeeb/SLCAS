package gui;

import controller.LibraryManager;
import model.LibraryItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ViewItemsPanel extends JPanel {

    private LibraryManager manager;
    private MainWindow mainWindow;
    private JTable itemTable;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;

    public ViewItemsPanel(LibraryManager manager, MainWindow mainWindow) {
        this.manager    = manager;
        this.mainWindow = mainWindow;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        setupTopBar();
        setupTable();
        setupBottomBar();
        refreshTable();
    }

    // ==================== TOP BAR ====================

    private void setupTopBar() {
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JLabel heading = new JLabel("All Library Items");
        heading.setFont(new Font("Arial", Font.BOLD, 16));

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setToolTipText("Reload the items list");
        refreshBtn.addActionListener(e -> {
            refreshTable();
            mainWindow.setStatus("Items list refreshed.");
        });

        // Quick sort dropdown
        JLabel sortLabel = new JLabel("Quick Sort:");
        sortLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        JComboBox<String> quickSortBox = new JComboBox<>(new String[]{
                "Original Order", "By Title", "By Author", "By Year"
        });

        JButton sortBtn = new JButton("Sort");
        sortBtn.setBackground(new Color(13, 43, 91));
        sortBtn.setForeground(Color.WHITE);
        sortBtn.setFont(new Font("Arial", Font.BOLD, 12));
        sortBtn.addActionListener(e -> {
            String selected = (String) quickSortBox.getSelectedItem();
            java.util.List<model.LibraryItem> sorted;
            switch (selected) {
                case "By Title":  sorted = manager.sortByTitle();  break;
                case "By Author": sorted = manager.sortByAuthor(); break;
                case "By Year":   sorted = manager.sortByYear();   break;
                default:          sorted = manager.getDatabase().getAllItems();
            }
            tableModel.setRowCount(0);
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
        topBar.add(Box.createHorizontalStrut(20));
        topBar.add(refreshBtn);
        topBar.add(Box.createHorizontalStrut(20));
        topBar.add(sortLabel);
        topBar.add(quickSortBox);
        topBar.add(sortBtn);

        add(topBar, BorderLayout.NORTH);
    }

    // ==================== TABLE ====================

    private void setupTable() {
        // Column headers
        String[] columns = {"ID", "Type", "Title", "Author", "Year", "Available"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false; // make table read-only
            }
        };

        itemTable = new JTable(tableModel);
        itemTable.setFont(new Font("Arial", Font.PLAIN, 13));
        itemTable.setRowHeight(25);
        itemTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        itemTable.getTableHeader().setBackground(new Color(13, 43, 91));
        itemTable.getTableHeader().setForeground(Color.WHITE);

        // Alternate row colors
        itemTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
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

        JScrollPane scrollPane = new JScrollPane(itemTable);
        add(scrollPane, BorderLayout.CENTER);
    }

    // ==================== BOTTOM BAR ====================

    private void setupBottomBar() {
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalLabel = new JLabel("Total items: 0");
        totalLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        bottomBar.add(totalLabel);
        add(bottomBar, BorderLayout.SOUTH);
    }

    // ==================== REFRESH TABLE ====================

    public void refreshTable() {
        tableModel.setRowCount(0); // clear table
        List<LibraryItem> items = manager.getDatabase().getAllItems();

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
        totalLabel.setText("Total items: " + items.size());
    }
}