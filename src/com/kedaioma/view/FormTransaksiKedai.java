package com.kedaioma.view;

import com.kedaioma.dao.DaoException;
import com.kedaioma.dao.MenuDao;
import com.kedaioma.dao.TransaksiDao;
import com.kedaioma.model.DetailTransaksi;
import com.kedaioma.model.Menu;
import com.kedaioma.model.Pengguna;
import com.kedaioma.model.Transaksi;
import com.kedaioma.util.Format;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class FormTransaksiKedai extends JFrame {

    // Ubah SKALA untuk memperbesar / memperkecil semua tampilan
    private static final double SKALA = 0.9;

    private static final Color COKELAT = new Color(92, 64, 51);
    private static final Color ORANYE = new Color(245, 158, 11);
    private static final Color BG = new Color(246, 246, 248);
    private static final Color CHIP = new Color(236, 237, 241);
    private static final Color ABU = new Color(110, 114, 124);
    private static final Color TEKS = new Color(24, 26, 32);
    private static final Color PUTIH = Color.WHITE;

    private static int s(int v) {
        return (int) Math.round(v * SKALA);
    }

    private static Font f(int style, int size) {
        return new Font("Segoe UI", style, s(size));
    }

    private static class Produk {
        int id, harga, jumlah;
        String nama, kategori, jenis;
    }

    private final ArrayList<Produk> daftarMenu = new ArrayList<>();
    private final ArrayList<Produk> pesanan = new ArrayList<>();
    private final HashMap<String, ImageIcon> cacheGambar = new HashMap<>();

    private final MenuDao menuDao = new MenuDao();
    private final TransaksiDao transaksiDao = new TransaksiDao();
    private final Pengguna pengguna;
    private final String kasir;
    private String idTransaksi = String.valueOf(System.currentTimeMillis() / 1000);
    private String filter = "Semua";
    private String metode = "Tunai";
    private int total = 0;

    private final CardLayout halaman = new CardLayout();
    private final JPanel isi = new JPanel(halaman);
    private JPanel panelKategori, panelMenu, panelPesanan;
    private JTextField txtCari, txtBayar, txtCariRiwayat, txtDari, txtSampai;
    private JLabel lblId, lblItem, lblKembalian, lblRingkasan;
    private Tombol btnTunai, btnQris, btnBayar;
    private DefaultTableModel model;

    public FormTransaksiKedai(Pengguna pengguna) {
        this.pengguna = pengguna;
        String namaKasir = pengguna == null ? null : pengguna.getNamaLengkap();
        kasir = namaKasir == null || namaKasir.trim().isEmpty() ? "Kasir" : namaKasir.trim();
        setTitle("Sistem Transaksi Kedai Oma");
        setSize(1200, 700);
        setMinimumSize(new Dimension(960, 600));
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        isi.add(halamanTransaksi(), "transaksi");
        isi.add(halamanRiwayat(), "riwayat");
        JPanel kiri = new JPanel(new BorderLayout());
        kiri.add(header(), BorderLayout.NORTH);
        kiri.add(isi, BorderLayout.CENTER);
        JPanel root = new JPanel(new BorderLayout());
        root.add(kiri, BorderLayout.CENTER);
        root.add(panelKanan(), BorderLayout.EAST);
        setContentPane(root);

        muatMenu();
        renderPesanan();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (yakin("Yakin ingin keluar dari aplikasi?"))
                    dispose();
            }
        });
    }

    // ================= HEADER =================
    private JPanel header() {
        JPanel h = panel(new BorderLayout(s(14), 0), PUTIH, 12);
        JLabel logo = label("Kedai Oma", Font.BOLD, 22, COKELAT);
        txtCari = new Kolom("Cari menu...", 200);
        txtCari.getDocument().addDocumentListener(pantau(this::tampilMenu));

        JPanel nav = panel(new FlowLayout(FlowLayout.RIGHT, s(6), 0), PUTIH, 0);
        Tombol menu = tombol("Menu", CHIP, TEKS);
        Tombol riwayat = tombol("Riwayat", CHIP, TEKS);
        Tombol reset = tombol("Reset", CHIP, TEKS);
        Tombol logout = tombol("Logout", CHIP, new Color(190, 40, 40));
        menu.addActionListener(e -> halaman.show(isi, "transaksi"));
        riwayat.addActionListener(e -> {
            halaman.show(isi, "riwayat");
            muatRiwayat();
        });
        reset.addActionListener(e -> resetForm());
        logout.addActionListener(e -> {
            if (yakin("Yakin ingin logout?")) {
                dispose();
                new Login().setVisible(true);
            }
        });
        nav.add(menu);
        nav.add(riwayat);
        nav.add(reset);
        nav.add(logout);

        h.add(logo, BorderLayout.WEST);
        h.add(txtCari, BorderLayout.CENTER);
        h.add(nav, BorderLayout.EAST);
        return h;
    }

    // ================= MENU =================
    private JPanel halamanTransaksi() {
        JPanel p = panel(new BorderLayout(), BG, 0);
        panelKategori = panel(new FlowLayout(FlowLayout.LEFT, s(6), s(6)), BG, 4);
        JScrollPane kategori = gulir(panelKategori);
        kategori.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        kategori.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        kategori.setPreferredSize(new Dimension(0, s(66)));

        panelMenu = panel(new GridLayout(0, 4, s(10), s(10)), BG, 0);
        JPanel wadah = new PanelScroll();
        wadah.add(panelMenu, BorderLayout.NORTH);
        JScrollPane scroll = gulir(wadah);
        scroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int kolom = Math.max(2, scroll.getViewport().getWidth() / s(175));
                ((GridLayout) panelMenu.getLayout()).setColumns(kolom);
                panelMenu.revalidate();
            }
        });
        p.add(kategori, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private void tampilKategori() {
        LinkedHashSet<String> daftar = new LinkedHashSet<>();
        daftar.add("Semua");
        for (Produk m : daftarMenu)
            if (m.kategori != null && !m.kategori.trim().isEmpty())
                daftar.add(m.kategori.trim());
        for (Produk m : daftarMenu)
            if (m.jenis != null && !m.jenis.trim().isEmpty())
                daftar.add(m.jenis.trim());

        panelKategori.removeAll();
        for (String nama : daftar) {
            boolean aktif = nama.equalsIgnoreCase(filter);
            Tombol b = tombol(nama, aktif ? COKELAT : PUTIH, aktif ? PUTIH : TEKS);
            b.addActionListener(e -> {
                filter = nama;
                tampilKategori();
                tampilMenu();
            });
            panelKategori.add(b);
        }
        panelKategori.revalidate();
        panelKategori.repaint();
    }

    private void tampilMenu() {
        panelMenu.removeAll();
        String cari = txtCari.getText().trim().toLowerCase();
        for (Produk m : daftarMenu) {
            boolean cocok = filter.equals("Semua") || filter.equalsIgnoreCase(m.kategori)
                    || filter.equalsIgnoreCase(m.jenis);
            if (cocok && m.nama.toLowerCase().contains(cari))
                panelMenu.add(kartu(m));
        }
        panelMenu.revalidate();
        panelMenu.repaint();
    }

    private JPanel kartu(Produk m) {
        JPanel k = new Kotak(new BorderLayout(0, s(6)), PUTIH, 10);
        JLabel foto = label("", Font.BOLD, 36, COKELAT);
        foto.setHorizontalAlignment(SwingConstants.CENTER);
        foto.setPreferredSize(new Dimension(s(140), s(100)));
        ImageIcon ikon = gambar(m.nama);
        if (ikon != null)
            foto.setIcon(ikon);
        else if (!m.nama.isEmpty())
            foto.setText(m.nama.substring(0, 1).toUpperCase());

        JPanel bawah = new JPanel(new GridLayout(2, 1));
        bawah.setOpaque(false);
        bawah.add(label(m.nama, Font.BOLD, 14, TEKS));
        bawah.add(label(rp(m.harga), Font.BOLD, 14, new Color(194, 98, 0)));
        k.add(foto, BorderLayout.CENTER);
        k.add(bawah, BorderLayout.SOUTH);
        k.setToolTipText(m.nama);
        k.setCursor(new Cursor(Cursor.HAND_CURSOR));

        MouseAdapter klik = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!pesanan.contains(m))
                    pesanan.add(m);
                m.jumlah++;
                renderPesanan();
            }
        };
        k.addMouseListener(klik);
        foto.addMouseListener(klik);
        for (Component c : bawah.getComponents())
            c.addMouseListener(klik);
        return k;
    }

    private ImageIcon gambar(String nama) {
        if (cacheGambar.containsKey(nama))
            return cacheGambar.get(nama);
        ImageIcon hasil = null;
        for (String folder : new String[] { "assets/images", "gambar" })
            for (String ext : new String[] { ".jpg", ".jpeg", ".png" }) {
                File file = new File(folder, nama + ext);
                if (hasil != null || !file.exists())
                    continue;
                try {
                    BufferedImage img = ImageIO.read(file);
                    if (img != null) {
                        double sc = Math.min((double) s(140) / img.getWidth(), (double) s(100) / img.getHeight());
                        hasil = new ImageIcon(img.getScaledInstance(Math.max(1, (int) (img.getWidth() * sc)),
                                Math.max(1, (int) (img.getHeight() * sc)), Image.SCALE_SMOOTH));
                    }
                } catch (Exception ignored) {
                }
            }
        cacheGambar.put(nama, hasil);
        return hasil;
    }

    // ================= PESANAN =================
    private JPanel panelKanan() {
        JPanel kanan = panel(new BorderLayout(), PUTIH, 0);
        kanan.setPreferredSize(new Dimension(s(330), 0));

        JPanel atas = panel(new GridLayout(3, 1), PUTIH, 12);
        atas.add(label("Pesanan Baru", Font.BOLD, 18, TEKS));
        lblId = label("ID : " + idTransaksi, Font.PLAIN, 12, ABU);
        atas.add(lblId);
        atas.add(label("Kasir: " + kasir + "  |  " + LocalDate.now(), Font.PLAIN, 12, ABU));

        panelPesanan = panel(new GridLayout(0, 1, 0, s(6)), PUTIH, 10);
        JPanel wadah = new PanelScroll();
        wadah.setBackground(PUTIH);
        wadah.add(panelPesanan, BorderLayout.NORTH);

        btnTunai = tombol("Tunai", CHIP, TEKS);
        btnQris = tombol("QRIS", CHIP, TEKS);
        btnTunai.addActionListener(e -> pilihMetode("Tunai"));
        btnQris.addActionListener(e -> pilihMetode("QRIS"));
        JPanel pilihan = panel(new GridLayout(1, 2, s(8), 0), PUTIH, 0);
        pilihan.add(btnTunai);
        pilihan.add(btnQris);

        lblItem = label("0 Item", Font.PLAIN, 13, ABU);
        lblKembalian = label("Kembalian: Rp0", Font.BOLD, 15, TEKS);
        txtBayar = new Kolom("Uang dibayar", 200);
        txtBayar.getDocument().addDocumentListener(pantau(this::hitungKembalian));
        btnBayar = tombol("BAYAR", ORANYE, TEKS);
        btnBayar.setFont(f(Font.BOLD, 18));
        btnBayar.addActionListener(e -> simpanTransaksi());

        JPanel bawah = panel(new GridLayout(5, 1, 0, s(6)), PUTIH, 12);
        bawah.add(lblItem);
        bawah.add(pilihan);
        bawah.add(txtBayar);
        bawah.add(lblKembalian);
        bawah.add(btnBayar);

        kanan.add(atas, BorderLayout.NORTH);
        kanan.add(gulir(wadah), BorderLayout.CENTER);
        kanan.add(bawah, BorderLayout.SOUTH);
        pilihMetode("Tunai");
        return kanan;
    }

    private void renderPesanan() {
        panelPesanan.removeAll();
        total = 0;
        int item = 0;
        for (Produk p : pesanan) {
            total += p.harga * p.jumlah;
            item += p.jumlah;
            JPanel baris = new Kotak(new BorderLayout(s(6), 0), BG, 8);
            JPanel info = new JPanel(new GridLayout(2, 1));
            info.setOpaque(false);
            info.add(label(p.nama, Font.BOLD, 14, TEKS));
            info.add(label(rp(p.harga * p.jumlah), Font.PLAIN, 13, ABU));

            Tombol kurang = tombol("\u2212", CHIP, TEKS);
            Tombol tambah = tombol("+", ORANYE, TEKS);
            kurang.addActionListener(e -> {
                if (--p.jumlah <= 0)
                    pesanan.remove(p);
                renderPesanan();
            });
            tambah.addActionListener(e -> {
                p.jumlah++;
                renderPesanan();
            });
            JPanel atur = new JPanel(new FlowLayout(FlowLayout.RIGHT, s(5), s(3)));
            atur.setOpaque(false);
            atur.add(kurang);
            atur.add(label(String.valueOf(p.jumlah), Font.BOLD, 14, TEKS));
            atur.add(tambah);

            baris.add(info, BorderLayout.CENTER);
            baris.add(atur, BorderLayout.EAST);
            panelPesanan.add(baris);
        }
        if (pesanan.isEmpty())
            panelPesanan.add(label("Belum ada pesanan, pilih menu di kiri", Font.PLAIN, 13, ABU));
        lblItem.setText(item + " Item");
        btnBayar.setText("BAYAR  " + rp(total));
        if (metode.equals("QRIS"))
            txtBayar.setText(String.valueOf(total));
        hitungKembalian();
        panelPesanan.revalidate();
        panelPesanan.repaint();
    }

    private void pilihMetode(String m) {
        metode = m;
        boolean tunai = m.equals("Tunai");
        btnTunai.warna(tunai ? COKELAT : CHIP, tunai ? PUTIH : TEKS);
        btnQris.warna(tunai ? CHIP : COKELAT, tunai ? TEKS : PUTIH);
        txtBayar.setEditable(tunai);
        txtBayar.setText(tunai ? "" : String.valueOf(total));
    }

    private void hitungKembalian() {
        String nilai = txtBayar.getText().trim().replace(".", "");
        try {
            int selisih = nilai.isEmpty() ? 0 : Integer.parseInt(nilai) - total;
            lblKembalian.setText(selisih >= 0 ? "Kembalian: " + rp(selisih) : "Kurang: " + rp(-selisih));
        } catch (NumberFormatException e) {
            lblKembalian.setText("Nominal tidak valid");
        }
    }

    private void resetForm() {
        for (Produk p : pesanan)
            p.jumlah = 0;
        pesanan.clear();
        idTransaksi = String.valueOf(System.currentTimeMillis() / 1000);
        lblId.setText("ID : " + idTransaksi);
        pilihMetode("Tunai");
        renderPesanan();
    }

    // ================= DATA =================
    private void muatMenu() {
        try {
            for (Menu menu : menuDao.semuaUrutNama()) {
                Produk m = new Produk();
                m.id = menu.getIdMenu();
                m.nama = menu.getNamaMenu();
                m.kategori = menu.getKategori();
                m.jenis = menu.getJenisMenu();
                m.harga = menu.getHarga();
                daftarMenu.add(m);
            }
        } catch (DaoException e) {
            pesan("Gagal mengambil data menu:\n" + e.getMessage());
        }
        tampilKategori();
        tampilMenu();
    }

    private void simpanTransaksi() {
        if (pesanan.isEmpty()) {
            pesan("Tambahkan pesanan terlebih dahulu!");
            return;
        }
        int bayar;
        try {
            bayar = Integer.parseInt(txtBayar.getText().trim().replace(".", ""));
        } catch (NumberFormatException e) {
            pesan("Masukkan nominal pembayaran yang valid!");
            return;
        }
        if (bayar < total) {
            pesan("Uang pembayaran masih kurang!");
            return;
        }
        if (!yakin("Simpan transaksi dengan total " + rp(total) + "?"))
            return;

        Transaksi t = new Transaksi();
        t.setIdTransaksi(idTransaksi);
        t.setTanggal(LocalDate.now());
        t.setTotal(total);
        t.setMetode(metode);
        t.setIdPengguna(pengguna == null ? 0 : pengguna.getIdPengguna());
        t.setNamaKasir(kasir);
        for (Produk p : pesanan)
            t.getDetail().add(new DetailTransaksi(p.id, p.jumlah, p.harga));

        try {
            transaksiDao.simpan(t);
            pesan("Transaksi berhasil disimpan!\nID: " + idTransaksi + "\nTotal: " + rp(total)
                    + "\nKembalian: " + rp(bayar - total));
            resetForm();
        } catch (DaoException e) {
            pesan(e.getMessage());
        }
    }

    // ================= RIWAYAT =================
    private JPanel halamanRiwayat() {
        JPanel p = panel(new BorderLayout(0, s(10)), BG, 16);
        txtCariRiwayat = new Kolom("Cari ID / kasir", 150);
        txtDari = new Kolom("Dari YYYY-MM-DD", 140);
        txtSampai = new Kolom("Sampai YYYY-MM-DD", 150);
        Tombol cari = tombol("Cari", ORANYE, TEKS);
        Tombol cetak = tombol("Cetak", COKELAT, PUTIH);

        JPanel saring = panel(new GridBagLayout(), BG, 0);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 0, s(6));
        c.weightx = 1;
        saring.add(txtCariRiwayat, c);
        c.weightx = 0;
        saring.add(txtDari, c);
        saring.add(txtSampai, c);
        saring.add(cari, c);
        saring.add(cetak, c);

        JPanel atas = panel(new GridLayout(2, 1, 0, s(8)), BG, 0);
        atas.add(label("Riwayat Transaksi", Font.BOLD, 22, TEKS));
        atas.add(saring);

        model = new DefaultTableModel(new Object[] { "ID Transaksi", "Tanggal", "Kasir", "Total", "Metode" }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable tabel = new JTable(model);
        tabel.setRowHeight(s(38));
        tabel.setFont(f(Font.PLAIN, 13));
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(CHIP);
        tabel.setSelectionBackground(new Color(255, 240, 210));
        tabel.setSelectionForeground(TEKS);
        tabel.setFillsViewportHeight(true);
        tabel.getTableHeader().setFont(f(Font.BOLD, 13));
        DefaultTableCellRenderer sel = new DefaultTableCellRenderer();
        sel.setBorder(BorderFactory.createEmptyBorder(0, s(10), 0, s(10)));
        tabel.setDefaultRenderer(Object.class, sel);

        lblRingkasan = label(" ", Font.BOLD, 14, COKELAT);
        p.add(atas, BorderLayout.NORTH);
        p.add(gulir(tabel), BorderLayout.CENTER);
        p.add(lblRingkasan, BorderLayout.SOUTH);

        cari.addActionListener(e -> muatRiwayat());
        for (JTextField t : new JTextField[] { txtCariRiwayat, txtDari, txtSampai })
            t.addActionListener(e -> muatRiwayat());
        cetak.addActionListener(e -> {
            try {
                tabel.print(JTable.PrintMode.FIT_WIDTH, new java.text.MessageFormat("Laporan Kedai Oma"),
                        new java.text.MessageFormat("Halaman {0}"));
            } catch (java.awt.print.PrinterException ex) {
                pesan("Gagal mencetak: " + ex.getMessage());
            }
        });
        return p;
    }

    private void muatRiwayat() {
        model.setRowCount(0);
        long jumlah = 0;
        try {
            for (Transaksi t : transaksiDao.riwayat(txtCariRiwayat.getText().trim(), txtDari.getText().trim(),
                    txtSampai.getText().trim())) {
                jumlah += t.getTotal();
                model.addRow(new Object[] { t.getIdTransaksi(), t.getTanggal().toString(), t.getNamaKasir(),
                        rp(t.getTotal()), t.getMetode() });
            }
        } catch (DaoException e) {
            pesan("Gagal memuat riwayat:\n" + e.getMessage());
        }
        lblRingkasan.setText(model.getRowCount() + " transaksi  |  Total Rp" + String.format("%,d", jumlah));
    }

    // ================= HELPER =================
    private static String rp(long nilai) {
        return Format.rupiah(nilai);
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }

    private boolean yakin(String teks) {
        return JOptionPane.showConfirmDialog(this, teks, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private static JLabel label(String teks, int style, int size, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(f(style, size));
        l.setForeground(warna);
        return l;
    }

    private static JPanel panel(LayoutManager lm, Color bg, int pad) {
        JPanel p = new JPanel(lm);
        p.setBackground(bg);
        p.setBorder(BorderFactory.createEmptyBorder(s(pad), s(pad), s(pad), s(pad)));
        return p;
    }

    private static JScrollPane gulir(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(s(18));
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(s(8), 0));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, s(8)));
        return sp;
    }

    private static Tombol tombol(String teks, Color bg, Color fg) {
        Tombol b = new Tombol(teks);
        b.warna(bg, fg);
        return b;
    }

    private DocumentListener pantau(Runnable aksi) {
        return new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                aksi.run();
            }

            public void removeUpdate(DocumentEvent e) {
                aksi.run();
            }

            public void changedUpdate(DocumentEvent e) {
                aksi.run();
            }
        };
    }

    // ================= KOMPONEN =================
    private static void bulat(Graphics g, Component c, Color warna) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(warna);
        g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), s(18), s(18));
        g2.dispose();
    }

    private static class Tombol extends JButton {
        private Color bg;

        Tombol(String teks) {
            super(teks);
            setUI(new BasicButtonUI());
            setFont(f(Font.BOLD, 13));
            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setBorder(BorderFactory.createEmptyBorder(s(7), s(12), s(7), s(12)));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        void warna(Color latar, Color huruf) {
            bg = latar;
            setForeground(huruf);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            bulat(g, this, getModel().isRollover() ? campur(bg) : bg);
            super.paintComponent(g);
        }

        private static Color campur(Color c) {
            return new Color(c.getRed() * 93 / 100, c.getGreen() * 93 / 100, c.getBlue() * 93 / 100);
        }
    }

    private static class Kotak extends JPanel {
        private final Color warna;

        Kotak(LayoutManager lm, Color warna, int pad) {
            super(lm);
            this.warna = warna;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(s(pad), s(pad), s(pad), s(pad)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            bulat(g, this, warna);
            super.paintComponent(g);
        }
    }

    /** Kolom input rounded dengan teks petunjuk. */
    private static class Kolom extends JTextField {
        private final String petunjuk;

        Kolom(String petunjuk, int lebar) {
            this.petunjuk = petunjuk;
            setOpaque(false);
            setFont(f(Font.PLAIN, 13));
            setBorder(BorderFactory.createEmptyBorder(s(6), s(12), s(6), s(12)));
            setPreferredSize(new Dimension(s(lebar), s(36)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            bulat(g, this, CHIP);
            super.paintComponent(g);
            if (getText().isEmpty()) {
                g.setFont(getFont());
                g.setColor(ABU);
                g.drawString(petunjuk, getInsets().left, getHeight() / 2 + g.getFontMetrics().getAscent() / 2 - 1);
            }
        }
    }

    /** Panel yang lebarnya mengikuti JScrollPane. */
    private static class PanelScroll extends JPanel implements Scrollable {
        PanelScroll() {
            super(new BorderLayout());
            setBackground(BG);
            setBorder(BorderFactory.createEmptyBorder(s(4), s(8), s(8), s(8)));
        }

        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
            return s(18);
        }

        public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
            return r.height;
        }

        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

}