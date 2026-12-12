package form;

import Database.DBConnection;
import Login.Login;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.PrinterException;
import java.sql.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Dashboard Owner sesuai UC-09 sampai UC-13 pada diagram use case. */
public class DashboardOwner extends JFrame {
    private final CardLayout layout = new CardLayout();
    private final JPanel pages = new JPanel(layout);
    private final LinkedHashMap<String, JButton> menu = new LinkedHashMap<>();
    private final String namaOwner;
    private JTable tabelRiwayat, tabelHarian, tabelBulanan, tabelTerlaris;
    private JTextField cariRiwayat, tanggalHarian, tahunBulanan;
    private JComboBox<String> bulanBulanan;
    private JLabel ringkasanHarian, ringkasanBulanan;

    public DashboardOwner() {
        this("Pemilik");
    }

    public DashboardOwner(String namaOwner) {
        this.namaOwner = namaOwner == null || namaOwner.isBlank() ? "Pemilik" : namaOwner;
        setTitle("Kedai Oma | Dashboard Owner");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(950, 600));
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);

        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar(), BorderLayout.WEST);
        root.add(pages, BorderLayout.CENTER);
        pages.add(homePage(), "home");
        pages.add(historyPage(), "history");
        pages.add(dailyPage(), "daily");
        pages.add(monthlyPage(), "monthly");
        pages.add(bestSellerPage(), "best");
        setContentPane(root);
        bukaHalaman("home");
    }

    // ===== Sidebar =====
    private JPanel sidebar() {
        JPanel atas = new JPanel(new GridLayout(0, 1, 0, 6));
        atas.setOpaque(false);
        atas.add(teks("Kedai Oma", Font.BOLD, 22, DashboardUI.BROWN_DARK));
        JLabel siapa = teks("Pemilik: " + namaOwner, Font.PLAIN, 13, Color.GRAY);
        siapa.setBorder(new EmptyBorder(0, 0, 14, 0));
        atas.add(siapa);
        nav(atas, "Dashboard", "home");
        nav(atas, "Riwayat Transaksi", "history");
        nav(atas, "Laporan Harian", "daily");
        nav(atas, "Laporan Bulanan", "monthly");
        nav(atas, "Menu Terlaris", "best");

        JButton cetak = DashboardUI.button("Cetak / Ekspor PDF", true);
        cetak.addActionListener(e -> cetakHalamanAktif());
        JButton logout = DashboardUI.button("Logout", false);
        logout.setBackground(DashboardUI.PEACH);
        logout.setForeground(new Color(190, 40, 40));
        logout.addActionListener(e -> logout());
        JPanel bawah = new JPanel(new GridLayout(2, 1, 0, 8));
        bawah.setOpaque(false);
        bawah.add(cetak);
        bawah.add(logout);

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setPreferredSize(new Dimension(220, 0));
        p.setBorder(new EmptyBorder(22, 16, 18, 16));
        p.add(atas, BorderLayout.NORTH);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private void nav(JPanel induk, String label, String key) {
        JButton b = DashboardUI.button(label, false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.addActionListener(e -> bukaHalaman(key));
        menu.put(key, b);
        induk.add(b);
    }

    private void bukaHalaman(String key) {
        layout.show(pages, key);
        menu.forEach((k, b) -> {
            boolean aktif = k.equals(key);
            b.setBackground(aktif ? DashboardUI.BROWN_DARK : Color.WHITE);
            b.setForeground(aktif ? Color.WHITE : DashboardUI.TEXT);
        });
        if ("history".equals(key))
            muatRiwayat();
        else if ("daily".equals(key))
            muatLaporanHarian();
        else if ("monthly".equals(key))
            muatLaporanBulanan();
        else if ("best".equals(key))
            muatMenuTerlaris();
    }

    // ===== Halaman =====
    private JPanel page(String judul, String keterangan, JComponent tools) {
        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.setOpaque(false);
        atas.add(DashboardUI.pageHeader(judul, keterangan, null), BorderLayout.NORTH);
        if (tools != null)
            atas.add(tools, BorderLayout.SOUTH);
        JPanel p = DashboardUI.contentPanel();
        p.add(atas, BorderLayout.NORTH);
        return p;
    }

    private JPanel homePage() {
        JPanel p = page("Selamat datang, " + namaOwner, "Pantau transaksi dan penjualan Kedai Oma.", null);
        JPanel cards = new JPanel(new GridLayout(2, 2, 16, 16));
        cards.setOpaque(false);
        kartu(cards, "Transaksi", "Riwayat", "Lihat transaksi yang tersimpan", "history");
        kartu(cards, "Laporan", "Harian", "Ringkasan penjualan per hari", "daily");
        kartu(cards, "Laporan", "Bulanan", "Ringkasan penjualan per bulan", "monthly");
        kartu(cards, "Performa", "Menu Terlaris", "Menu dengan penjualan tertinggi", "best");
        JPanel wadah = new JPanel(new BorderLayout());
        wadah.setOpaque(false);
        wadah.add(cards, BorderLayout.NORTH);
        p.add(wadah, BorderLayout.CENTER);
        return p;
    }

    private void kartu(JPanel induk, String atas, String judul, String catatan, String key) {
        JPanel k = DashboardUI.card(atas, judul, catatan);
        k.setPreferredSize(new Dimension(250, 130));
        k.setCursor(new Cursor(Cursor.HAND_CURSOR));
        k.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                bukaHalaman(key);
            }
        });
        induk.add(k);
    }

    private JPanel historyPage() {
        cariRiwayat = input("", 20);
        cariRiwayat.setToolTipText("Cari ID transaksi atau nama kasir");
        JButton cari = DashboardUI.button("Cari", true);
        JButton muat = DashboardUI.button("Muat Ulang", false);
        JPanel p = page("Riwayat Transaksi", "Lihat transaksi penjualan yang telah tersimpan.",
                toolbar(teks("Cari:", Font.BOLD, 13, DashboardUI.TEXT), cariRiwayat, cari, muat));
        tabelRiwayat = DashboardUI.table("ID Transaksi", "Tanggal", "Kasir", "Total Penjualan", "Metode Pembayaran");
        p.add(bingkai(tabelRiwayat), BorderLayout.CENTER);
        cari.addActionListener(e -> muatRiwayat());
        cariRiwayat.addActionListener(e -> muatRiwayat());
        muat.addActionListener(e -> {
            cariRiwayat.setText("");
            muatRiwayat();
        });
        return p;
    }

    private JPanel dailyPage() {
        tanggalHarian = input(LocalDate.now().toString(), 10);
        JButton tampil = DashboardUI.button("Tampilkan", true);
        JPanel p = page("Laporan Penjualan Harian", "Ringkasan transaksi berdasarkan tanggal.",
                toolbar(teks("Tanggal (YYYY-MM-DD):", Font.BOLD, 13, DashboardUI.TEXT), tanggalHarian, tampil));
        tabelHarian = DashboardUI.table("Tanggal", "Jumlah Transaksi", "Total Penjualan");
        ringkasanHarian = teks("Total: Rp0", Font.BOLD, 18, DashboardUI.BROWN_DARK);
        p.add(laporan(ringkasanHarian, tabelHarian), BorderLayout.CENTER);
        tampil.addActionListener(e -> muatLaporanHarian());
        tanggalHarian.addActionListener(e -> muatLaporanHarian());
        return p;
    }

    private JPanel monthlyPage() {
        bulanBulanan = new JComboBox<>(new String[] { "01 - Januari", "02 - Februari", "03 - Maret",
                "04 - April", "05 - Mei", "06 - Juni", "07 - Juli", "08 - Agustus", "09 - September",
                "10 - Oktober", "11 - November", "12 - Desember" });
        bulanBulanan.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        bulanBulanan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        bulanBulanan.setBackground(Color.WHITE);
        tahunBulanan = input(String.valueOf(LocalDate.now().getYear()), 5);
        JButton tampil = DashboardUI.button("Tampilkan", true);
        JPanel p = page("Laporan Penjualan Bulanan", "Ringkasan penjualan berdasarkan bulan dan tahun.",
                toolbar(teks("Bulan:", Font.BOLD, 13, DashboardUI.TEXT), bulanBulanan,
                        teks("Tahun:", Font.BOLD, 13, DashboardUI.TEXT), tahunBulanan, tampil));
        tabelBulanan = DashboardUI.table("Periode", "Jumlah Transaksi", "Total Penjualan");
        ringkasanBulanan = teks("Total: Rp0", Font.BOLD, 18, DashboardUI.BROWN_DARK);
        p.add(laporan(ringkasanBulanan, tabelBulanan), BorderLayout.CENTER);
        tampil.addActionListener(e -> muatLaporanBulanan());
        return p;
    }

    private JPanel bestSellerPage() {
        JPanel p = page("Menu Terlaris", "Urutan menu berdasarkan jumlah item terjual.", null);
        tabelTerlaris = DashboardUI.table("Peringkat", "Nama Menu", "Jumlah Terjual", "Total Pendapatan");
        p.add(bingkai(tabelTerlaris), BorderLayout.CENTER);
        return p;
    }

    // ===== Komponen bantu =====
    private static JLabel teks(String isi, int style, int size, Color warna) {
        JLabel l = new JLabel(isi);
        l.setFont(new Font("Segoe UI", style, size));
        l.setForeground(warna);
        return l;
    }

    private static JTextField input(String isi, int kolom) {
        JTextField t = new JTextField(isi, kolom);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 217, 223), 1, true),
                new EmptyBorder(8, 10, 8, 10)));
        return t;
    }

    private static JPanel toolbar(JComponent... isi) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        for (JComponent c : isi) {
            p.add(c);
            p.add(Box.createHorizontalStrut(10));
        }
        return p;
    }

    private static JScrollPane bingkai(JTable t) {
        JScrollPane s = new JScrollPane(t);
        s.setBorder(new EmptyBorder(8, 10, 10, 10));
        s.setBackground(Color.WHITE);
        s.getViewport().setBackground(Color.WHITE);
        return s;
    }

    private static JPanel laporan(JLabel ringkasan, JTable tabel) {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setOpaque(false);
        p.add(ringkasan, BorderLayout.NORTH);
        p.add(bingkai(tabel), BorderLayout.CENTER);
        return p;
    }

    // ===== Database =====
    private DefaultTableModel kosongkan(JTable t) {
        DefaultTableModel m = (DefaultTableModel) t.getModel();
        m.setRowCount(0);
        return m;
    }

    private void muatRiwayat() {
        DefaultTableModel m = kosongkan(tabelRiwayat);
        String q = cariRiwayat.getText().trim();
        String sql = "SELECT t.id_transaksi, DATE_FORMAT(t.tanggal,'%Y-%m-%d') tanggal, "
                + "COALESCE(p.nama_lengkap,'-') kasir,t.total,t.metode_pembayaran "
                + "FROM transaksi t LEFT JOIN pengguna p ON p.id_pengguna=t.id_pengguna "
                + "WHERE (?='' OR t.id_transaksi LIKE ? OR p.nama_lengkap LIKE ?) ORDER BY t.tanggal DESC";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, q);
            ps.setString(2, "%" + q + "%");
            ps.setString(3, "%" + q + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    m.addRow(new Object[] { rs.getString("id_transaksi"), rs.getString("tanggal"),
                            rs.getString("kasir"), rupiah(rs.getLong("total")),
                            rs.getString("metode_pembayaran") });
            }
        } catch (SQLException e) {
            errorDb(e);
        }
    }

    private void muatLaporanHarian() {
        DefaultTableModel m = kosongkan(tabelHarian);
        String sql = "SELECT DATE(tanggal) periode,COUNT(*) jumlah,COALESCE(SUM(total),0) total "
                + "FROM transaksi WHERE DATE(tanggal)=? GROUP BY DATE(tanggal)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(tanggalHarian.getText().trim()));
            long total = 0;
            int jumlah = 0;
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jumlah = rs.getInt("jumlah");
                    total = rs.getLong("total");
                    m.addRow(new Object[] { rs.getString("periode"), jumlah, rupiah(total) });
                }
            }
            ringkasanHarian.setText("Jumlah transaksi: " + jumlah + "     Total penjualan: " + rupiah(total));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Periksa tanggal dan database:\n" + e.getMessage(), "Laporan",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatLaporanBulanan() {
        DefaultTableModel m = kosongkan(tabelBulanan);
        try {
            int tahun = Integer.parseInt(tahunBulanan.getText().trim());
            String sql = "SELECT COUNT(*) jumlah,COALESCE(SUM(total),0) total FROM transaksi "
                    + "WHERE YEAR(tanggal)=? AND MONTH(tanggal)=?";
            try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, tahun);
                ps.setInt(2, bulanBulanan.getSelectedIndex() + 1);
                long total = 0;
                int jumlah = 0;
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        jumlah = rs.getInt("jumlah");
                        total = rs.getLong("total");
                    }
                }
                m.addRow(new Object[] { bulanBulanan.getSelectedItem() + " " + tahun, jumlah, rupiah(total) });
                ringkasanBulanan.setText("Jumlah transaksi: " + jumlah + "     Total penjualan: " + rupiah(total));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Tahun tidak valid atau database bermasalah:\n" + e.getMessage(),
                    "Laporan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatMenuTerlaris() {
        DefaultTableModel m = kosongkan(tabelTerlaris);
        String sql = "SELECT m.nama_menu,SUM(d.jumlah) terjual,SUM(d.subtotal) pendapatan "
                + "FROM detail_transaksi d JOIN menu m ON m.id_menu=d.id_menu "
                + "GROUP BY m.id_menu,m.nama_menu ORDER BY terjual DESC LIMIT 10";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            int rank = 1;
            while (rs.next())
                m.addRow(new Object[] { rank++, rs.getString("nama_menu"), rs.getInt("terjual"),
                        rupiah(rs.getLong("pendapatan")) });
        } catch (SQLException e) {
            errorDb(e);
        }
    }

    private String rupiah(long n) {
        return "Rp" + String.format("%,d", n);
    }

    private void errorDb(Exception e) {
        JOptionPane.showMessageDialog(this, "Gagal mengambil data:\n" + e.getMessage(), "Database",
                JOptionPane.ERROR_MESSAGE);
    }

    private void cetakHalamanAktif() {
        for (JTable t : new JTable[] { tabelRiwayat, tabelHarian, tabelBulanan, tabelTerlaris }) {
            if (!t.isShowing())
                continue;
            try {
                t.print(JTable.PrintMode.FIT_WIDTH, new java.text.MessageFormat("Laporan Kedai Oma"),
                        new java.text.MessageFormat("Halaman {0}"));
            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak: " + e.getMessage());
            }
            return;
        }
        JOptionPane.showMessageDialog(this, "Buka halaman laporan terlebih dahulu.");
    }

    private void logout() {
        int x = JOptionPane.showConfirmDialog(this, "Yakin ingin logout?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (x == JOptionPane.YES_OPTION) {
            dispose();
            new Login().setVisible(true);
        }
    }
}