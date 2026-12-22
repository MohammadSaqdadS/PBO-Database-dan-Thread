import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PembayaranDAO {
    private static final String URL = "jdbc:mysql://localhost:3306/jastiplah?useSSL=false&serverTimezone=Asia/Makassar";
    private static final String USER = "root";
    private static final String PASS = "";

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // READ: gabungan tabel pembayaran dan transaksi
    public List<String[]> findAll() throws SQLException {
        String sql = "SELECT p.id_pembayaran, p.jumlah_bayar, p.tgl_bayar, p.status_bayar, p.bukti_bayar, "
                + "p.id_transaksi, t.nama_traaaansaksi, t.no_rek, t.atas_nama "
                + "FROM pembayaran p LEFT JOIN transaksi t ON p.id_transaksi = t.id_transaksi "
                + "ORDER BY p.id_pembayaran";
        List<String[]> rows = new ArrayList<>();
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String[] row = new String[9];
                for (int i = 0; i < 9; i++) {
                    String v = rs.getString(i + 1);
                    row[i] = v == null ? "" : v;
                }
                rows.add(row);
            }
        }
        return rows;
    }

    // Urutan d sama dengan kolom tabel di GUI (0 = id_pembayaran ... 8 = atas_nama)
    public void insert(String[] d) throws SQLException {
        inTransaction(c -> {
            run(c, "INSERT INTO transaksi (id_transaksi, nama_transaksi, no_rek, atas_nama) VALUES (?, ?, ?, ?)",
                    d[5], d[6], d[7], d[8]);
            run(c, "INSERT INTO pembayaran (id_pembayaran, jumlah_bayar, tgl_bayar, status_bayar, bukti_bayar, id_transaksi) "
                    + "VALUES (?, ?, ?, ?, ?, ?)", d[0], d[1], d[2], d[3], d[4], d[5]);
        });
    }

    public void update(String[] d) throws SQLException {
        inTransaction(c -> {
            int n = run(c, "UPDATE pembayaran SET jumlah_bayar = ?, tgl_bayar = ?, status_bayar = ?, bukti_bayar = ? "
                    + "WHERE id_pembayaran = ? AND id_transaksi = ?", d[1], d[2], d[3], d[4], d[0], d[5]);
            if (n == 0) throw new SQLException("Data tidak ditemukan (ID tidak boleh diubah)");
            run(c, "UPDATE transaksi SET nama_transaksi = ?, no_rek = ?, atas_nama = ? WHERE id_transaksi = ?",
                    d[6], d[7], d[8], d[5]);
        });
    }

    public void delete(String idBayar, String idTransaksi) throws SQLException {
        inTransaction(c -> {
            if (run(c, "DELETE FROM pembayaran WHERE id_pembayaran = ?", idBayar) == 0) {
                throw new SQLException("Data tidak ditemukan");
            }
            run(c, "DELETE FROM transaksi WHERE id_transaksi = ? "
                    + "AND NOT EXISTS (SELECT 1 FROM pembayaran WHERE id_transaksi = ?)", idTransaksi, idTransaksi);
        });
    }

    private interface Work { void apply(Connection c) throws SQLException; }

    private void inTransaction(Work work) throws SQLException {
        try (Connection c = connect()) {
            c.setAutoCommit(false);
            try {
                work.apply(c);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // Teks kosong disimpan sebagai NULL
    private int run(Connection c, String sql, String... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i].isEmpty() ? null : params[i]);
            }
            return ps.executeUpdate();
        }
    }
}
