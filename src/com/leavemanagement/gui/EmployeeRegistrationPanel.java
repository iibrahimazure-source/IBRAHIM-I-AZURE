package com.leavemanagement.gui;

import com.leavemanagement.exception.DuplicateEmployeeException;
import com.leavemanagement.exception.EmployeeNotFoundException;
import com.leavemanagement.model.Employee;
import com.leavemanagement.service.LeaveManagementService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;

/** Screen for registering new employees/managers and viewing/removing existing ones. */
public class EmployeeRegistrationPanel extends JPanel {

    private final LeaveManagementService service;
    private final Runnable onDataChanged;

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField departmentField;
    private JTextField positionField;
    private JSpinner hireDateSpinner;
    private JCheckBox managerCheckBox;
    private JTextField officeLocationField;

    private DefaultTableModel tableModel;
    private JTable employeeTable;

    public EmployeeRegistrationPanel(LeaveManagementService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(0, 18));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Employee Registration");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        add(title, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildFormCard(), buildTableCard());
        splitPane.setResizeWeight(0.36);
        splitPane.setBorder(null);
        splitPane.setBackground(UITheme.BACKGROUND);
        add(splitPane, BorderLayout.CENTER);

        refreshTable();
    }

    private JPanel buildFormCard() {
        JPanel card = UITheme.card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.gridy = 0;
        card.add(UITheme.sectionTitle("New Employee Details"), gbc);

        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        departmentField = new JTextField();
        positionField = new JTextField();
        officeLocationField = new JTextField();

        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, new Date(), Calendar.DAY_OF_MONTH);
        hireDateSpinner = new JSpinner(dateModel);
        hireDateSpinner.setEditor(new JSpinner.DateEditor(hireDateSpinner, "yyyy-MM-dd"));

        managerCheckBox = new JCheckBox("Register as Manager (able to approve leave)");
        managerCheckBox.setBackground(UITheme.CARD_BACKGROUND);
        managerCheckBox.setFont(UITheme.FONT_LABEL);

        int row = 1;
        row = addFormRow(card, gbc, row, "Full Name", nameField);
        row = addFormRow(card, gbc, row, "Email", emailField);
        row = addFormRow(card, gbc, row, "Phone Number", phoneField);
        row = addFormRow(card, gbc, row, "Department", departmentField);
        row = addFormRow(card, gbc, row, "Position / Title", positionField);
        row = addFormRow(card, gbc, row, "Date of Hire", hireDateSpinner);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        card.add(managerCheckBox, gbc);
        row++;

        row = addFormRow(card, gbc, row, "Office Location (managers)", officeLocationField);

        JButton registerButton = UITheme.primaryButton("Register Employee");
        registerButton.addActionListener(e -> handleRegister());

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 6, 6, 6);
        card.add(registerButton, gbc);

        return card;
    }

    private int addFormRow(JPanel card, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_LABEL);
        card.add(l, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        card.add(field, gbc);
        return row + 1;
    }

    private JPanel buildTableCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 10));
        card.add(UITheme.sectionTitle("Registered Employees"), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Name", "Role", "Department", "Position", "Date Hired"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        employeeTable = new JTable(tableModel);
        employeeTable.setRowHeight(26);
        employeeTable.getTableHeader().setFont(UITheme.FONT_BOLD);
        employeeTable.setFont(UITheme.FONT_LABEL);

        JButton removeButton = UITheme.dangerButton("Remove Selected Employee");
        removeButton.addActionListener(e -> handleRemove());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(UITheme.CARD_BACKGROUND);
        bottom.add(removeButton);

        card.add(new JScrollPane(employeeTable), BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void handleRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String department = departmentField.getText().trim();
        String position = positionField.getText().trim();
        boolean isManager = managerCheckBox.isSelected();
        String officeLocation = officeLocationField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || department.isEmpty() || position.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in Full Name, Email, Department, and Position.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address.",
                    "Invalid Email", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Date selectedDate = (Date) hireDateSpinner.getValue();
        LocalDate hireDate = selectedDate.toInstant()
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();

        try {
            Employee employee = service.registerEmployee(name, email, phone, department, position,
                    hireDate, isManager, officeLocation.isEmpty() ? null : officeLocation);
            JOptionPane.showMessageDialog(this,
                    "Employee registered successfully with ID: " + employee.getId(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
            onDataChanged.run();
        } catch (DuplicateEmployeeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRemove() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an employee to remove.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to remove employee " + id + "?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.removeEmployee(id);
            refreshTable();
            onDataChanged.run();
        } catch (EmployeeNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        departmentField.setText("");
        positionField.setText("");
        officeLocationField.setText("");
        managerCheckBox.setSelected(false);
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        for (Employee e : service.getAllEmployees()) {
            tableModel.addRow(new Object[]{
                    e.getId(), e.getFullName(), e.getRole(), e.getDepartment(),
                    e.getPosition(), e.getDateOfHire()
            });
        }
    }
}
