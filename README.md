# Jastiplah CRUD - Java Thread dan Database

Aplikasi desktop Java Swing untuk mengelola data **pembayaran** dan **transaksi** pada database MySQL `jastiplah`. Dibuat sebagai latihan materi *Thread dan Database pada Java*.

Saya menggunakan tabel pembayaran dari database praktikum SBD.

## Fitur

- **Create**: menambah data pembayaran dan transaksi sekaligus.
- **Read**: menampilkan gabungan tabel `pembayaran` dan `transaksi` (JOIN) pada JTable.
- **Update**: mengubah data pembayaran dan transaksi.
- **Delete**: menghapus pembayaran, beserta transaksinya jika tidak dipakai pembayaran lain.

## Struktur Proyek

```
JastiplahCrud/
├── lib/
│   └── mysql-connector-j-26_10_0.jar   (driver JDBC MySQL)
├── PembayaranDAO.java                  (akses database)
├── PembayaranGUI.java                  (tampilan dan thread)
├── TestConnection.java                 (uji koneksi)
└── README.md
```

## Kebutuhan

- JDK 17 atau lebih baru
- MySQL / MariaDB (misalnya XAMPP) dengan database `jastiplah` yang memiliki tabel `pembayaran` dan `transaksi`
- VS Code dengan Extension Pack for Java

## Konfigurasi

Sesuaikan URL, user, dan password di bagian atas `PembayaranDAO.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/jastiplah?useSSL=false&serverTimezone=Asia/Makassar";
private static final String USER = "root";
private static final String PASS = "";
```

## Cara Menjalankan

1. Jalankan MySQL (XAMPP: Start pada modul MySQL).
2. Buka folder proyek di VS Code.
3. Di panel **JAVA PROJECTS → Referenced Libraries**, klik **+** lalu pilih jar di folder `lib`.
4. Buka `PembayaranGUI.java`, lalu klik **Run Java**.

Atau lewat terminal (Windows):

```
javac *.java
java -cp ".;lib/*" PembayaranGUI
```

Di Linux/macOS, ganti `;` dengan `:` pada classpath.

Catatan: `PembayaranDAO` tidak memiliki method `main`, sehingga tidak dijalankan langsung. Class yang dijalankan adalah `PembayaranGUI`.

## Penerapan Ketentuan Tugas

| Ketentuan | Implementasi |
|---|---|
| Driver MySQL Connector/J | Jar di folder `lib` dan Referenced Libraries |
| DAO: Connection, PreparedStatement, ResultSet | `PembayaranDAO.java` (`findAll`, `insert`, `update`, `delete`) |
| Transaction | `inTransaction()`: `setAutoCommit(false)`, `commit()`, `rollback()` |
| Pola DB di thread, lalu `invokeLater`, lalu GUI | `proses()` di `PembayaranGUI.java` |
| Klik tombol, tombol dinonaktifkan, label "Saving..." | listener tombol dan `proses()` |

### Alur pada `proses()`

1. Pengguna menekan tombol, lalu semua tombol dinonaktifkan dan label menampilkan "Saving...".
2. `new Thread(...)` menjalankan operasi database di luar Event Dispatch Thread, sehingga jendela tidak membeku.
3. Setelah selesai, `SwingUtilities.invokeLater(...)` memperbarui tabel dan label, lalu mengaktifkan tombol kembali. Komponen Swing hanya aman diubah dari Event Dispatch Thread.

## Cara Penggunaan

- **Tambah**: isi semua kolom dengan ID baru (misalnya `BYR011` dan `TRX011`), lalu klik Tambah.
- **Ubah**: klik baris pada tabel, ubah isinya, lalu klik Ubah. `ID Bayar` dan `ID Transaksi` tidak boleh diganti.
- **Hapus**: klik baris pada tabel, lalu klik Hapus dan konfirmasi.
- **Muat Ulang**: mengambil ulang data dari database.

Format tanggal: `yyyy-MM-dd HH:mm:ss`. Kolom yang dikosongkan disimpan sebagai `NULL`.

## Screenshot

**1. Tampilan awal.** Data pembayaran dari database tampil di tabel.

![Tampilan awal](screenshots/Screenshot_2026-12-22_165934.png)

**2. Menambah data (BYR011).** Data baru muncul di tabel dan status berubah menjadi "Selesai".

![BYR011 ditambahkan](screenshots/Screenshot_2026-12-22_170420.png)

**3. Mengisi form untuk data berikutnya (BYR012).**

![Form BYR012 diisi](screenshots/Screenshot_2026-12-22_170516.png)

**4. Setelah klik Tambah.** Data BYR012 masuk ke tabel.

![BYR012 ditambahkan](screenshots/Screenshot_2026-12-22_170535.png)

## Masalah Umum

| Pesan | Penyebab dan solusi |
|---|---|
| `No suitable driver found` | Jar belum masuk classpath. Gunakan **Run Java**, atau perintah dengan `-cp ".;lib/*"`. |
| `Main method not found in class PembayaranDAO` | Class yang dijalankan salah. Jalankan `PembayaranGUI`. |
| `Communications link failure` | MySQL belum menyala atau port bukan 3306. |
| `Unknown column ...` | Nama kolom di kode tidak sama dengan tabel. Cek dengan `DESC pembayaran;`. |
