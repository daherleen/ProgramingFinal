/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package customerinformation.system;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// =======================
// 1) Person (Encapsulation)
// =======================
class Person {
    private int id;
    private String fullName;

    public Person(int id, String fullName) {
        setId(id);
        setFullName(fullName);
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id <= 0) throw new IllegalArgumentException("ID must be > 0");
        this.id = id;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty())
            throw new IllegalArgumentException("Name cannot be empty");
        this.fullName = fullName.trim();
    }
}

// =======================
// 2) Employee extends Person (Inheritance)
// =======================
class Employee_Class extends Person {
    private String jobTitle;

    public Employee_Class(int employeeId, String employeeName, String jobTitle) {
        super(employeeId, employeeName);
        setJobTitle(jobTitle);
    }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) {
        if (jobTitle == null || jobTitle.trim().isEmpty())
            throw new IllegalArgumentException("Job title cannot be empty");
        this.jobTitle = jobTitle.trim();
    }

    @Override
    public String toString() {
        return getId() + " - " + getFullName() + " (" + jobTitle + ")";
    }
}

// =======================
// 3) Customer extends Person (Inheritance)
// =======================
class Customer_Info_Class extends Person {
    private String phone;
    private String email;
    private String address;
    private String subscriptionType;
    private Employee_Class handledBy;

    public Customer_Info_Class(int customerId, String fullName, String phone, String email, String address,
                               String subscriptionType, Employee_Class handledBy) {
        super(customerId, fullName);
        setPhone(phone);
        setEmail(email);
        setAddress(address);
        setSubscriptionType(subscriptionType);
        setHandledBy(handledBy);
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) {
        if (phone == null || phone.trim().isEmpty())
            throw new IllegalArgumentException("Phone cannot be empty");
        this.phone = phone.trim();
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (email == null || !email.contains("@"))
            throw new IllegalArgumentException("Email must contain @");
        this.email = email.trim();
    }

    public String getAddress() { return address; }
    public void setAddress(String address) {
        if (address == null || address.trim().isEmpty())
            throw new IllegalArgumentException("Address cannot be empty");
        this.address = address.trim();
    }

    public String getSubscriptionType() { return subscriptionType; }
    public void setSubscriptionType(String subscriptionType) {
        if (subscriptionType == null || subscriptionType.trim().isEmpty())
            throw new IllegalArgumentException("Subscription type cannot be empty");
        this.subscriptionType = subscriptionType.trim();
    }

    public Employee_Class getHandledBy() { return handledBy; }
    public void setHandledBy(Employee_Class handledBy) {
        if (handledBy == null) throw new IllegalArgumentException("Employee cannot be null");
        this.handledBy = handledBy;
    }
}

// =======================
// 4) DataStore (Binary Search for Customers)
// =======================
class DataStore {
    private final List<String> types = new ArrayList<>();
    private final List<Employee_Class> employees = new ArrayList<>();

    // IMPORTANT: customers list is ALWAYS sorted by Customer ID
    private final List<Customer_Info_Class> customers = new ArrayList<>();

    // ---- Types ----
    public void addType(String t) {
        if (t == null || t.trim().isEmpty()) throw new IllegalArgumentException("Type cannot be empty");
        types.add(t.trim());
    }
    public List<String> getTypes() { return types; }

    // ---- Employees ----
    public void addEmployee(Employee_Class e) {
        if (searchEmployee(e.getId()) != null) throw new IllegalArgumentException("Employee ID already exists");
        employees.add(e);
    }
    public Employee_Class searchEmployee(int id) {
        for (Employee_Class e : employees) if (e.getId() == id) return e;
        return null;
    }
    public List<Employee_Class> getEmployees() { return employees; }

    // =========================
    // Binary Search (Customers)
    // =========================
    private int binarySearchCustomerIndex(int id) {
        int low = 0;
        int high = customers.size() - 1;

        while (low <= high) {
            int mid = (low + high) / 2;
            int midId = customers.get(mid).getId();

            if (midId == id) return mid;
            if (midId < id) low = mid + 1;
            else high = mid - 1;
        }
        return -1;
    }

    // Find insertion position to keep list sorted
    private int findInsertionIndex(int id) {
        int low = 0;
        int high = customers.size();

        while (low < high) {
            int mid = (low + high) / 2;
            int midId = customers.get(mid).getId();

            if (midId < id) low = mid + 1;
            else high = mid;
        }
        return low;
    }

