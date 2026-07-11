package com.leavemanagement.gui;

import com.leavemanagement.service.LeaveManagementService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Application shell: a left-hand navigation sidebar plus a CardLayout
 * content area holding each functional screen. This is the top-level
 * JFrame that wires the GUI to the service layer (event-driven
 * programming: every navigation button and in-panel action triggers a
 * listener that updates shared application state).
 */
public class MainFrame extends JFrame {

    private final LeaveManagementService service = new LeaveManagementService();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private DashboardPanel dashboardPanel;
    private EmployeeRegistrationPanel registrationPanel;
    private ApplyLeavePanel applyLeavePanel;
    private ApproveLeavePanel approveLeavePanel;
    private LeaveHistoryPanel historyPanel;
    private ReportsPanel reportsPanel;

    public MainFrame() {
        super("Employee Leave Management System - NHIA Volta Region Edition");
        service.loadSampleData();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 680));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildContentArea(), BorderLayout.CENTER);

        cardLayout.show(contentPanel, "dashboard");
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.PRIMARY_DARK);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(new EmptyBorder(20, 16, 20, 16));

        JLabel brand = new JLabel("<html><b>Leave</b>Manager</html>");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 20));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("Employee Leave Management");
        tagline.setFont(UITheme.FONT_SUBTITLE);
        tagline.setForeground(new Color(210, 225, 222));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(brand);
        sidebar.add(tagline);
        sidebar.add(Box.createVerticalStrut(30));

        sidebar.add(navButton("Dashboard", "dashboard"));
        sidebar.add(navButton("Register Employee", "registration"));
        sidebar.add(navButton("Apply for Leave", "apply"));
        sidebar.add(navButton("Approve Leave", "approve"));
        sidebar.add(navButton("Leave History", "history"));
        sidebar.add(navButton("Reports", "reports"));

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("<html>NHIA Volta Regional<br>Office Edition</html>");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setForeground(new Color(180, 200, 197));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(footer);

        return sidebar;
    }

    private JButton navButton(String label, String cardName) {
        JButton button = new JButton(label);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(UITheme.FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setBackground(UITheme.PRIMARY_DARK);
        button.setBorder(new EmptyBorder(10, 10, 10, 10));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> navigateTo(cardName));
        button.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        sidebarButtonHover(button);
        return button;
    }

    private void sidebarButtonHover(JButton button) {
        Color base = UITheme.PRIMARY_DARK;
        Color hover = UITheme.PRIMARY;
        button.addChangeListener(e -> {
            if (button.getModel().isRollover()) {
                button.setBackground(hover);
            } else {
                button.setBackground(base);
            }
        });
    }

    private void navigateTo(String cardName) {
        refreshAllPanels();
        cardLayout.show(contentPanel, cardName);
    }

    private JPanel buildContentArea() {
        dashboardPanel = new DashboardPanel(service);
        registrationPanel = new EmployeeRegistrationPanel(service, this::refreshAllPanels);
        applyLeavePanel = new ApplyLeavePanel(service, this::refreshAllPanels);
        approveLeavePanel = new ApproveLeavePanel(service, this::refreshAllPanels);
        historyPanel = new LeaveHistoryPanel(service);
        reportsPanel = new ReportsPanel(service);

        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(registrationPanel, "registration");
        contentPanel.add(applyLeavePanel, "apply");
        contentPanel.add(approveLeavePanel, "approve");
        contentPanel.add(historyPanel, "history");
        contentPanel.add(reportsPanel, "reports");

        return contentPanel;
    }

    private void refreshAllPanels() {
        dashboardPanel.refresh();
        registrationPanel.refreshTable();
        applyLeavePanel.refreshEmployeeCombo();
        approveLeavePanel.refresh();
        historyPanel.refresh();
        reportsPanel.refresh();
    }
}
