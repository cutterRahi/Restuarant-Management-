import java.awt.*;
import java.sql.*;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;


public class RestaurantManagementSystem extends JFrame {

    private JLabel totalCustomersLabel;
    private JLabel totalItemsLabel;
    private JLabel totalOrdersLabel;

    public RestaurantManagementSystem() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        setTitle("Restaurant Management Dashboard");
        setSize(650, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel headerLabel = new JLabel("Restaurant Management System", SwingConstants.CENTER);
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        mainPanel.add(headerLabel, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Quick Overview"));

        totalCustomersLabel = createStatCard("Customers: 0", new Color(220, 240, 255));
        totalItemsLabel = createStatCard("Menu Items: 0", new Color(230, 255, 230));
        totalOrdersLabel = createStatCard("Total Orders: 0", new Color(255, 240, 220));

        statsPanel.add(totalCustomersLabel);
        statsPanel.add(totalItemsLabel);
        statsPanel.add(totalOrdersLabel);

        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JButton customerButton = new JButton("Manage Customers");
        JButton menuButton = new JButton("Manage Menu Items");
        JButton orderButton = new JButton("Manage Orders");
        JButton exitButton = new JButton("Exit Application");

        customerButton.setFont(new Font("SansSerif", Font.PLAIN, 15));
        menuButton.setFont(new Font("SansSerif", Font.PLAIN, 15));
        orderButton.setFont(new Font("SansSerif", Font.PLAIN, 15));
        exitButton.setFont(new Font("SansSerif", Font.PLAIN, 15));

        buttonPanel.add(customerButton);
        buttonPanel.add(menuButton);
        buttonPanel.add(orderButton);
        buttonPanel.add(exitButton);

        JPanel centerContainer = new JPanel(new BorderLayout(10, 10));
        centerContainer.add(statsPanel, BorderLayout.NORTH);
        centerContainer.add(buttonPanel, BorderLayout.CENTER);

        mainPanel.add(centerContainer, BorderLayout.CENTER);
        add(mainPanel);

        customerButton.addActionListener(e -> {
            new CustomerForm();
            refreshStats();
        });
        menuButton.addActionListener(e -> {
            new MenuItemForm();
            refreshStats();
        });
        orderButton.addActionListener(e -> {
            new OrderForm();
            refreshStats();
        });
        exitButton.addActionListener(e -> System.exit(0));

        refreshStats();
        setVisible(true);
    }

    private JLabel createStatCard(String title, Color bgColor) {
        JLabel label = new JLabel(title, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        label.setOpaque(true);
        label.setBackground(bgColor);
        label.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        return label;
    }

    private void refreshStats() {
        totalCustomersLabel.setText("Customers: " + getRecordCount("customer"));
        totalItemsLabel.setText("Menu Items: " + getRecordCount("menu_item"));
        totalOrdersLabel.setText("Total Orders: " + getRecordCount("restaurant_order"));
    }

    private int getRecordCount(String tableName) {
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ignored) {}
        return 0;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RestaurantManagementSystem::new);
    }
}



class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/restaurant_db";
    private static final String USER = "root";
    private static final String PASSWORD = ""; 

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}



enum ItemType {
    FOOD,
    DRINK,
    DESSERT
}



class CustomerForm extends JFrame {

    private JTextField nameField, phoneField, emailField, searchField;
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private int selectedCustomerId = -1;

