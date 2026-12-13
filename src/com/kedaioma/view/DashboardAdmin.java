package com.kedaioma.view;

import com.kedaioma.dao.DaoException;
import com.kedaioma.dao.MenuDao;
import com.kedaioma.dao.PenggunaDao;
import com.kedaioma.model.Menu;
import com.kedaioma.model.Pengguna;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableModel;

/**
 * Dashboard Admin berdasarkan use case:
 * UC-01 Login, UC-02 Kelola data pengguna, UC-03 Kelola data menu.
 */
public class DashboardAdmin extends JFrame {

    // Warna sama dengan halaman transaksi dan login
    private static final Color COKELAT = new Color(92, 64, 51);
    private static final Color ORANYE = new Color(245, 158, 11);
    private static final Color BG = new Color(246, 246, 248);
    private static final Color CHIP = new Color(236, 237, 241);
    private static final Color ABU = new Color(110, 114, 124);
    private static final Color TEKS = new Color(24, 26, 32);
    private static final Color GARIS = new Color(218, 220, 227);
    private static final Color MERAH = new Color(190, 40, 40);
    private static final Color PUTIH = Color.WHITE;

    private final CardLayout layout = new CardLayout();
    private final JPanel pages = new JPanel(layout);
    private final LinkedHashMap<String, Tombol> navigasi = new LinkedHashMap<>();
    private final String nama;

