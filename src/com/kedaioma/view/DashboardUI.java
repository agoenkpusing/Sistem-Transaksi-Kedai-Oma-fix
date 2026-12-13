package com.kedaioma.view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;

/**
 * Komponen tampilan bersama untuk Dashboard Kedai Oma.
 * Semua data tabel sengaja kosong; hubungkan ke database project.
 */
class DashboardUI {
    // Nama tetap sama agar file lain tidak error, warnanya disamakan dengan transaksi
    static final Color BROWN_DARK = new Color(92, 64, 51);
    static final Color BROWN = new Color(245, 158, 11); // warna tombol utama (oranye)
    static final Color CREAM = new Color(246, 246, 248);
    static final Color PEACH = new Color(236, 237, 241);
    static final Color WHITE = Color.WHITE;
    static final Color TEXT = new Color(24, 26, 32);
    private static final Color ABU = new Color(110, 114, 124);

    private static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    private static void isiBulat(Graphics g, Component c, Color warna) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(warna);
        g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 18, 18);
        g2.dispose();
    }

    static JButton button(String text, boolean primary) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Color c = getBackground();
                if (getModel().isRollover())
                    c = new Color(c.getRed() * 93 / 100, c.getGreen() * 93 / 100, c.getBlue() * 93 / 100);
                isiBulat(g, this, c);
                super.paintComponent(g);
            }
        };
        b.setUI(new BasicButtonUI());
        b.setFont(font(Font.BOLD, 13));
        b.setForeground(TEXT);
        b.setBackground(primary ? BROWN : WHITE);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static JLabel label(String text, int style, int size, Color warna) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(warna);
        return l;
    }

    static JLabel heading(String text) {
        return label(text, Font.BOLD, 24, TEXT);
    }

    static JPanel card(String title, String value, String note) {
        JPanel p = new JPanel(new GridLayout(3, 1, 0, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                isiBulat(g, this, WHITE);
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(18, 20, 18, 20));
        p.add(label(title, Font.PLAIN, 13, ABU));
        p.add(label(value, Font.BOLD, 26, BROWN_DARK));
        p.add(label(note, Font.PLAIN, 12, ABU));
        return p;
    }

    static JTable table(String... columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable t = new JTable(model);
        t.setRowHeight(38);
        t.setFont(font(Font.PLAIN, 13));
        t.setForeground(TEXT);
        t.setSelectionBackground(new Color(255, 240, 210));
        t.setSelectionForeground(TEXT);
        t.setShowVerticalLines(false);
        t.setGridColor(PEACH);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setFont(font(Font.BOLD, 13));
        t.getTableHeader().setBackground(WHITE);
        t.getTableHeader().setForeground(ABU);
        t.getTableHeader().setPreferredSize(new Dimension(0, 38));
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    static JPanel pageHeader(String title, String description, JComponent actions) {
        JPanel p = new JPanel(new BorderLayout(10, 12));
        p.setOpaque(false);
        JPanel labels = new JPanel(new GridLayout(2, 1, 0, 2));
        labels.setOpaque(false);
        labels.add(heading(title));
        labels.add(label(description, Font.PLAIN, 13, ABU));
        p.add(labels, BorderLayout.WEST);
        if (actions != null)
            p.add(actions, BorderLayout.EAST);
        return p;
    }

    static JPanel contentPanel() {
        JPanel p = new JPanel(new BorderLayout(16, 16));
        p.setBackground(CREAM);
        p.setBorder(new EmptyBorder(24, 26, 24, 26));
        return p;
    }

    static void info(Component parent, String feature) {
        JOptionPane.showMessageDialog(parent,
                "Halaman " + feature + " sudah disiapkan.\n"
                        + "Hubungkan tombol ini dengan query dan proses database project.",
                "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }
}