    public CustomerForm() {
        setTitle("Customer Management Panel");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Customer Information"));

        form.add(new JLabel("Name:"));
        nameField = new JTextField();
        form.add(nameField);

        form.add(new JLabel("Phone:"));
        phoneField = new JTextField();
        form.add(phoneField);

        form.add(new JLabel("Email:"));
        emailField = new JTextField();
        form.add(emailField);

        JButton saveButton = new JButton("Save / Add");
        saveButton.setBackground(new Color(200, 240, 200));
        form.add(saveButton);

        JButton updateButton = new JButton("Update");
        updateButton.setBackground(new Color(220, 230, 250));
        form.add(updateButton);

        JButton deleteButton = new JButton("Delete");
        deleteButton.setBackground(new Color(255, 200, 200));
        form.add(deleteButton);

        JButton clearButton = new JButton("Clear Form");
        form.add(clearButton);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.add(new JLabel("Search Customer: "), BorderLayout.WEST);
        searchField = new JTextField();
        searchPanel.add(searchField, BorderLayout.CENTER);

        JPanel topContainer = new JPanel(new BorderLayout(5, 5));
        topContainer.add(form, BorderLayout.NORTH);
        topContainer.add(searchPanel, BorderLayout.SOUTH);

        mainPanel.add(topContainer, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "Name", "Phone", "Email"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(mainPanel);

        saveButton.addActionListener(e -> saveCustomer());
        updateButton.addActionListener(e -> updateCustomer());
        deleteButton.addActionListener(e -> deleteCustomer());
        clearButton.addActionListener(e -> clearFields());

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
            private void filter() {
                String text = searchField.getText();
                if (text.trim().length() == 0) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int modelRow = table.convertRowIndexToModel(table.getSelectedRow());
                selectedCustomerId = Integer.parseInt(model.getValueAt(modelRow, 0).toString());
                nameField.setText(model.getValueAt(modelRow, 1).toString());
                phoneField.setText(model.getValueAt(modelRow, 2).toString());
                emailField.setText(model.getValueAt(modelRow, 3).toString());
            }
        });

