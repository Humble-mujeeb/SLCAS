package gui;

import controller.LibraryManager;
import utils.FileHandler;

import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;

public class AdminPanel extends JPanel {

    private LibraryManager manager;
    private MainWindow mainWindow;
    private JTabbedPane adminTabs;

    public AdminPanel(LibraryManager manager, MainWindow mainWindow) {
        this.manager    = manager;
        this.mainWindow = mainWindow;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        setupAdminTabs();
    }

    private void setupAdminTabs() {
        adminTabs = new JTabbedPane();
        adminTabs.addTab("Add Items",  setupAddItemsTab());
        adminTabs.addTab("Add Users",  setupAddUsersTab());
        adminTabs.addTab("View Users",  setupViewUsersTab());
        adminTabs.addTab("Edit Items", setupEditItemTab());
        adminTabs.addTab("Manage Items", setupManageTab());
        add(adminTabs, BorderLayout.CENTER);
    }

    // ==================== ADD ITEMS TAB ====================

    private JPanel setupAddItemsTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(8, 8, 8, 8);
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Item type selector
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Item Type:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> typeBox = new JComboBox<>(
                new String[]{"Book", "Magazine", "Journal"});
        panel.add(typeBox, gbc);

        // Title
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        JTextField titleField = new JTextField();
        titleField.setToolTipText("Enter item title");
        panel.add(titleField, gbc);

        // Author
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Author:"), gbc);
        gbc.gridx = 1;
        JTextField authorField = new JTextField();
        authorField.setToolTipText("Enter author name");
        panel.add(authorField, gbc);

        // Year
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Year:"), gbc);
        gbc.gridx = 1;
        JTextField yearField = new JTextField();
        yearField.setToolTipText("Enter publication year e.g. 2023");
        panel.add(yearField, gbc);

        // Extra field (Genre / Issue Number / Research Field)
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel extraLabel = new JLabel("Genre:");
        panel.add(extraLabel, gbc);
        gbc.gridx = 1;
        JTextField extraField = new JTextField();
        panel.add(extraField, gbc);

        // Update extra label when type changes
        typeBox.addActionListener(e -> {
            String selected = (String) typeBox.getSelectedItem();
            switch (selected) {
                case "Book":     extraLabel.setText("Genre:");          break;
                case "Magazine": extraLabel.setText("Issue Number:");   break;
                case "Journal":  extraLabel.setText("Research Field:"); break;
            }
        });

        // Add button
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        JButton addBtn = new JButton("Add Item");
        addBtn.setBackground(new Color(13, 43, 91));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFont(new Font("Arial", Font.BOLD, 13));
        addBtn.addActionListener(e -> {
            handleAddItem(typeBox, titleField, authorField, yearField, extraField);
        });
        panel.add(addBtn, gbc);

