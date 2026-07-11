package com.leavemanagement.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Shared colour palette and fonts so every screen looks consistent. */
public final class UITheme {

    public static final Color PRIMARY = new Color(21, 101, 92);
    public static final Color PRIMARY_DARK = new Color(14, 74, 68);
    public static final Color ACCENT = new Color(230, 168, 47);
    public static final Color BACKGROUND = new Color(244, 246, 245);
    public static final Color CARD_BACKGROUND = Color.WHITE;
    public static final Color TEXT_DARK = new Color(38, 45, 44);
    public static final Color TEXT_MUTED = new Color(105, 115, 113);
    public static final Color SUCCESS = new Color(46, 139, 87);
    public static final Color DANGER = new Color(178, 34, 52);
    public static final Color BORDER = new Color(222, 227, 226);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_STAT = new Font("Segoe UI", Font.BOLD, 28);

    private UITheme() {
    }

    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, PRIMARY, Color.WHITE);
        return button;
    }

    public static JButton dangerButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, DANGER, Color.WHITE);
        return button;
    }

    public static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, UITheme.BACKGROUND, TEXT_DARK);
        button.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        return button;
    }

    private static void styleButton(JButton button, Color background, Color foreground) {
        button.setFont(FONT_BUTTON);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 18, 10, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
    }

    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(18, 18, 18, 18)));
        return panel;
    }

    public static JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_HEADING);
        label.setForeground(TEXT_DARK);
        return label;
    }
}