        loadCustomers();
        setVisible(true);
    }

    private void saveCustomer() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All input fields are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "INSERT INTO customer(name, phone, email) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, email);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer added successfully!");
            clearFields();
            loadCustomers();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCustomer() {
        if (selectedCustomerId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All input fields are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "UPDATE customer SET name = ?, phone = ?, email = ? WHERE customer_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, email);
            ps.setInt(4, selectedCustomerId);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer updated successfully!");
            clearFields();
            loadCustomers();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCustomer() {
        if (selectedCustomerId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this customer?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM customer WHERE customer_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedCustomerId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer deleted successfully!");
            clearFields();
            loadCustomers();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadCustomers() {
        model.setRowCount(0);
        String sql = "SELECT * FROM customer";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading customers: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        selectedCustomerId = -1;
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        table.clearSelection();
    }
}



class MenuItemForm extends JFrame {

    private JTextField nameField, priceField, searchField;
    private JRadioButton foodButton, drinkButton, dessertButton;
    private ButtonGroup group;
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private int selectedItemId = -1;

    public MenuItemForm() {
        setTitle("Menu Management Panel");
        setSize(850, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Menu Item Details"));

        form.add(new JLabel("Item Name:"));
        nameField = new JTextField();
        form.add(nameField);

        form.add(new JLabel("Price ($):"));
        priceField = new JTextField();
        form.add(priceField);

        form.add(new JLabel("Category Type:"));
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        foodButton = new JRadioButton("Food");
        drinkButton = new JRadioButton("Drink");
        dessertButton = new JRadioButton("Dessert");

        group = new ButtonGroup();
        group.add(foodButton);
        group.add(drinkButton);
        group.add(dessertButton);

        typePanel.add(foodButton);
        typePanel.add(drinkButton);
        typePanel.add(dessertButton);
        form.add(typePanel);

        JButton saveButton = new JButton("Save Item");
        saveButton.setBackground(new Color(200, 240, 200));
        form.add(saveButton);

        JButton updateButton = new JButton("Update");
        updateButton.setBackground(new Color(220, 230, 250));
        form.add(updateButton);

        JButton deleteButton = new JButton("Delete");
        deleteButton.setBackground(new Color(255, 200, 200));
        form.add(deleteButton);

        JButton clearButton = new JButton("Clear Form");
        form.add(clearButton);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.add(new JLabel("Search Menu Items: "), BorderLayout.WEST);
        searchField = new JTextField();
        searchPanel.add(searchField, BorderLayout.CENTER);

        JPanel topContainer = new JPanel(new BorderLayout(5, 5));
        topContainer.add(form, BorderLayout.NORTH);
        topContainer.add(searchPanel, BorderLayout.SOUTH);

        mainPanel.add(topContainer, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "Item Name", "Price", "Category"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(mainPanel);

        saveButton.addActionListener(e -> saveItem());
        updateButton.addActionListener(e -> updateItem());
        deleteButton.addActionListener(e -> deleteItem());
        clearButton.addActionListener(e -> clearFields());

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
            private void filter() {
                String text = searchField.getText();
                if (text.trim().length() == 0) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int modelRow = table.convertRowIndexToModel(table.getSelectedRow());
                selectedItemId = Integer.parseInt(model.getValueAt(modelRow, 0).toString());
                nameField.setText(model.getValueAt(modelRow, 1).toString());
                priceField.setText(model.getValueAt(modelRow, 2).toString());
                String typeStr = model.getValueAt(modelRow, 3).toString();
                if ("FOOD".equalsIgnoreCase(typeStr)) foodButton.setSelected(true);
                else if ("DRINK".equalsIgnoreCase(typeStr)) drinkButton.setSelected(true);
                else if ("DESSERT".equalsIgnoreCase(typeStr)) dessertButton.setSelected(true);
            }
        });

        loadItems();
        setVisible(true);
    }

    private ItemType getSelectedType() {
        if (foodButton.isSelected()) return ItemType.FOOD;
        if (drinkButton.isSelected()) return ItemType.DRINK;
        if (dessertButton.isSelected()) return ItemType.DESSERT;
        return null;
    }

    private void saveItem() {
        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();
        ItemType type = getSelectedType();

        if (name.isEmpty() || priceText.isEmpty() || type == null) {
            JOptionPane.showMessageDialog(this, "Please complete all fields and select a category.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double price = Double.parseDouble(priceText);
            String sql = "INSERT INTO menu_item (item_name, price, item_type) VALUES (?, ?, ?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setDouble(2, price);
                ps.setString(3, type.name());

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Menu Item added successfully!");
                clearFields();
                loadItems();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateItem() {
        if (selectedItemId == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();
        ItemType type = getSelectedType();

        if (name.isEmpty() || priceText.isEmpty() || type == null) {
            JOptionPane.showMessageDialog(this, "Please complete all fields and select a category.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double price = Double.parseDouble(priceText);
            String sql = "UPDATE menu_item SET item_name = ?, price = ?, item_type = ? WHERE item_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setDouble(2, price);
                ps.setString(3, type.name());
                ps.setInt(4, selectedItemId);

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Menu Item updated successfully!");
                clearFields();
                loadItems();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteItem() {
        if (selectedItemId == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this menu item?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM menu_item WHERE item_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedItemId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Menu item deleted successfully!");
            clearFields();
            loadItems();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadItems() {
        model.setRowCount(0);
        String sql = "SELECT * FROM menu_item";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("item_id"),
                        rs.getString("item_name"),
                        rs.getDouble("price"),
                        rs.getString("item_type")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading menu items: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        selectedItemId = -1;
        nameField.setText("");
        priceField.setText("");
        group.clearSelection();
        table.clearSelection();
    }
}



class OrderForm extends JFrame {

    private JTextField customerIdField, searchField;
    private JSpinner dateSpinner;
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private int selectedOrderId = -1;

    public OrderForm() {
        setTitle("Order Management Panel");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Place / Manage Order"));

        form.add(new JLabel("Customer ID:"));
        customerIdField = new JTextField();
        form.add(customerIdField);

        form.add(new JLabel("Order Date:"));
        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        form.add(dateSpinner);

        JButton saveButton = new JButton("Create Order");
        saveButton.setBackground(new Color(200, 240, 200));
        form.add(saveButton);

        JButton updateButton = new JButton("Update Order");
        updateButton.setBackground(new Color(220, 230, 250));
        form.add(updateButton);

        JButton deleteButton = new JButton("Delete Order");
        deleteButton.setBackground(new Color(255, 200, 200));
        form.add(deleteButton);

        JButton clearButton = new JButton("Clear Form");
        form.add(clearButton);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.add(new JLabel("Search Orders: "), BorderLayout.WEST);
        searchField = new JTextField();
        searchPanel.add(searchField, BorderLayout.CENTER);

        JPanel topContainer = new JPanel(new BorderLayout(5, 5));
        topContainer.add(form, BorderLayout.NORTH);
        topContainer.add(searchPanel, BorderLayout.SOUTH);

        mainPanel.add(topContainer, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Order ID", "Customer ID", "Order Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(mainPanel);

        saveButton.addActionListener(e -> saveOrder());
        updateButton.addActionListener(e -> updateOrder());
        deleteButton.addActionListener(e -> deleteOrder());
        clearButton.addActionListener(e -> clearFields());

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
            private void filter() {
                String text = searchField.getText();
                if (text.trim().length() == 0) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int modelRow = table.convertRowIndexToModel(table.getSelectedRow());
                selectedOrderId = Integer.parseInt(model.getValueAt(modelRow, 0).toString());
                customerIdField.setText(model.getValueAt(modelRow, 1).toString());
                try {
                    Object dateValue = model.getValueAt(modelRow, 2);
                    if (dateValue instanceof Date) {
                        dateSpinner.setValue(dateValue);
                    } else {
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                        dateSpinner.setValue(sdf.parse(dateValue.toString()));
                    }
                } catch (Exception ignored) {}
            }
        });

        loadOrders();
        setVisible(true);
    }

    private boolean customerExists(int customerId) {
        String sql = "SELECT customer_id FROM customer WHERE customer_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    private void saveOrder() {
        String customerIdText = customerIdField.getText().trim();

        if (customerIdText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Customer ID field cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int customerId = Integer.parseInt(customerIdText);

            if (!customerExists(customerId)) {
                JOptionPane.showMessageDialog(this, "Customer ID " + customerId + " does not exist. Please register the customer first.", "Customer Not Found", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Date selectedDate = (Date) dateSpinner.getValue();
            java.sql.Date sqlDate = new java.sql.Date(selectedDate.getTime());

            String sql = "INSERT INTO restaurant_order (customer_id, order_date) VALUES (?, ?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, customerId);
                ps.setDate(2, sqlDate);

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Order placed successfully!");
                clearFields();
                loadOrders();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Customer ID must be a valid integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateOrder() {
        if (selectedOrderId == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String customerIdText = customerIdField.getText().trim();

        if (customerIdText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Customer ID field cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int customerId = Integer.parseInt(customerIdText);

            if (!customerExists(customerId)) {
                JOptionPane.showMessageDialog(this, "Customer ID " + customerId + " does not exist.", "Customer Not Found", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Date selectedDate = (Date) dateSpinner.getValue();
            java.sql.Date sqlDate = new java.sql.Date(selectedDate.getTime());

            String sql = "UPDATE restaurant_order SET customer_id = ?, order_date = ? WHERE order_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, customerId);
                ps.setDate(2, sqlDate);
                ps.setInt(3, selectedOrderId);

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Order updated successfully!");
                clearFields();
                loadOrders();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Customer ID must be a valid integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteOrder() {
        if (selectedOrderId == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this order?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM restaurant_order WHERE order_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedOrderId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Order deleted successfully!");
            clearFields();
            loadOrders();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadOrders() {
        model.setRowCount(0);
        String sql = "SELECT * FROM restaurant_order";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("order_id"),
                        rs.getInt("customer_id"),
                        rs.getDate("order_date")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading orders: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        selectedOrderId = -1;
        customerIdField.setText("");
        dateSpinner.setValue(new Date());
        table.clearSelection();
    }
}