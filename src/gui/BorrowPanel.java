package gui;

import controller.LibraryManager;
import model.LibraryItem;
import model.UserAccount;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * BorrowPanel handles all borrow and return operations from the GUI.
 *
 * Features:
 *  - Input form for User ID and Item ID
 *  - Borrow button: borrows an item or adds user to waitlist if unavailable
 *  - Return button: returns an item and auto-assigns to next person in queue
 *  - Currently Borrowed table: shows all active borrows
 *  - Reservation Queue table: shows who is waiting for which item
 *
 * Uses a LinkedHashMap (itemQueues) to track the per-item waitlist visually.
 * The queue is shown with position numbers (#1, #2, etc.).
 */
public class BorrowPanel extends JPanel {

    private LibraryManager manager;
    private MainWindow mainWindow;

    // Form input fields
    private JTextField userIdField;
    private JTextField itemIdField;

    // Currently borrowed items table
    private JTable borrowTable;
    private DefaultTableModel tableModel;

    // Reservation queue table
    private JTable queueTable;
    private DefaultTableModel queueTableModel;
    private JLabel queueLabel; // shows "Total waiting: X"

    /**
     * Per-item queue map: itemId → list of userIds waiting for that item.
     * LinkedHashMap preserves insertion order so queue positions stay correct.
     * This is the visible queue shown in the GUI table.
     */
    private java.util.LinkedHashMap<String, java.util.List<String>> itemQueues =
            new java.util.LinkedHashMap<>();

    /**
     * Constructor - builds all sections of the panel.
     */
    public BorrowPanel(LibraryManager manager, MainWindow mainWindow) {
        this.manager    = manager;
        this.mainWindow = mainWindow;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        setupTopForm();      // the borrow/return input form
        setupBorrowTable();  // the currently borrowed items table
        setupQueueTable();   // the reservation queue table
        refreshTable();      // load current borrow data on open
    }

    // ==================== TOP FORM ====================

    /**
     * Builds the input form with User ID field, Item ID field,
     * and the Borrow / Return buttons.
     */
    private void setupTopForm() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Borrow / Return Item"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        // User ID input
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("User ID:"), gbc);
        gbc.gridx = 1;
        userIdField = new JTextField(15);
        userIdField.setToolTipText("Enter the User ID e.g. USR001");
        formPanel.add(userIdField, gbc);

        // Item ID input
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

    /**
     * Builds the table showing all currently borrowed items.
     * Columns: User ID, User Name, Item ID, Item Title.
     */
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

    /**
     * Builds the queue table at the bottom showing who is waiting for what.
     * Columns: Position, User ID, User Name, Waiting For (Item ID), Item Title.
     * Header is red to visually distinguish it from the main table.
     */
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
        queueTable.getTableHeader().setBackground(new Color(180, 30, 30)); // red header
        queueTable.getTableHeader().setForeground(Color.WHITE);

        // Label showing total people currently waiting
        queueLabel = new JLabel("  Total waiting: 0");
        queueLabel.setFont(new Font("Arial", Font.ITALIC, 12));

        queuePanel.add(new JScrollPane(queueTable), BorderLayout.CENTER);
        queuePanel.add(queueLabel, BorderLayout.SOUTH);

        add(queuePanel, BorderLayout.SOUTH);
    }

    // ==================== BORROW HANDLER ====================

    /**
     * Handles the Borrow button click.
     *
     * Logic:
     *  1. Validate both fields are filled
     *  2. Check the user and item actually exist
     *  3. If item is unavailable: add user to per-item queue and show position
     *  4. If item is available: call manager.borrowItem() and refresh table
     */
    private void handleBorrow() {
        String userId = userIdField.getText().trim();
        String itemId = itemIdField.getText().trim();

        // Validate inputs
        if (userId.isEmpty() || itemId.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both User ID and Item ID.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validate that both IDs exist
        model.LibraryItem item = manager.getBorrowController().findItemById(itemId);
        model.UserAccount user = manager.getDatabase().findUserById(userId);

        if (item == null || user == null) {
            JOptionPane.showMessageDialog(this,
                    "Invalid User ID or Item ID. Please check and try again.",
                    "Not Found", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Item is already borrowed by someone else — add to waitlist
        if (!item.isAvailable()) {
            // Initialise the queue list for this item if it doesn't exist yet
            itemQueues.putIfAbsent(itemId, new java.util.ArrayList<>());
            List<String> queue = itemQueues.get(itemId);

            // Prevent the same user from joining the queue twice for the same item
            if (queue.contains(userId)) {
                JOptionPane.showMessageDialog(this,
                        user.getName() + " is already in the waitlist for '" + item.getTitle() + "'!",
                        "Already in Queue", JOptionPane.WARNING_MESSAGE);
                return;
            }

            queue.add(userId); // add to the end of the queue
            manager.getDatabase().addToReservationQueue(userId); // also add to database queue

            int position = queue.size(); // their position (1-based)
            JOptionPane.showMessageDialog(this,
                    "'" + item.getTitle() + "' is currently unavailable.\n\n" +
                            user.getName() + " has been added to the waitlist!\n" +
                            "Position in queue: #" + position,
                    "Added to Waitlist", JOptionPane.INFORMATION_MESSAGE);

            mainWindow.setStatus(user.getName() + " is #" + position + " in queue for " + item.getTitle());
            clearFields();
            refreshQueueTable(); // update the queue display
            return;
        }

        // Item is available — borrow it normally
        boolean success = manager.borrowItem(userId, itemId);
        if (success) {
            JOptionPane.showMessageDialog(this,
                    "'" + item.getTitle() + "' borrowed successfully by " + user.getName() + "!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            mainWindow.setStatus("Item " + itemId + " borrowed by " + userId);
            clearFields();
            refreshTable(); // update the borrowed items table
        }
    }

    // ==================== RETURN HANDLER ====================

    /**
     * Handles the Return button click.
     *
     * Logic:
     *  1. Validate both fields are filled
     *  2. Check user and item exist
     *  3. Call manager.returnItem()
     *  4. If someone is in the queue for this item, auto-borrow it for them
     *  5. Refresh both tables
     */
    private void handleReturn() {
        String userId = userIdField.getText().trim();
        String itemId = itemIdField.getText().trim();

        if (userId.isEmpty() || itemId.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both User ID and Item ID.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        model.LibraryItem item = manager.getBorrowController().findItemById(itemId);
        model.UserAccount user = manager.getDatabase().findUserById(userId);

        if (item == null || user == null) {
            JOptionPane.showMessageDialog(this,
                    "Invalid User ID or Item ID.",
                    "Not Found", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean success = manager.returnItem(userId, itemId);

        if (success) {
            // Check if anyone is in the GUI queue for this item
            List<String> queue = itemQueues.get(itemId);
            if (queue != null && !queue.isEmpty()) {
                String nextUserId = queue.remove(0); // take the first person in line
                model.UserAccount nextUser = manager.getDatabase().findUserById(nextUserId);

                // Auto-borrow the item for the next person
                manager.borrowItem(nextUserId, itemId);

                String nextUserName = (nextUser != null) ? nextUser.getName() : nextUserId;
                JOptionPane.showMessageDialog(this,
                        "'" + item.getTitle() + "' returned by " + user.getName() + "!\n\n" +
                                "Automatically assigned to next in queue:\n" +
                                nextUserName + " (#1 in waitlist)",
                        "Returned & Reassigned", JOptionPane.INFORMATION_MESSAGE);
                mainWindow.setStatus(item.getTitle() + " returned and given to " + nextUserName);
            } else {
                // No one waiting — simple return
                JOptionPane.showMessageDialog(this,
                        "'" + item.getTitle() + "' returned successfully by " + user.getName() + "!",
                        "Returned", JOptionPane.INFORMATION_MESSAGE);
                mainWindow.setStatus("Item " + itemId + " returned by " + userId);
            }

            clearFields();
            refreshTable();
            refreshQueueTable();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Could not return item. This user may not have borrowed it.",
                    "Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== REFRESH BORROW TABLE ====================

    /**
     * Rebuilds the Currently Borrowed table by scanning all users
     * and listing every item they currently have.
     */
    public void refreshTable() {
        tableModel.setRowCount(0); // clear existing rows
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
        refreshQueueTable(); // always refresh queue alongside borrow table
    }

    // ==================== REFRESH QUEUE TABLE ====================

    /**
     * Rebuilds the Reservation Queue table from the itemQueues map.
     * Shows each waiting user with their position number and the item they're waiting for.
     */
    private void refreshQueueTable() {
        queueTableModel.setRowCount(0);
        int totalWaiting = 0;

        // Iterate through each item's queue
        for (String itemId : itemQueues.keySet()) {
            List<String> queue = itemQueues.get(itemId);
            LibraryItem item   = manager.getBorrowController().findItemById(itemId);
            String itemTitle   = (item != null) ? item.getTitle() : "Unknown";

            // Add a row for each user waiting for this item
            for (int i = 0; i < queue.size(); i++) {
                String waitingUserId   = queue.get(i);
                UserAccount waitingUser = manager.getDatabase().findUserById(waitingUserId);
                String waitingUserName = (waitingUser != null) ? waitingUser.getName() : waitingUserId;

                queueTableModel.addRow(new Object[]{
                        "#" + (i + 1),   // position in queue (1-based)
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

    /** Clears both input fields after a successful action */
    private void clearFields() {
        userIdField.setText("");
        itemIdField.setText("");
    }
}
