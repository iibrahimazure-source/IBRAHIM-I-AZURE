package com.leavemanagement.gui;

import com.leavemanagement.exception.EmployeeNotFoundException;
import com.leavemanagement.exception.InsufficientLeaveBalanceException;
import com.leavemanagement.exception.InvalidLeaveDateException;
import com.leavemanagement.model.Employee;
import com.leavemanagement.model.LeaveRequest;
import com.leavemanagement.model.LeaveType;
import com.leavemanagement.service.LeaveManagementService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

/** Screen where an employee submits a new leave request. */
public class ApplyLeavePanel extends JPanel {

    private final LeaveManagementService service;
    private final Runnable onDataChanged;

    private JComboBox<Employee> employeeCombo;
    private JComboBox<LeaveType> leaveTypeCombo;
    private JSpinner startDateSpinner;
    private JSpinner endDateSpinner;
    private JTextArea reasonArea;
    private JLabel balanceLabel;

    public ApplyLeavePanel(LeaveManagementService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(0, 18));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Apply for Leave");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        add(title, BorderLayout.NORTH);

        JPanel card = UITheme.card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        employeeCombo = new JComboBox<>();
        leaveTypeCombo = new JComboBox<>(LeaveType.values());

        Date today = new Date();
        startDateSpinner = new JSpinner(new SpinnerDateModel(today, null, null, Calendar.DAY_OF_MONTH));
        startDateSpinner.setEditor(new JSpinner.DateEditor(startDateSpinner, "yyyy-MM-dd"));
        endDateSpinner = new JSpinner(new SpinnerDateModel(today, null, null, Calendar.DAY_OF_MONTH));
        endDateSpinner.setEditor(new JSpinner.DateEditor(endDateSpinner, "yyyy-MM-dd"));

        reasonArea = new JTextArea(4, 20);
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        reasonArea.setFont(UITheme.FONT_LABEL);
        reasonArea.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        balanceLabel = new JLabel("Select an employee and leave type to see remaining balance.");
        balanceLabel.setFont(UITheme.FONT_BOLD);
        balanceLabel.setForeground(UITheme.PRIMARY);

        employeeCombo.addActionListener(e -> updateBalanceLabel());
        leaveTypeCombo.addActionListener(e -> updateBalanceLabel());

        int row = 0;
        row = addRow(card, gbc, row, "Employee", employeeCombo);
        row = addRow(card, gbc, row, "Leave Type", leaveTypeCombo);
        row = addRow(card, gbc, row, "Start Date", startDateSpinner);
        row = addRow(card, gbc, row, "End Date", endDateSpinner);
        row = addRow(card, gbc, row, "Reason", new JScrollPane(reasonArea));

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        card.add(balanceLabel, gbc);
        row++;

        JButton submitButton = UITheme.primaryButton("Submit Leave Request");
        submitButton.addActionListener(e -> handleSubmit());
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 8, 8, 8);
        card.add(submitButton, gbc);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.BACKGROUND);
        wrapper.add(card, BorderLayout.NORTH);
        add(new JScrollPane(wrapper) {{
            setBorder(null);
            getViewport().setBackground(UITheme.BACKGROUND);
        }}, BorderLayout.CENTER);

        refreshEmployeeCombo();
    }

    private int addRow(JPanel card, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_LABEL);
        card.add(l, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        card.add(field, gbc);
        return row + 1;
    }

    private void updateBalanceLabel() {
        Employee employee = (Employee) employeeCombo.getSelectedItem();
        LeaveType type = (LeaveType) leaveTypeCombo.getSelectedItem();
        if (employee == null || type == null) {
            return;
        }
        double balance = employee.getLeaveBalance(type);
        balanceLabel.setText(String.format("%s has %.0f day(s) of %s remaining.",
                employee.getFullName(), balance, type.getDisplayName()));
    }

    private void handleSubmit() {
        Employee employee = (Employee) employeeCombo.getSelectedItem();
        LeaveType type = (LeaveType) leaveTypeCombo.getSelectedItem();

        if (employee == null) {
            JOptionPane.showMessageDialog(this, "Please register an employee first.",
                    "No Employees", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate startDate = toLocalDate((Date) startDateSpinner.getValue());
        LocalDate endDate = toLocalDate((Date) endDateSpinner.getValue());
        String reason = reasonArea.getText().trim();

        if (reason.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please provide a reason for the leave request.",
                    "Missing Reason", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            LeaveRequest request = service.applyForLeave(employee.getId(), type, startDate, endDate, reason);
            JOptionPane.showMessageDialog(this,
                    "Leave request submitted successfully.\nRequest ID: " + request.getRequestId()
                            + "\nStatus: " + request.getStatus(),
                    "Request Submitted", JOptionPane.INFORMATION_MESSAGE);
            reasonArea.setText("");
            updateBalanceLabel();
            onDataChanged.run();
        } catch (EmployeeNotFoundException | InvalidLeaveDateException | InsufficientLeaveBalanceException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Request Rejected",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public void refreshEmployeeCombo() {
        Employee previouslySelected = (Employee) employeeCombo.getSelectedItem();
        employeeCombo.removeAllItems();
        for (Employee e : service.getAllEmployees()) {
            employeeCombo.addItem(e);
        }
        if (previouslySelected != null) {
            employeeCombo.setSelectedItem(previouslySelected);
        }
        updateBalanceLabel();
    }
}
