package com.leavemanagement.gui;

import com.leavemanagement.exception.EmployeeNotFoundException;
import com.leavemanagement.model.LeaveRequest;
import com.leavemanagement.model.Manager;
import com.leavemanagement.service.LeaveManagementService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Screen where a manager approves or rejects pending leave requests. */
public class ApproveLeavePanel extends JPanel {

    private final LeaveManagementService service;
    private final Runnable onDataChanged;

    private DefaultTableModel tableModel;
    private JTable requestTable;
    private JComboBox<Manager> reviewerCombo;
    private JTextArea commentsArea;

    public ApproveLeavePanel(LeaveManagementService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(0, 18));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Pending Leave Approvals");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        add(title, BorderLayout.NORTH);

        JPanel tableCard = UITheme.card();
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.add(UITheme.sectionTitle("Requests Awaiting Review"), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"Request ID", "Employee", "Leave Type", "Start", "End", "Days", "Reason"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        requestTable = new JTable(tableModel);
        requestTable.setRowHeight(26);
        requestTable.getTableHeader().setFont(UITheme.FONT_BOLD);
        requestTable.setFont(UITheme.FONT_LABEL);
        tableCard.add(new JScrollPane(requestTable), BorderLayout.CENTER);

        JPanel actionCard = UITheme.card();
        actionCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        reviewerCombo = new JComboBox<>();
        commentsArea = new JTextArea(3, 20);
        commentsArea.setLineWrap(true);
        commentsArea.setWrapStyleWord(true);
        commentsArea.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        actionCard.add(UITheme.sectionTitle("Review Decision"), gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        JLabel reviewerLabel = new JLabel("Reviewing Manager");
        reviewerLabel.setFont(UITheme.FONT_LABEL);
        actionCard.add(reviewerLabel, gbc);
        gbc.gridx = 1;
        actionCard.add(reviewerCombo, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel commentsLabel = new JLabel("Comments");
        commentsLabel.setFont(UITheme.FONT_LABEL);
        actionCard.add(commentsLabel, gbc);
        gbc.gridx = 1;
        actionCard.add(new JScrollPane(commentsArea), gbc);

        JButton approveButton = UITheme.primaryButton("Approve Selected");
        JButton rejectButton = UITheme.dangerButton("Reject Selected");
        approveButton.addActionListener(e -> handleDecision(true));
        rejectButton.addActionListener(e -> handleDecision(false));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttonRow.setBackground(UITheme.CARD_BACKGROUND);
        buttonRow.add(approveButton);
        buttonRow.add(rejectButton);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        actionCard.add(buttonRow, gbc);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableCard, actionCard);
        splitPane.setResizeWeight(0.6);
        splitPane.setBorder(null);
        add(splitPane, BorderLayout.CENTER);

        refresh();
    }

    private void handleDecision(boolean approve) {
        int selectedRow = requestTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a leave request to review.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Manager reviewer = (Manager) reviewerCombo.getSelectedItem();
        if (reviewer == null) {
            JOptionPane.showMessageDialog(this,
                    "No manager is registered yet. Please register a manager first.",
                    "No Reviewer", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String requestId = (String) tableModel.getValueAt(selectedRow, 0);
        String comments = commentsArea.getText().trim();

        try {
            if (approve) {
                service.approveLeave(requestId, reviewer.getFullName(), comments);
            } else {
                service.rejectLeave(requestId, reviewer.getFullName(), comments);
            }
            JOptionPane.showMessageDialog(this,
                    "Leave request " + requestId + " has been " + (approve ? "approved." : "rejected."),
                    "Decision Recorded", JOptionPane.INFORMATION_MESSAGE);
            commentsArea.setText("");
            refresh();
            onDataChanged.run();
        } catch (EmployeeNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refresh() {
        tableModel.setRowCount(0);
        List<LeaveRequest> pending = service.getPendingRequests();
        for (LeaveRequest r : pending) {
            tableModel.addRow(new Object[]{
                    r.getRequestId(), r.getEmployee().getFullName(), r.getLeaveType(),
                    r.getStartDate(), r.getEndDate(), r.getNumberOfDays(), r.getReason()
            });
        }

        Manager previouslySelected = (Manager) reviewerCombo.getSelectedItem();
        reviewerCombo.removeAllItems();
        for (Manager m : service.getAllManagers()) {
            reviewerCombo.addItem(m);
        }
        if (previouslySelected != null) {
            reviewerCombo.setSelectedItem(previouslySelected);
        }
    }
}
