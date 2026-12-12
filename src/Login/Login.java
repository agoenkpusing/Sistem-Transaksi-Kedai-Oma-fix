package Login;

import Database.DBConnection;
import form.DashboardAdmin;
import form.DashboardOwner;
import form.FormTransaksiKedai;

import java.awt.*;
import java.awt.geom.Path2D;
import java.sql.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;

public class Login extends JFrame {

    // Warna sama dengan halaman transaksi
    private static final Color COKELAT = new Color(92, 64, 51);
    private static final Color ORANYE = new Color(245, 158, 11);
    private static final Color ORANYE_GELAP = new Color(217, 134, 6);
    private static final Color BG = new Color(246, 246, 248);
    private static final Color CHIP = new Color(236, 237, 241);
    private static final Color ABU = new Color(110, 114, 124);
    private static final Color TEKS = new Color(24, 26, 32);

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private boolean passwordTerlihat = false;

    public Login() {
        setTitle("Sistem Transaksi Kedai Oma");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Kartu di tengah layar, tidak ikut melar saat jendela dimaksimalkan
        Kotak kartu = new Kotak(new GridLayout(1, 2), Color.WHITE, 28);
        kartu.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        kartu.setPreferredSize(new Dimension(820, 500));
        kartu.add(panelMerek());
        kartu.add(panelForm());

        JPanel latar = new JPanel(new GridBagLayout());
        latar.setBackground(BG);
        latar.add(kartu);
        setContentPane(latar);
    }

    private JPanel panelMerek() {
        Kotak panel = new Kotak(new BorderLayout(), COKELAT, 22);
        panel.setBorder(BorderFactory.createEmptyBorder(36, 36, 28, 30));

        JComponent logo = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = halus(g);
                g2.setColor(ORANYE);
                g2.fillOval(0, 0, 54, 54);
                g2.setColor(TEKS);
                g2.setFont(font(Font.BOLD, 19));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("KO", (54 - fm.stringWidth("KO")) / 2, (54 + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        logo.setPreferredSize(new Dimension(54, 54));

        JPanel teks = new JPanel(new GridLayout(2, 1, 0, 8));
        teks.setOpaque(false);
        teks.add(label("<html>Sistem Transaksi<br>Kedai Oma</html>", Font.BOLD, 30, Color.WHITE));
        teks.add(label("<html>Kelola transaksi penjualan dengan mudah,<br>"
                + "cepat, dan teratur dalam satu aplikasi.</html>", Font.PLAIN, 14, new Color(235, 222, 212)));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(logo, BorderLayout.WEST);

        panel.add(atas, BorderLayout.NORTH);
        panel.add(teks, BorderLayout.CENTER);
        panel.add(label("© 2026 Kedai Oma", Font.PLAIN, 12, new Color(205, 185, 172)), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel panelForm() {
        txtUsername = new JTextField();
        txtPassword = new JPasswordField();
        txtPassword.setEchoChar('•');
        for (JTextField t : new JTextField[] { txtUsername, txtPassword }) {
            t.setFont(font(Font.PLAIN, 15));
            t.setForeground(TEKS);
            t.setOpaque(false);
            t.setBorder(null);
        }

        JButton mata = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = halus(g);
                g2.setColor(ABU);
                g2.setStroke(new BasicStroke(1.7f));
                int cx = getWidth() / 2, cy = getHeight() / 2;
                Path2D eye = new Path2D.Double();
                eye.moveTo(cx - 11, cy);
                eye.quadTo(cx, cy - 10, cx + 11, cy);
                eye.quadTo(cx, cy + 10, cx - 11, cy);
                g2.draw(eye);
                g2.drawOval(cx - 3, cy - 3, 6, 6);
                if (passwordTerlihat)
                    g2.drawLine(cx - 11, cy + 9, cx + 11, cy - 9);
                g2.dispose();
            }
        };
        mata.setPreferredSize(new Dimension(34, 30));
        mata.setBorderPainted(false);
        mata.setContentAreaFilled(false);
        mata.setFocusPainted(false);
        mata.setCursor(new Cursor(Cursor.HAND_CURSOR));
        mata.setToolTipText("Tampilkan/sembunyikan password");
        mata.addActionListener(e -> {
            passwordTerlihat = !passwordTerlihat;
            txtPassword.setEchoChar(passwordTerlihat ? (char) 0 : '•');
            mata.repaint();
        });

        btnLogin = new JButton("Login Sekarang") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = halus(g);
                g2.setColor(getModel().isRollover() ? ORANYE_GELAP : ORANYE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnLogin.setUI(new BasicButtonUI());
        btnLogin.setFont(font(Font.BOLD, 15));
        btnLogin.setForeground(TEKS);
        btnLogin.setOpaque(false);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setFocusPainted(false);
        btnLogin.setRolloverEnabled(true);
        btnLogin.setPreferredSize(new Dimension(300, 46));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnLogin.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());
        txtUsername.addActionListener(e -> txtPassword.requestFocus());

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;

        tambah(form, c, label("Selamat datang", Font.BOLD, 28, TEKS), 4);
        tambah(form, c, label("Silakan login untuk masuk ke sistem.", Font.PLAIN, 13, ABU), 28);
        tambah(form, c, label("Username", Font.BOLD, 13, TEKS), 6);
        tambah(form, c, kotakInput(txtUsername, null), 16);
        tambah(form, c, label("Password", Font.BOLD, 13, TEKS), 6);
        tambah(form, c, kotakInput(txtPassword, mata), 26);
        tambah(form, c, btnLogin, 0);
        return form;
    }

    private void tambah(JPanel p, GridBagConstraints c, Component isi, int jarakBawah) {
        c.insets = new Insets(0, 0, jarakBawah, 0);
        p.add(isi, c);
    }

    private JPanel kotakInput(JTextField field, JButton tombol) {
        Kotak k = new Kotak(new BorderLayout(6, 0), CHIP, 18);
        k.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 8));
        k.setPreferredSize(new Dimension(300, 46));
        k.add(field, BorderLayout.CENTER);
        if (tombol != null)
            k.add(tombol, BorderLayout.EAST);
        return k;
    }

