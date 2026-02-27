package gui;

import controller.LibraryManager;
import model.LibraryItem;
import model.UserAccount;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class BorrowPanel extends JPanel {

    private LibraryManager manager;
    private MainWindow mainWindow;
    private JTextField userIdField;
    private JTextField itemIdField;
    private JTable borrowTable;
    private DefaultTableModel tableModel;
    private JTable queueTable;
    private DefaultTableModel queueTableModel;
    private JLabel queueLabel;

    // We track the queue per item: itemId -> list of userIds
    private java.util.LinkedHashMap<String, java.util.List<String>> itemQueues = new java.util.LinkedHashMap<>();

    public BorrowPanel(LibraryManager manager, MainWindow mainWindow) {
        this.manager    = manager;
        this.mainWindow = mainWindow;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        setupTopForm();
        setupBorrowTable();
        setupQueueTable();
        refreshTable();
    }

    // ==================== TOP FORM ====================

    private void setupTopForm() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Borrow / Return Item"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // User ID field
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("User ID:"), gbc);
        gbc.gridx = 1;
        userIdField = new JTextField(15);
        userIdField.setToolTipText("Enter the User ID e.g. USR001");
        formPanel.add(userIdField, gbc);

        // Item ID field
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Item ID:"), gbc);
        gbc.gridx = 1;
        itemIdField = new JTextField(15);
        itemIdField.setToolTipText("Enter the Item ID e.g. BK001");
        formPanel.add(itemIdField, gbc);

        // Borrow button
        gbc.gridx = 0; gbc.gridy = 2;
        JButton borrowBtn = new JButton("Borrow Item");
        borrowBtn.setBackground(new Color(13, 43, 91));
        borrowBtn.setForeground(Color.WHITE);
        borrowBtn.setFont(new Font("Arial", Font.BOLD, 13));
        borrowBtn.addActionListener(e -> handleBorrow());
        formPanel.add(borrowBtn, gbc);

        // Return button
        gbc.gridx = 1;
        JButton returnBtn = new JButton("Return Item");
        returnBtn.setBackground(new Color(180, 30, 30));
        returnBtn.setForeground(Color.WHITE);
        returnBtn.setFont(new Font("Arial", Font.BOLD, 13));
        returnBtn.addActionListener(e -> handleReturn());
        formPanel.add(returnBtn, gbc);

        add(formPanel, BorderLayout.NORTH);
    }

    // ==================== CURRENTLY BORROWED TABLE ====================

    private void setupBorrowTable() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Currently Borrowed Items"));

        String[] columns = {"User ID", "User Name", "Item ID", "Item Title"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        borrowTable = new JTable(tableModel);
        borrowTable.setFont(new Font("Arial", Font.PLAIN, 13));
        borrowTable.setRowHeight(25);
        borrowTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        borrowTable.getTableHeader().setBackground(new Color(13, 43, 91));
        borrowTable.getTableHeader().setForeground(Color.WHITE);

        tablePanel.add(new JScrollPane(borrowTable), BorderLayout.CENTER);
        add(tablePanel, BorderLayout.CENTER);
    }

    // ==================== RESERVATION QUEUE TABLE ====================

    private void setupQueueTable() {
        JPanel queuePanel = new JPanel(new BorderLayout());
        queuePanel.setBorder(BorderFactory.createTitledBorder("Reservation Queue (Waitlist)"));
        queuePanel.setPreferredSize(new Dimension(0, 200));

        String[] columns = {"Position", "User ID", "User Name", "Waiting For (Item ID)", "Item Title"};
        queueTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        queueTable = new JTable(queueTableModel);
        queueTable.setFont(new Font("Arial", Font.PLAIN, 13));
        queueTable.setRowHeight(25);
        queueTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        queueTable.getTableHeader().setBackground(new Color(180, 30, 30));
        queueTable.getTableHeader().setForeground(Color.WHITE);

        queueLabel = new JLabel("  Total waiting: 0");
        queueLabel.setFont(new Font("Arial", Font.ITALIC, 12));

        queuePanel.add(new JScrollPane(queueTable), BorderLayout.CENTER);
        queuePanel.add(queueLabel, BorderLayout.SOUTH);

        add(queuePanel, BorderLayout.SOUTH);
    }

    // ==================== BORROW HANDLER ====================

    private void handleBorrow() {
        String userId = userIdField.getText().trim();
        String itemId = itemIdField.getText().trim();

        // Input validation
        if (userId.isEmpty() || itemId.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both User ID and Item ID.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Find user and item first
        model.LibraryItem item = manager.getBorrowController().findItemById(itemId);
        model.UserAccount user = manager.getDatabase().findUserById(userId);

        // Check if IDs are valid
        if (item == null || user == null) {
            JOptionPane.showMessageDialog(this,
                    "Invalid User ID or Item ID. Please check and try again.",
                    "Not Found",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // If item is unavailable, add to queue
        if (!item.isAvailable()) {
            // Add to our visible queue
            itemQueues.putIfAbsent(itemId, new java.util.ArrayList<>());
            List<String> queue = itemQueues.get(itemId);

            // Check if user is already in queue for this item
            if (queue.contains(userId)) {
                JOptionPane.showMessageDialog(this,
                        user.getName() + " is already in the waitlist for '" + item.getTitle() + "'!",
                        "Already in Queue",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            queue.add(userId);

            // Also add to the database queue
            manager.getDatabase().addToReservationQueue(userId);

            int position = queue.size();
            JOptionPane.showMessageDialog(this,
                    "'" + item.getTitle() + "' is currently unavailable.\n\n" +
                            user.getName() + " has been added to the waitlist!\n" +
                            "Position in queue: #" + position,
                    "Added to Waitlist",
                    JOptionPane.INFORMATION_MESSAGE);

            mainWindow.setStatus(user.getName() + " is #" + position + " in queue for " + item.getTitle());
            clearFields();
            refreshQueueTable();
            return;
        }

        // Item is available — borrow it
        boolean success = manager.borrowItem(userId, itemId);
        if (success) {
            JOptionPane.showMessageDialog(this,
                    "'" + item.getTitle() + "' borrowed successfully by " + user.getName() + "!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            mainWindow.setStatus("Item " + itemId + " borrowed by " + userId);
            clearFields();
            refreshTable();
        }
    }

    // ==================== RETURN HANDLER ====================

    private void handleReturn() {
        String userId = userIdField.getText().trim();
        String itemId = itemIdField.getText().trim();

        if (userId.isEmpty() || itemId.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both User ID and Item ID.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        model.LibraryItem item = manager.getBorrowController().findItemById(itemId);
        model.UserAccount user = manager.getDatabase().findUserById(userId);

        if (item == null || user == null) {
            JOptionPane.showMessageDialog(this,
                    "Invalid User ID or Item ID.",
                    "Not Found",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean success = manager.returnItem(userId, itemId);

        if (success) {
            // Check if anyone is waiting in queue for this item
            List<String> queue = itemQueues.get(itemId);
            if (queue != null && !queue.isEmpty()) {
                String nextUserId = queue.remove(0); // take first in queue
                model.UserAccount nextUser = manager.getDatabase().findUserById(nextUserId);

                // Auto borrow for next person
                manager.borrowItem(nextUserId, itemId);

                String nextUserName = (nextUser != null) ? nextUser.getName() : nextUserId;
                JOptionPane.showMessageDialog(this,
                        "'" + item.getTitle() + "' returned by " + user.getName() + "!\n\n" +
                                "Automatically assigned to next in queue:\n" +
                                nextUserName + " (#1 in waitlist)",
                        "Returned & Reassigned",
                        JOptionPane.INFORMATION_MESSAGE);
                mainWindow.setStatus(item.getTitle() + " returned and given to " + nextUserName);
            } else {
                JOptionPane.showMessageDialog(this,
                        "'" + item.getTitle() + "' returned successfully by " + user.getName() + "!",
                        "Returned",
                        JOptionPane.INFORMATION_MESSAGE);
                mainWindow.setStatus("Item " + itemId + " returned by " + userId);
            }

            clearFields();
            refreshTable();
            refreshQueueTable();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Could not return item. This user may not have borrowed it.",
                    "Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== REFRESH BORROW TABLE ====================

    public void refreshTable() {
        tableModel.setRowCount(0);
        List<UserAccount> users = manager.getDatabase().getAllUsers();

        for (UserAccount user : users) {
            for (String itemId : user.getCurrentlyBorrowed()) {
                LibraryItem item = manager.getBorrowController().findItemById(itemId);
                String itemTitle = (item != null) ? item.getTitle() : "Unknown";
                tableModel.addRow(new Object[]{
                        user.getUserId(),
                        user.getName(),
                        itemId,
                        itemTitle
                });
            }
        }
        refreshQueueTable();
    }

    // ==================== REFRESH QUEUE TABLE ====================

    private void refreshQueueTable() {
        queueTableModel.setRowCount(0);
        int totalWaiting = 0;

        for (String itemId : itemQueues.keySet()) {
            List<String> queue = itemQueues.get(itemId);
            LibraryItem item = manager.getBorrowController().findItemById(itemId);
            String itemTitle = (item != null) ? item.getTitle() : "Unknown";

            for (int i = 0; i < queue.size(); i++) {
                String waitingUserId = queue.get(i);
                UserAccount waitingUser = manager.getDatabase().findUserById(waitingUserId);
                String waitingUserName = (waitingUser != null) ? waitingUser.getName() : waitingUserId;

                queueTableModel.addRow(new Object[]{
                        "#" + (i + 1),
                        waitingUserId,
                        waitingUserName,
                        itemId,
                        itemTitle
                });
                totalWaiting++;
            }
        }

        queueLabel.setText("  Total waiting: " + totalWaiting);
    }

    // ==================== HELPERS ====================

    private void clearFields() {
        userIdField.setText("");
        itemIdField.setText("");
    }
}