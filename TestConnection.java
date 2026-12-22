import java.sql.*;

public class TestConnection {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/jastiplah?useSSL=false&serverTimezone=Asia/Makassar";
        String user = "root";
        String password = "";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM pembayaran")) {

            System.out.println("Koneksi ke MYSQL BERHASIL!");
            while (rs.next()) {
                System.out.println(
                    "ID: " + rs.getString("id_pembayaran") +
                    " | Transaksi: " + rs.getString("id_transaksi") +
                    " | Jumlah: " + rs.getString("jumlah_bayar") +
                    " | Tanggal: " + rs.getString("tgl_bayar") +
                    " | Status: " + rs.getString("status_bayar") +
                    " | Bukti: " + rs.getString("bukti_bayar")
                );
            }
        } catch (SQLException e) {
            System.out.println("Koneksi ke MYSQL GAGAL! " + e.getMessage());
        }
    }
}
