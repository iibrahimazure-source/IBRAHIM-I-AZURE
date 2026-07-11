package com.leavemanagement.gui;

import com.leavemanagement.model.LeaveStatus;
import com.leavemanagement.service.LeaveManagementService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Landing screen showing at-a-glance statistics. */
public class DashboardPanel extends JPanel {

    private final LeaveManagementService service;
    private JLabel employeeCountValue;
    private JLabel pendingValue;
    private JLabel approvedValue;
    private JLabel rejectedValue;

    public DashboardPanel(LeaveManagementService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 20));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);

        JLabel subtitle = new JLabel("Employee Leave Management System - Volta Corp");
        subtitle.setFont(UITheme.FONT_SUBTITLE);
        subtitle.setForeground(UITheme.TEXT_MUTED);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(UITheme.BACKGROUND);
        header.add(title);
        header.add(subtitle);

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 18, 0));
        statsRow.setBackground(UITheme.BACKGROUND);

        employeeCountValue = new JLabel("0");
        pendingValue = new JLabel("0");
        approvedValue = new JLabel("0");
        rejectedValue = new JLabel("0");

        statsRow.add(buildStatCard("Total Employees", employeeCountValue, UITheme.PRIMARY));
        statsRow.add(buildStatCard("Pending Requests", pendingValue, UITheme.ACCENT));
        statsRow.add(buildStatCard("Approved Requests", approvedValue, UITheme.SUCCESS));
        statsRow.add(buildStatCard("Rejected Requests", rejectedValue, UITheme.DANGER));

        JTextArea helpText = new JTextArea(
                "Use the navigation menu on the left to register employees, apply for leave, "
                + "review pending approvals, browse leave history, and view summary reports. "
                + "All leave balances update automatically as requests are submitted, approved, "
                + "or rejected.");
        helpText.setWrapStyleWord(true);
        helpText.setLineWrap(true);
        helpText.setEditable(false);
        helpText.setFocusable(false);
        helpText.setFont(UITheme.FONT_LABEL);
        helpText.setForeground(UITheme.TEXT_MUTED);
        helpText.setBackground(UITheme.CARD_BACKGROUND);
        helpText.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel helpCard = UITheme.card();
        helpCard.setLayout(new BorderLayout());
        helpCard.add(helpText, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setBackground(UITheme.BACKGROUND);
        center.add(statsRow, BorderLayout.NORTH);
        center.add(helpCard, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        refresh();
    }

    private JPanel buildStatCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 6));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(10, 4));

        valueLabel.setFont(UITheme.FONT_STAT);
        valueLabel.setForeground(UITheme.TEXT_DARK);

        JLabel caption = new JLabel(label);
        caption.setFont(UITheme.FONT_LABEL);
        caption.setForeground(UITheme.TEXT_MUTED);

        JPanel textPanel = new JPanel();
        textPanel.setBackground(UITheme.CARD_BACKGROUND);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(valueLabel);
        textPanel.add(caption);

        card.add(accentBar, BorderLayout.NORTH);
        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    public void refresh() {
        employeeCountValue.setText(String.valueOf(service.getAllEmployees().size()));
        pendingValue.setText(String.valueOf(service.countByStatus(LeaveStatus.PENDING)));
        approvedValue.setText(String.valueOf(service.countByStatus(LeaveStatus.APPROVED)));
        rejectedValue.setText(String.valueOf(service.countByStatus(LeaveStatus.REJECTED)));
    }
}
