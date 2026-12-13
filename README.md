# Sistem Transaksi Kedai Oma

Aplikasi desktop Java Swing + MySQL untuk kasir, pengelolaan menu/pengguna, dan laporan penjualan.

## Struktur (Model - DAO - View)

```
src/com/kedaioma/
  App.java            titik masuk (membuka form Login)
  model/              objek data: Pengguna, Menu, Transaksi, DetailTransaksi,
                      RingkasanPenjualan, MenuTerlaris
  dao/                akses data; seluruh perintah SQL (PreparedStatement) ada di sini:
                      PenggunaDao, MenuDao, TransaksiDao, LaporanDao, DaoException
  view/               form Swing tanpa SQL: Login, DashboardAdmin, DashboardOwner,
                      FormTransaksiKedai, DashboardUI
  util/               DBConnection, Format
assets/images/        gambar menu (nama file = nama_menu)
```

Alur data: `view` -> `dao` -> basis data. View hanya memanggil DAO dan memakai objek `model`.
Galat basis data dilempar DAO sebagai `DaoException` dan ditampilkan oleh view.

## Menjalankan

Butuh JDK 17+ dan MySQL Connector/J (mis. `mysql-connector-j-9.1.0.jar`).

Windows (PowerShell), dari folder proyek:

```
javac -cp "path\ke\mysql-connector-j-9.1.0.jar" -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "bin;path\ke\mysql-connector-j-9.1.0.jar" com.kedaioma.App
```

Linux/macOS:

```
javac -cp path/ke/mysql-connector-j-9.1.0.jar -d bin $(find src -name '*.java')
java -cp bin:path/ke/mysql-connector-j-9.1.0.jar com.kedaioma.App
```

Program dijalankan dari folder proyek agar folder `assets/images` terbaca.
Koneksi basis data diatur di `util/DBConnection.java` (`db_kedaioma`, user `root`).