    // ---- Customers ----
    public void addCustomer(Customer_Info_Class c) {
        if (c == null) throw new IllegalArgumentException("Customer cannot be null");

        // if already exists -> reject
        if (binarySearchCustomerIndex(c.getId()) != -1)
            throw new IllegalArgumentException("Customer ID already exists");

        // Insert in sorted position
        int pos = findInsertionIndex(c.getId());
        customers.add(pos, c);
    }

    // Binary Search Customer by ID
    public Customer_Info_Class searchCustomer(int id) {
        int idx = binarySearchCustomerIndex(id);
        return (idx == -1) ? null : customers.get(idx);
    }

    public boolean deleteCustomer(int id) {
        int idx = binarySearchCustomerIndex(id);
        if (idx == -1) return false;
        customers.remove(idx);
        return true;
    }

    // Update ONLY phone/email/address/type/employee (name not editable)
    public boolean updateCustomer(int id, String phone, String email, String address,
                                  String type, Employee_Class emp) {

        int idx = binarySearchCustomerIndex(id);
        if (idx == -1) return false;

        Customer_Info_Class c = customers.get(idx);

        if (phone != null && !phone.trim().isEmpty()) c.setPhone(phone);
        if (email != null && !email.trim().isEmpty()) c.setEmail(email);
        if (address != null && !address.trim().isEmpty()) c.setAddress(address);
        if (type != null && !type.trim().isEmpty()) c.setSubscriptionType(type);
        if (emp != null) c.setHandledBy(emp);

        // list remains sorted because ID never changes
        return true;
    }

    public List<Customer_Info_Class> getCustomers() { return customers; }
}

// =======================
// 5) GUI + Event Handlers
// =======================
public class CIMS_GUI_App extends JFrame {

    private final DataStore store = new DataStore();

    private final JTextField tfCustomerId = new JTextField(10);
    private final JTextField tfCustomerName = new JTextField(15);
    private final JTextField tfPhone = new JTextField(12);
    private final JTextField tfEmail = new JTextField(15);
    private final JTextField tfAddress = new JTextField(15);

    private final JComboBox<String> cbTypes = new JComboBox<>();
    private final JComboBox<Employee_Class> cbEmployees = new JComboBox<>();

    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel lblStatus = new JLabel("Ready.");