        return panel;
    }

    // ==================== ADD USERS TAB ====================

    private JPanel setupAddUsersTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(8, 8, 8, 8);
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Name
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField();
        nameField.setToolTipText("Enter user's full name");
        panel.add(nameField, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        JTextField emailField = new JTextField();
        emailField.setToolTipText("Enter user's email address");
        panel.add(emailField, gbc);

        // Add button
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JButton addUserBtn = new JButton("Add User");
        addUserBtn.setBackground(new Color(13, 43, 91));
        addUserBtn.setForeground(Color.WHITE);
        addUserBtn.setFont(new Font("Arial", Font.BOLD, 13));
        addUserBtn.addActionListener(e -> handleAddUser(nameField, emailField));
        panel.add(addUserBtn, gbc);

        return panel;
    }

    // ==================== MANAGE ITEMS TAB ====================

    private JPanel setupManageTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(8, 8, 8, 8);
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Instructions
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel instructions = new JLabel("Enter an Item ID (e.g. BK001) or User ID (e.g. USR001) to delete.");
        instructions.setFont(new Font("Arial", Font.ITALIC, 12));
        instructions.setForeground(new Color(80, 80, 80));
        panel.add(instructions, gbc);

        // ID field
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Item or User ID:"), gbc);
        gbc.gridx = 1;
        JTextField deleteField = new JTextField();
        deleteField.setToolTipText("Enter Item ID e.g. BK001 or User ID e.g. USR001");
        panel.add(deleteField, gbc);

        // Delete button
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JButton deleteBtn = new JButton("Delete Item or User");
        deleteBtn.setBackground(new Color(180, 30, 30));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFont(new Font("Arial", Font.BOLD, 13));
        deleteBtn.addActionListener(e -> {
            String id = deleteField.getText().trim();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter an Item ID or User ID.",
                        "Missing Input", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Try item first
            model.LibraryItem item = manager.getBorrowController().findItemById(id);
            if (item != null) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Delete item: '" + item.getTitle() + "'?",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    manager.removeItem(id);
                    deleteField.setText("");
                    mainWindow.setStatus("Item '" + item.getTitle() + "' deleted.");
                    JOptionPane.showMessageDialog(this,
                            "Item deleted! Click 'Undo Last Action' to restore it.",
                            "Deleted", JOptionPane.INFORMATION_MESSAGE);
                }
                return;
            }

            // Try user
            model.UserAccount user = manager.getDatabase().findUserById(id);
            if (user != null) {
                if (user.getBorrowCount() > 0) {
                    JOptionPane.showMessageDialog(this,
                            "Cannot delete " + user.getName() +
                                    " — they still have borrowed items!\n" +
                                    "Please return all items first.",
                            "Cannot Delete", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Delete user: '" + user.getName() + "'?",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    manager.removeUser(id);
                    deleteField.setText("");
                    mainWindow.setStatus("User '" + user.getName() + "' deleted.");
                    JOptionPane.showMessageDialog(this,
                            "User deleted! Click 'Undo Last Action' to restore them.",
                            "Deleted", JOptionPane.INFORMATION_MESSAGE);
                }
                return;
            }

            // Neither found
            JOptionPane.showMessageDialog(this,
                    "No item or user found with ID: " + id,
                    "Not Found", JOptionPane.ERROR_MESSAGE);
        });
        panel.add(deleteBtn, gbc);

        // Undo button
        gbc.gridy = 3;
        JButton undoBtn = new JButton("Undo Last Action");
        undoBtn.setBackground(new Color(40, 120, 40));
        undoBtn.setForeground(Color.WHITE);
        undoBtn.setFont(new Font("Arial", Font.BOLD, 13));
        undoBtn.addActionListener(e -> {
            String result = manager.undo();
            mainWindow.setStatus(result);
            JOptionPane.showMessageDialog(this,
                    result, "Undo", JOptionPane.INFORMATION_MESSAGE);
        });
        panel.add(undoBtn, gbc);

        // Save button
        gbc.gridy = 4;
        JButton saveBtn = new JButton("Save All Data");
        saveBtn.setBackground(new Color(13, 43, 91));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 13));
        saveBtn.addActionListener(e -> {
            utils.FileHandler.saveItems(manager.getDatabase().getAllItems());
            utils.FileHandler.saveUsers(manager.getDatabase().getAllUsers());
            mainWindow.setStatus("Data saved successfully.");
            JOptionPane.showMessageDialog(this,
                    "All data saved successfully!",
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        });
        panel.add(saveBtn, gbc);

        return panel;
    }

    // ==================== HANDLERS ====================

    private void handleAddItem(JComboBox<String> typeBox, JTextField titleField,
                               JTextField authorField, JTextField yearField,
                               JTextField extraField) {
        String type   = (String) typeBox.getSelectedItem();
        String title  = titleField.getText().trim();
        String author = authorField.getText().trim();
        String extra  = extraField.getText().trim();
        String yearTxt = yearField.getText().trim();

        // Validation
        if (title.isEmpty() || author.isEmpty() || yearTxt.isEmpty() || extra.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearTxt);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Year must be a number e.g. 2023",
                    "Invalid Year",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        switch (type) {
            case "Book":
                manager.addBook(title, author, year, extra);
                break;
            case "Magazine":
                try {
                    manager.addMagazine(title, author, year, Integer.parseInt(extra));
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this,
                            "Issue Number must be a number.",
                            "Invalid Input",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                break;
            case "Journal":
                manager.addJournal(title, author, year, extra);
                break;
        }

        JOptionPane.showMessageDialog(this,
                type + " added successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
        mainWindow.setStatus(type + " '" + title + "' added.");

        // Clear fields
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
        extraField.setText("");
    }

    private void handleAddUser(JTextField nameField, JTextField emailField) {
        String name  = nameField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address.",
                    "Invalid Email",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        manager.addUser(name, email);
        JOptionPane.showMessageDialog(this,
                "User '" + name + "' added successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
        mainWindow.setStatus("User '" + name + "' added.");
        nameField.setText("");
        emailField.setText("");
    }
    // ==================== VIEW USERS TAB ====================

    private JPanel setupViewUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table
        String[] columns = {"User ID", "Name", "Email", "Currently Borrowed", "Total History"};
        DefaultTableModel userTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        JTable userTable = new JTable(userTableModel);
        userTable.setFont(new Font("Arial", Font.PLAIN, 13));
        userTable.setRowHeight(25);
        userTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        userTable.getTableHeader().setBackground(new Color(13, 43, 91));
        userTable.getTableHeader().setForeground(Color.WHITE);

        // Top bar
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel heading = new JLabel("All Registered Users");
        heading.setFont(new Font("Arial", Font.BOLD, 15));

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> {
            userTableModel.setRowCount(0);
            for (var user : manager.getDatabase().getAllUsers()) {
                userTableModel.addRow(new Object[]{
                        user.getUserId(),
                        user.getName(),
                        user.getEmail(),
                        user.getBorrowCount(),
                        user.getBorrowingHistory().size()
                });
            }
            mainWindow.setStatus("Users list refreshed.");
        });

        topBar.add(heading);
        topBar.add(Box.createHorizontalStrut(20));
        topBar.add(refreshBtn);

        // Total label
        JLabel totalLabel = new JLabel("Total users: 0");
        totalLabel.setFont(new Font("Arial", Font.ITALIC, 12));

        // Load users immediately on open
        for (var user : manager.getDatabase().getAllUsers()) {
            userTableModel.addRow(new Object[]{
                    user.getUserId(),
                    user.getName(),
                    user.getEmail(),
                    user.getBorrowCount(),
                    user.getBorrowingHistory().size()
            });
            totalLabel.setText("Total users: " +
                    manager.getDatabase().getAllUsers().size());
        }

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(userTable), BorderLayout.CENTER);
        panel.add(totalLabel, BorderLayout.SOUTH);

        return panel;
    }
    // ==================== EDIT ITEM TAB ====================

    private JPanel setupEditItemTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(8, 8, 8, 8);
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Instructions label
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel instructions = new JLabel("Enter Item ID to load it, then edit the fields and click Save.");
        instructions.setFont(new Font("Arial", Font.ITALIC, 12));
        instructions.setForeground(new Color(80, 80, 80));
        panel.add(instructions, gbc);

        // Item ID field + Load button
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Item ID:"), gbc);
        gbc.gridx = 1;
        JTextField itemIdField = new JTextField();
        itemIdField.setToolTipText("Enter Item ID e.g. BK001");
        panel.add(itemIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JButton loadBtn = new JButton("Load Item");
        loadBtn.setBackground(new Color(80, 80, 160));
        loadBtn.setForeground(Color.WHITE);
        loadBtn.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(loadBtn, gbc);

        // Divider
        gbc.gridy = 3;
        panel.add(new JSeparator(), gbc);

        // Editable fields
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        JTextField titleField = new JTextField();
        titleField.setEnabled(false);
        panel.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Author:"), gbc);
        gbc.gridx = 1;
        JTextField authorField = new JTextField();
        authorField.setEnabled(false);
        panel.add(authorField, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        panel.add(new JLabel("Year:"), gbc);
        gbc.gridx = 1;
        JTextField yearField = new JTextField();
        yearField.setEnabled(false);
        panel.add(yearField, gbc);

        gbc.gridx = 0; gbc.gridy = 7;
        JLabel extraLabel = new JLabel("Extra:");
        panel.add(extraLabel, gbc);
        gbc.gridx = 1;
        JTextField extraField = new JTextField();
        extraField.setEnabled(false);
        panel.add(extraField, gbc);

        // Status label
        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2;
        JLabel statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        statusLabel.setForeground(new Color(13, 43, 91));
        panel.add(statusLabel, gbc);

        // Save button
        gbc.gridy = 9;
        JButton saveBtn = new JButton("Save Changes");
        saveBtn.setBackground(new Color(13, 43, 91));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 13));
        saveBtn.setEnabled(false);
        panel.add(saveBtn, gbc);

        // ---- LOAD BUTTON ACTION ----
        loadBtn.addActionListener(e -> {
            String itemId = itemIdField.getText().trim();
            if (itemId.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter an Item ID.",
                        "Missing Input", JOptionPane.WARNING_MESSAGE);
                return;
            }

            model.LibraryItem item = manager.getBorrowController().findItemById(itemId);
            if (item == null) {
                JOptionPane.showMessageDialog(this,
                        "No item found with ID: " + itemId,
                        "Not Found", JOptionPane.ERROR_MESSAGE);
                statusLabel.setText("Item not found.");
                return;
            }

            // Populate fields
            titleField.setText(item.getTitle());
            authorField.setText(item.getAuthor());
            yearField.setText(String.valueOf(item.getYear()));

            // Set correct extra label and value
            if (item instanceof model.Book) {
                extraLabel.setText("Genre:");
                extraField.setText(((model.Book) item).getGenre());
            } else if (item instanceof model.Magazine) {
                extraLabel.setText("Issue Number:");
                extraField.setText(String.valueOf(((model.Magazine) item).getIssueNumber()));
            } else if (item instanceof model.Journal) {
                extraLabel.setText("Research Field:");
                extraField.setText(((model.Journal) item).getResearchField());
            }

            // Enable fields
            titleField.setEnabled(true);
            authorField.setEnabled(true);
            yearField.setEnabled(true);
            extraField.setEnabled(true);
            saveBtn.setEnabled(true);
            statusLabel.setText("Loaded: " + item.getTitle() + " — make your changes and click Save.");
        });

        // ---- SAVE BUTTON ACTION ----
        saveBtn.addActionListener(e -> {
            String itemId = itemIdField.getText().trim();
            model.LibraryItem item = manager.getBorrowController().findItemById(itemId);
            if (item == null) return;

            String newTitle  = titleField.getText().trim();
            String newAuthor = authorField.getText().trim();
            String newExtra  = extraField.getText().trim();
            String yearTxt   = yearField.getText().trim();

            // Validation
            if (newTitle.isEmpty() || newAuthor.isEmpty() ||
                    yearTxt.isEmpty() || newExtra.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please fill in all fields.",
                        "Missing Information", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int newYear;
            try {
                newYear = Integer.parseInt(yearTxt);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Year must be a number e.g. 2023",
                        "Invalid Year", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Apply changes using setters
            manager.editItem(itemId, newTitle, newAuthor, newYear, newExtra);

            statusLabel.setText("Saved successfully!");
            mainWindow.setStatus("Item " + itemId + " updated.");
            JOptionPane.showMessageDialog(this,
                    "Item updated successfully!",
                    "Saved", JOptionPane.INFORMATION_MESSAGE);

            // Disable fields again
            titleField.setEnabled(false);
            authorField.setEnabled(false);
            yearField.setEnabled(false);
            extraField.setEnabled(false);
            saveBtn.setEnabled(false);
            itemIdField.setText("");
        });

        return panel;
    }
}