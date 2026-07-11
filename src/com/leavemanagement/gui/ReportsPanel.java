package com.leavemanagement.gui;

import com.leavemanagement.model.Employee;
import com.leavemanagement.model.LeaveStatus;
import com.leavemanagement.model.LeaveType;
import com.leavemanagement.service.LeaveManagementService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Summary reports screen: request status breakdown and per-employee leave balances. */
public class ReportsPanel extends JPanel {

    private final LeaveManagementService service;
    private JPanel balancesContainer;
    private JLabel summaryLabel;

    public ReportsPanel(LeaveManagementService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 18));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Reports & Leave Balances");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        add(title, BorderLayout.NORTH);

        JPanel summaryCard = UITheme.card();
        summaryCard.setLayout(new BorderLayout());
        summaryLabel = new JLabel();
        summaryLabel.setFont(UITheme.FONT_LABEL);
        summaryCard.add(summaryLabel, BorderLayout.CENTER);

        balancesContainer = new JPanel();
        balancesContainer.setLayout(new BoxLayout(balancesContainer, BoxLayout.Y_AXIS));
        balancesContainer.setBackground(UITheme.BACKGROUND);

        JPanel balancesCard = UITheme.card();
        balancesCard.setLayout(new BorderLayout(0, 10));
        balancesCard.add(UITheme.sectionTitle("Employee Leave Balances"), BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(balancesContainer);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(UITheme.BACKGROUND);
        balancesCard.add(scrollPane, BorderLayout.CENTER);

        JButton refreshButton = UITheme.secondaryButton("Refresh Reports");
        refreshButton.addActionListener(e -> refresh());

        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setBackground(UITheme.BACKGROUND);
        center.add(summaryCard, BorderLayout.NORTH);
        center.add(balancesCard, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(UITheme.BACKGROUND);
        bottom.add(refreshButton);
        center.add(bottom, BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        int total = service.getAllRequests().size();
        int pending = service.countByStatus(LeaveStatus.PENDING);
        int approved = service.countByStatus(LeaveStatus.APPROVED);
        int rejected = service.countByStatus(LeaveStatus.REJECTED);

        summaryLabel.setText(String.format(
                "<html>Total leave requests submitted: <b>%d</b><br>"
                        + "Pending: <b>%d</b> &nbsp;|&nbsp; Approved: <b>%d</b> &nbsp;|&nbsp; Rejected: <b>%d</b></html>",
                total, pending, approved, rejected));

        balancesContainer.removeAll();
        for (Employee employee : service.getAllEmployees()) {
            balancesContainer.add(buildEmployeeBalanceRow(employee));
            balancesContainer.add(Box.createVerticalStrut(10));
        }
        balancesContainer.revalidate();
        balancesContainer.repaint();
    }

    private JPanel buildEmployeeBalanceRow(Employee employee) {
        JPanel row = new JPanel(new BorderLayout(12, 4));
        row.setBackground(UITheme.CARD_BACKGROUND);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(10, 12, 10, 12)));

        JLabel nameLabel = new JLabel(employee.getFullName() + " (" + employee.getRole() + ")");
        nameLabel.setFont(UITheme.FONT_BOLD);
        row.add(nameLabel, BorderLayout.NORTH);

        JPanel barsPanel = new JPanel(new GridLayout(LeaveType.values().length, 1, 0, 4));
        barsPanel.setBackground(UITheme.CARD_BACKGROUND);
        for (LeaveType type : LeaveType.values()) {
            if (type == LeaveType.UNPAID) {
                continue;
            }
            double remaining = employee.getLeaveBalance(type);
            int max = Math.max(type.getDefaultEntitlementDays(), 1);
            JProgressBar bar = new JProgressBar(0, max);
            bar.setValue((int) Math.max(0, Math.min(max, remaining)));
            bar.setStringPainted(true);
            bar.setString(type.getDisplayName() + ": " + (int) remaining + "/" + max + " days");
            bar.setForeground(UITheme.PRIMARY);
            barsPanel.add(bar);
        }
        row.add(barsPanel, BorderLayout.CENTER);
        return row;
    }
}