    public CIMS_GUI_App() {
        super("CIMS - Customer Profile Management (Table View)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        seedData();

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Customer Form"));
        Dimension labelSize = new Dimension(160, tfCustomerId.getPreferredSize().height);

        addRow(form, "Customer ID:", tfCustomerId, labelSize);
        addRow(form, "Full Name:", tfCustomerName, labelSize);
        addRow(form, "Phone Number:", tfPhone, labelSize);
        addRow(form, "Email Address:", tfEmail, labelSize);
        addRow(form, "Customer Address:", tfAddress, labelSize);
        addRow(form, "Subscription Type:", cbTypes, labelSize);
        addRow(form, "Handled By (Employee):", cbEmployees, labelSize);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        buttons.setBorder(BorderFactory.createTitledBorder("Actions"));

        JButton btnAdd = new JButton("Add Customer");
        JButton btnUpdate = new JButton("Update Customer");
        JButton btnDelete = new JButton("Delete Customer");
        JButton btnSearch = new JButton("Search Customer");
        JButton btnViewAll = new JButton("View All");

        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnSearch);
        buttons.add(btnViewAll);

        String[] cols = {
                "Customer ID", "Full Name", "Phone Number", "Email Address",
                "Customer Address", "Subscription Type", "Handled By"
        };

        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        setColumnWidths();

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Results Table"));

        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        statusPanel.add(lblStatus, BorderLayout.WEST);

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        setLayout(new BorderLayout(10, 10));
        add(top, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);

        // Events
        btnAdd.addActionListener(e -> onAdd());
        btnUpdate.addActionListener(e -> onUpdate());
        btnDelete.addActionListener(e -> onDelete());
        btnSearch.addActionListener(e -> onSearch());   // uses Binary Search now
        btnViewAll.addActionListener(e -> onViewAll());

        setMinimumSize(new Dimension(980, 650));
        setSize(1050, 720);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ---------- Helpers ----------
    private void addRow(JPanel panel, String label, JComponent field, Dimension labelSize) {
        JLabel l = new JLabel(label);
        l.setPreferredSize(labelSize);
        panel.add(l);
        panel.add(field);
    }

    private void setColumnWidths() {
        TableColumnModel cm = table.getColumnModel();
        int[] widths = {110, 220, 160, 260, 260, 170, 220};
        for (int i = 0; i < widths.length; i++) cm.getColumn(i).setPreferredWidth(widths[i]);
    }

    private void clearTable() { model.setRowCount(0); }

    private void loadAllCustomersToTable() {
        clearTable();
        for (Customer_Info_Class c : store.getCustomers()) model.addRow(toRow(c));
    }

    private void loadSingleCustomerToTable(Customer_Info_Class c) {
        clearTable();
        model.addRow(toRow(c));
    }

    private Object[] toRow(Customer_Info_Class c) {
        return new Object[]{
                c.getId(),
                c.getFullName(),
                c.getPhone(),
                c.getEmail(),
                c.getAddress(),
                c.getSubscriptionType(),
                c.getHandledBy().getFullName()
        };
    }

    private void clearInputs() {
        tfCustomerId.setText("");
        tfCustomerName.setText("");
        tfPhone.setText("");
        tfEmail.setText("");
        tfAddress.setText("");
        tfCustomerId.requestFocus();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ---------- Seed ----------
    private void seedData() {
        // Types
        store.addType("Prepaid");
        store.addType("Postpaid");

        // Employees
        store.addEmployee(new Employee_Class(101, "Ahmad Saleh", "Customer Service"));
        store.addEmployee(new Employee_Class(102, "Sara Ali", "Sales"));
        store.addEmployee(new Employee_Class(103, "Meera", "Customer Service"));

        // Fill combo boxes
        for (String t : store.getTypes()) cbTypes.addItem(t);
        for (Employee_Class e : store.getEmployees()) cbEmployees.addItem(e);
    }

    // ---------- Events ----------
    private void onAdd() {
        try {
            int id = Integer.parseInt(tfCustomerId.getText().trim());
            String name = tfCustomerName.getText().trim();
            String phone = tfPhone.getText().trim();
            String email = tfEmail.getText().trim();
            String address = tfAddress.getText().trim();

            String type = (String) cbTypes.getSelectedItem();
            Employee_Class emp = (Employee_Class) cbEmployees.getSelectedItem();

            store.addCustomer(new Customer_Info_Class(id, name, phone, email, address, type, emp));

            lblStatus.setText("✅ Added Customer ID = " + id);
            clearInputs();
            loadAllCustomersToTable();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void onUpdate() {
        try {
            int id = Integer.parseInt(tfCustomerId.getText().trim());
            String type = (String) cbTypes.getSelectedItem();
            Employee_Class emp = (Employee_Class) cbEmployees.getSelectedItem();

            boolean ok = store.updateCustomer(id, tfPhone.getText(), tfEmail.getText(), tfAddress.getText(), type, emp);

            lblStatus.setText(ok ? "✅ Updated Customer ID = " + id : "❌ Customer not found: " + id);
            if (ok) loadAllCustomersToTable();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void onDelete() {
        try {
            int id = Integer.parseInt(tfCustomerId.getText().trim());
            boolean ok = store.deleteCustomer(id);

            lblStatus.setText(ok ? "✅ Deleted Customer ID = " + id : "❌ Customer not found: " + id);
            if (ok) loadAllCustomersToTable();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    // ✅ Binary Search happens inside store.searchCustomer(id)
    private void onSearch() {
        try {
            int id = Integer.parseInt(tfCustomerId.getText().trim());
            Customer_Info_Class c = store.searchCustomer(id);

            if (c != null) {
                loadSingleCustomerToTable(c);
                lblStatus.setText("🔎 Found Customer ID = " + id + " (Binary Search)");
            } else {
                clearTable();
                lblStatus.setText("❌ Customer not found: " + id + " (Binary Search)");
            }
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void onViewAll() {
        loadAllCustomersToTable();
        lblStatus.setText("📋 Showing all customers (" + store.getCustomers().size() + ")");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CIMS_GUI_App::new);
    }
}