    public DashboardAdmin(Pengguna pengguna) {
        String namaAdmin = pengguna == null ? null : pengguna.getNamaLengkap();
        nama = namaAdmin == null || namaAdmin.isBlank() ? "Administrator" : namaAdmin;
        setTitle("Kedai Oma | Dashboard Admin");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);

        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar(), BorderLayout.WEST);
        root.add(pages, BorderLayout.CENTER);

        pages.add(homePage(), "home");
        pages.add(dataPage("Kelola Pengguna", "Tambah, ubah, hapus, dan lihat data pengguna.", "Pengguna",
                new SumberPengguna(), "ID", "Nama Lengkap", "Username", "Peran"), "users");
        pages.add(dataPage("Kelola Data Menu", "Kelola daftar menu dan harga produk.", "Menu",
                new SumberMenu(), "ID", "Nama Menu", "Kategori", "Jenis", "Harga"), "menus");

        setContentPane(root);
        showPage("home");
    }

    private JPanel sidebar() {
        JPanel atas = new JPanel(new GridLayout(0, 1, 0, 6));
        atas.setOpaque(false);
        atas.add(label("Kedai Oma", Font.BOLD, 22, COKELAT));
        JLabel peran = label("Admin: " + nama, Font.PLAIN, 13, ABU);
        peran.setBorder(new EmptyBorder(0, 0, 14, 0));
        atas.add(peran);
        nav(atas, "Dashboard", "home");
        nav(atas, "Kelola Pengguna", "users");
        nav(atas, "Kelola Data Menu", "menus");

        Tombol logout = new Tombol("Logout", CHIP, MERAH);
        logout.addActionListener(e -> logout());

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PUTIH);
        p.setPreferredSize(new Dimension(220, 0));
        p.setBorder(new EmptyBorder(22, 16, 18, 16));
        p.add(atas, BorderLayout.NORTH);
        p.add(logout, BorderLayout.SOUTH);
        return p;
    }

    private void nav(JPanel induk, String teks, String key) {
        Tombol b = new Tombol(teks, PUTIH, TEKS);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.addActionListener(e -> showPage(key));
        navigasi.put(key, b);
        induk.add(b);
    }

    private JPanel halaman(String judul, String keterangan, JComponent aksi) {
        JPanel teks = new JPanel(new GridLayout(2, 1, 0, 2));
        teks.setOpaque(false);
        teks.add(label(judul, Font.BOLD, 24, TEKS));
        teks.add(label(keterangan, Font.PLAIN, 13, ABU));

        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);
        header.add(teks, BorderLayout.NORTH);
        if (aksi != null)
            header.add(aksi, BorderLayout.SOUTH);

        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(24, 26, 24, 26));
        p.add(header, BorderLayout.NORTH);
        return p;
    }

    private JPanel homePage() {
        JPanel p = halaman("Selamat datang, " + nama, "Kelola pengguna dan data menu Kedai Oma.", null);
        JPanel cards = new JPanel(new GridLayout(1, 2, 16, 0));
        cards.setOpaque(false);
        cards.add(kartu("Pengguna", "Atur akun dan peran pengguna", "users"));
        cards.add(kartu("Data Menu", "Atur daftar menu dan harga", "menus"));

        JPanel wadah = new JPanel(new BorderLayout());
        wadah.setOpaque(false);
        wadah.add(cards, BorderLayout.NORTH);
        p.add(wadah, BorderLayout.CENTER);
        return p;
    }

    private JPanel kartu(String judul, String keterangan, String key) {
        Kotak k = new Kotak(new BorderLayout(0, 14));
        k.setBorder(new EmptyBorder(22, 22, 20, 22));
        JPanel teks = new JPanel(new GridLayout(2, 1, 0, 4));
        teks.setOpaque(false);
        teks.add(label(judul, Font.BOLD, 20, COKELAT));
        teks.add(label(keterangan, Font.PLAIN, 13, ABU));
        Tombol buka = new Tombol("Buka", ORANYE, TEKS);
        buka.addActionListener(e -> showPage(key));
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bawah.setOpaque(false);
        bawah.add(buka);
        k.add(teks, BorderLayout.CENTER);
        k.add(bawah, BorderLayout.SOUTH);
        return k;
    }

    /** Penghubung halaman data generik dengan DAO dan model tertentu. */
    private interface Sumber<T> {
        List<T> muat();

        Object[] baris(T t);

        /** Nama isian pada dialog tambah/ubah, berurutan. */
        String[] field();

        Map<String, String> nilai(T t);

        /** Membentuk objek model dari isian dialog; lama == null berarti tambah. */
        T bentuk(Map<String, String> isi, T lama);

        void tambah(T t);

        void ubah(T t);

        void hapus(T t);
    }

    private static class SumberPengguna implements Sumber<Pengguna> {
        private final PenggunaDao dao = new PenggunaDao();

        public List<Pengguna> muat() {
            return dao.semua();
        }

        public Object[] baris(Pengguna p) {
            return new Object[] { p.getIdPengguna(), p.getNamaLengkap(), p.getUsername(), p.getPeran() };
        }

        public String[] field() {
            return new String[] { "nama_lengkap", "username", "peran", "password" };
        }

        public Map<String, String> nilai(Pengguna p) {
            Map<String, String> m = new HashMap<>();
            m.put("nama_lengkap", p.getNamaLengkap());
            m.put("username", p.getUsername());
            m.put("peran", p.getPeran());
            return m;
        }

        public Pengguna bentuk(Map<String, String> isi, Pengguna lama) {
            Pengguna p = new Pengguna();
            if (lama != null)
                p.setIdPengguna(lama.getIdPengguna());
            p.setNamaLengkap(isi.get("nama_lengkap"));
            p.setUsername(isi.get("username"));
            p.setPeran(isi.get("peran"));
            p.setPasswordHash(isi.get("password")); // null bila dikosongkan saat ubah
            return p;
        }

        public void tambah(Pengguna p) {
            dao.tambah(p);
        }

        public void ubah(Pengguna p) {
            dao.ubah(p);
        }

        public void hapus(Pengguna p) {
            dao.hapus(p.getIdPengguna());
        }
    }

    private static class SumberMenu implements Sumber<Menu> {
        private final MenuDao dao = new MenuDao();

        public List<Menu> muat() {
            return dao.semua();
        }

        public Object[] baris(Menu m) {
            return new Object[] { m.getIdMenu(), m.getNamaMenu(), m.getKategori(), m.getJenisMenu(), m.getHarga() };
        }

        public String[] field() {
            return new String[] { "nama_menu", "kategori", "jenis_menu", "harga" };
        }

        public Map<String, String> nilai(Menu m) {
            Map<String, String> v = new HashMap<>();
            v.put("nama_menu", m.getNamaMenu());
            v.put("kategori", m.getKategori());
            v.put("jenis_menu", m.getJenisMenu());
            v.put("harga", String.valueOf(m.getHarga()));
            return v;
        }

        public Menu bentuk(Map<String, String> isi, Menu lama) {
            Menu m = new Menu();
            if (lama != null)
                m.setIdMenu(lama.getIdMenu());
            m.setNamaMenu(isi.get("nama_menu"));
            m.setKategori(isi.get("kategori"));
            m.setJenisMenu(isi.get("jenis_menu"));
            m.setHarga(Integer.parseInt(isi.get("harga")));
            return m;
        }

        public void tambah(Menu m) {
            dao.tambah(m);
        }

        public void ubah(Menu m) {
            dao.ubah(m);
        }

        public void hapus(Menu m) {
            dao.hapus(m.getIdMenu());
        }
    }

    private <T> JPanel dataPage(String judul, String keterangan, String objek, Sumber<T> sumber,
            String... judulKolom) {
        JTable table = DashboardUI.table(judulKolom);
        List<T> data = new ArrayList<>();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(PUTIH);
        Kotak k = new Kotak(new BorderLayout());
        k.setBorder(new EmptyBorder(8, 10, 10, 10));
        k.add(scroll);

        Tombol tambah = new Tombol("+ Tambah " + objek, ORANYE, TEKS);
        Tombol edit = new Tombol("Edit", PUTIH, TEKS);
        Tombol hapus = new Tombol("Hapus", PUTIH, MERAH);
        tambah.addActionListener(e -> formData(table, data, sumber, objek, null));
        edit.addActionListener(e -> {
            T lama = terpilih(table, data);
            if (lama != null)
                formData(table, data, sumber, objek, lama);
        });
        hapus.addActionListener(e -> {
            T lama = terpilih(table, data);
            if (lama != null && JOptionPane.showConfirmDialog(this, "Yakin hapus data ini?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    sumber.hapus(lama);
                    muatData(table, data, sumber);
                } catch (DaoException ex) {
                    JOptionPane.showMessageDialog(this, "Gagal menyimpan ke database:\n" + ex.getMessage());
                }
            }
        });

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        aksi.setOpaque(false);
        for (Tombol b : new Tombol[] { tambah, edit, hapus }) {
            aksi.add(b);
            aksi.add(Box.createHorizontalStrut(8));
        }

        muatData(table, data, sumber);
        JPanel p = halaman(judul, keterangan, aksi);
        p.add(k, BorderLayout.CENTER);
        return p;
    }

    private <T> T terpilih(JTable table, List<T> data) {
        int baris = table.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih dulu satu baris di tabel.");
            return null;
        }
        return data.get(baris);
    }

    private <T> void muatData(JTable table, List<T> data, Sumber<T> sumber) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        data.clear();
        try {
            data.addAll(sumber.muat());
            for (T t : data)
                model.addRow(sumber.baris(t));
        } catch (DaoException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data:\n" + e.getMessage());
        }
    }

    /** Form tambah (lama == null) atau edit, tampil sebagai dialog modern. */
    private <T> void formData(JTable table, List<T> data, Sumber<T> sumber, String objekNama, T lama) {
        final String[] daftar = sumber.field();
        final boolean tambah = lama == null;
        final String objek = objekNama.toLowerCase();
        final Map<String, String> awal = tambah ? new HashMap<>() : sumber.nilai(lama);

        JDialog dialog = new JDialog(this, tambah ? "Tambah Data" : "Edit Data", true);

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBackground(PUTIH);
        isi.setBorder(new EmptyBorder(26, 30, 22, 30));

        // Header
        JLabel judul = label((tambah ? "Tambah " : "Edit ") + objek, Font.BOLD, 20, TEKS);
        JLabel sub = label(tambah ? "Isi data " + objek + " baru di bawah ini."
                : "Perbarui data " + objek + " yang dipilih.", Font.PLAIN, 13, ABU);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(judul);
        isi.add(Box.createVerticalStrut(2));
        isi.add(sub);
        isi.add(Box.createVerticalStrut(20));

        // Field
        final ArrayList<JComponent> input = new ArrayList<>();
        for (String n : daftar) {
            JComponent field;
            if (n.equals("peran")) {
                field = comboModern(new String[] { "kasir", "admin", "owner" });
            } else if (n.equals("password")) {
                field = isianModern(new JPasswordField(24));
            } else {
                field = isianModern(new JTextField(24));
            }

            if (!tambah && !n.equals("password")) {
                String teks = awal.get(n) == null ? "" : awal.get(n);
                if (field instanceof JComboBox)
                    ((JComboBox<?>) field).setSelectedItem(teks);
                else
                    ((JTextField) field).setText(teks);
            }

            String label = n.replace('_', ' ');
            label = Character.toUpperCase(label.charAt(0)) + label.substring(1);
            if (!tambah && n.equals("password"))
                label += " (kosongkan jika tidak diubah)";
            JLabel l = label(label, Font.BOLD, 12, ABU);
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            field.setAlignmentX(Component.LEFT_ALIGNMENT);
            field.setMaximumSize(new Dimension(Integer.MAX_VALUE, field.getPreferredSize().height));

            isi.add(l);
            isi.add(Box.createVerticalStrut(6));
            isi.add(field);
            isi.add(Box.createVerticalStrut(14));
            input.add(field);
        }

        // Pesan kesalahan (muncul di dalam form, bukan popup)
        JLabel pesan = label(" ", Font.PLAIN, 12, MERAH);
        pesan.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(pesan);
        isi.add(Box.createVerticalStrut(10));

        // Tombol
        Tombol batal = new Tombol("Batal", CHIP, TEKS);
        Tombol simpan = new Tombol(tambah ? "Simpan" : "Simpan Perubahan", ORANYE, TEKS);
        batal.addActionListener(e -> dialog.dispose());
        simpan.addActionListener(e -> {
            Map<String, String> nilai = new HashMap<>();
            for (int i = 0; i < daftar.length; i++) {
                JComponent field = input.get(i);
                String teks = field instanceof JComboBox
                        ? String.valueOf(((JComboBox<?>) field).getSelectedItem()).trim()
                        : ((JTextField) field).getText().trim();
                String kol = daftar[i];
                if (teks.isEmpty() && !tambah && kol.equals("password"))
                    continue;
                if (teks.isEmpty()) {
                    pesan.setText("Semua kolom harus diisi.");
                    field.requestFocusInWindow();
                    return;
                }
                if (kol.equals("harga") && !teks.matches("\\d{1,9}")) {
                    pesan.setText("Harga harus angka tanpa titik, contoh 15000.");
                    field.requestFocusInWindow();
                    return;
                }
                nilai.put(kol, teks);
            }
            try {
                T baru = sumber.bentuk(nilai, lama);
                if (tambah)
                    sumber.tambah(baru);
                else
                    sumber.ubah(baru);
                muatData(table, data, sumber);
                dialog.dispose();
            } catch (DaoException ex) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan ke database:\n" + ex.getMessage());
            }
        });

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(batal);
        tombol.add(simpan);
        tombol.setAlignmentX(Component.LEFT_ALIGNMENT);
        isi.add(tombol);

        dialog.setContentPane(isi);
        dialog.getRootPane().setDefaultButton(simpan);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showPage(String key) {
        layout.show(pages, key);
        navigasi.forEach((k, b) -> b.warna(k.equals(key) ? COKELAT : PUTIH,
                k.equals(key) ? PUTIH : TEKS));
    }

    private void logout() {
        int pilih = JOptionPane.showConfirmDialog(this, "Yakin ingin logout?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (pilih == JOptionPane.YES_OPTION) {
            dispose();
            new Login().setVisible(true);
        }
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

    private static Border borderIsian(Color garis) {
        return BorderFactory.createCompoundBorder(new LineBorder(garis, 1, true), new EmptyBorder(9, 12, 9, 12));
    }

    /** Text field / password field dengan border tipis, berubah oranye saat fokus. */
    private static <T extends JTextField> T isianModern(T f) {
        f.setFont(font(Font.PLAIN, 14));
        f.setForeground(TEKS);
        f.setCaretColor(COKELAT);
        f.setBackground(PUTIH);
        f.setBorder(borderIsian(GARIS));
        f.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                f.setBorder(borderIsian(ORANYE));
            }

            @Override
            public void focusLost(FocusEvent e) {
                f.setBorder(borderIsian(GARIS));
            }
        });
        return f;
    }

    private static JComboBox<String> comboModern(String[] pilihan) {
        JComboBox<String> c = new JComboBox<>(pilihan);
        c.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton b = new BasicArrowButton(BasicArrowButton.SOUTH, PUTIH, PUTIH, ABU, PUTIH);
                b.setBorder(new EmptyBorder(0, 8, 0, 10));
                return b;
            }
        });
        c.setEditable(true);
        c.setFont(font(Font.PLAIN, 14));
        c.setBackground(PUTIH);
        c.setForeground(TEKS);
        c.setBorder(new LineBorder(GARIS, 1, true));
        Component editor = c.getEditor().getEditorComponent();
        if (editor instanceof JTextField) {
            JTextField tf = (JTextField) editor;
            tf.setBorder(new EmptyBorder(9, 12, 9, 4));
            tf.setBackground(PUTIH);
            tf.setForeground(TEKS);
        }
        return c;
    }

    private static void isiBulat(Graphics g, Component c, Color warna) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(warna);
        g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 18, 18);
        g2.dispose();
    }

    private static class Tombol extends JButton {
        private Color latar;

        Tombol(String teks, Color latar, Color huruf) {
            super(teks);
            setUI(new BasicButtonUI());
            setFont(font(Font.BOLD, 13));
            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setBorder(new EmptyBorder(10, 16, 10, 16));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            warna(latar, huruf);
        }

        void warna(Color latarBaru, Color huruf) {
            latar = latarBaru;
            setForeground(huruf);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Color c = latar;
            if (getModel().isRollover())
                c = new Color(c.getRed() * 93 / 100, c.getGreen() * 93 / 100, c.getBlue() * 93 / 100);
            isiBulat(g, this, c);
            super.paintComponent(g);
        }
    }

    private static class Kotak extends JPanel {
        Kotak(LayoutManager lm) {
            super(lm);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            isiBulat(g, this, PUTIH);
            super.paintComponent(g);
        }
    }
}