    // ===== Logika login =====
    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password harus diisi!",
                    "Login", JOptionPane.WARNING_MESSAGE);
            return;
        }

        btnLogin.setEnabled(false);
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        "SELECT * FROM pengguna WHERE username = ? LIMIT 1")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    gagalLogin();
                    return;
                }
                ResultSetMetaData md = rs.getMetaData();
                String kolomPassword = cariKolom(md, "password", "password_hash");
                String kolomNama = cariKolom(md, "nama_lengkap", "nama");
                String kolomPeran = cariKolom(md, "peran", "role");
                if (kolomPassword == null || kolomPeran == null)
                    throw new SQLException("Kolom password/password_hash atau peran/role "
                            + "tidak ditemukan pada tabel pengguna.");

                if (!password.equals(rs.getString(kolomPassword))) {
                    gagalLogin();
                    return;
                }
                String nama = kolomNama == null ? username : rs.getString(kolomNama);
                String peran = rs.getString(kolomPeran);
                if (peran == null) {
                    JOptionPane.showMessageDialog(this, "Role pengguna pada database masih kosong.",
                            "Login Gagal", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                bukaDashboard(nama, peran.trim());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Login/database gagal:\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        } finally {
            btnLogin.setEnabled(true);
        }
    }

    private String cariKolom(ResultSetMetaData md, String... namaKolom) throws SQLException {
        for (int i = 1; i <= md.getColumnCount(); i++) {
            String label = md.getColumnLabel(i);
            for (String kandidat : namaKolom)
                if (label.equalsIgnoreCase(kandidat))
                    return label;
        }
        return null;
    }

    private void gagalLogin() {
        JOptionPane.showMessageDialog(this, "Username atau password salah!",
                "Login Gagal", JOptionPane.ERROR_MESSAGE);
        txtPassword.setText("");
        txtPassword.requestFocus();
    }

    private void bukaDashboard(String nama, String peran) {
        if (peran.equalsIgnoreCase("admin")) {
            new DashboardAdmin(nama).setVisible(true);
        } else if (peran.equalsIgnoreCase("pemilik") || peran.equalsIgnoreCase("owner")) {
            new DashboardOwner(nama).setVisible(true);
        } else if (peran.equalsIgnoreCase("kasir")) {
            new FormTransaksiKedai(nama).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Role '" + peran + "' belum dikenali.",
                    "Hak Akses", JOptionPane.WARNING_MESSAGE);
            return;
        }
        dispose();
    }

    // ===== Komponen bantu =====
    private static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    private static JLabel label(String teks, int style, int size, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(font(style, size));
        l.setForeground(warna);
        return l;
    }

    private static Graphics2D halus(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    private static class Kotak extends JPanel {
        private final Color warna;
        private final int radius;

        Kotak(LayoutManager lm, Color warna, int radius) {
            super(lm);
            this.warna = warna;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            g2.setColor(warna);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

}
