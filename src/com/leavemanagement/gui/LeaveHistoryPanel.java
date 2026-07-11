package com.leavemanagement.gui;

import com.leavemanagement.model.Employee;
import com.leavemanagement.model.LeaveRequest;
import com.leavemanagement.model.LeaveStatus;
import com.leavemanagement.service.LeaveManagementService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Screen for browsing the full leave request history, filterable by employee and status. */
public class LeaveHistoryPanel extends JPanel {

    private final LeaveManagementService service;

    private JComboBox<String> employeeFilterCombo;
    private JComboBox<String> statusFilterCombo;
    private DefaultTableModel tableModel;
    private JTable historyTable;

    public LeaveHistoryPanel(LeaveManagementService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 18));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Leave History");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        add(title, BorderLayout.NORTH);

        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filterRow.setBackground(UITheme.CARD_BACKGROUND);

        employeeFilterCombo = new JComboBox<>();
        statusFilterCombo = new JComboBox<>();
        statusFilterCombo.addItem("ALL");
        for (LeaveStatus status : LeaveStatus.values()) {
            statusFilterCombo.addItem(status.name());
        }

        JButton filterButton = UITheme.secondaryButton("Apply Filter");
        filterButton.addActionListener(e -> refresh());

        filterRow.add(new JLabel("Employee:"));
        filterRow.add(employeeFilterCombo);
        filterRow.add(new JLabel("Status:"));
        filterRow.add(statusFilterCombo);
        filterRow.add(filterButton);

        tableModel = new DefaultTableModel(new Object[]{
                "Request ID", "Employee", "Leave Type", "Start", "End", "Days",
                "Status", "Reviewed By", "Comments"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        historyTable = new JTable(tableModel);
        historyTable.setRowHeight(26);
        historyTable.getTableHeader().setFont(UITheme.FONT_BOLD);
        historyTable.setFont(UITheme.FONT_LABEL);

        card.add(filterRow, BorderLayout.NORTH);
        card.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        String previousEmployee = (String) employeeFilterCombo.getSelectedItem();
        employeeFilterCombo.removeAllItems();
        employeeFilterCombo.addItem("ALL");
        for (Employee e : service.getAllEmployees()) {
            employeeFilterCombo.addItem(e.getId() + " - " + e.getFullName());
        }
        if (previousEmployee != null) {
            employeeFilterCombo.setSelectedItem(previousEmployee);
        }

        String employeeFilter = (String) employeeFilterCombo.getSelectedItem();
        String statusFilter = (String) statusFilterCombo.getSelectedItem();

        tableModel.setRowCount(0);
        List<LeaveRequest> all = service.getAllRequests();
        for (LeaveRequest r : all) {
            boolean employeeMatches = employeeFilter == null || employeeFilter.equals("ALL")
                    || employeeFilter.startsWith(r.getEmployee().getId());
            boolean statusMatches = statusFilter == null || statusFilter.equals("ALL")
                    || statusFilter.equals(r.getStatus().name());
            if (employeeMatches && statusMatches) {
                tableModel.addRow(new Object[]{
                        r.getRequestId(), r.getEmployee().getFullName(), r.getLeaveType(),
                        r.getStartDate(), r.getEndDate(), r.getNumberOfDays(),
                        r.getStatus(), r.getReviewedBy(), r.getReviewerComments()
                });
            }
        }
    }
}
