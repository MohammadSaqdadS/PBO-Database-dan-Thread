import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PembayaranGUI extends JFrame {
    private static final String[] KOLOM = {"ID Bayar", "Jumlah", "Tanggal", "Status", "Bukti",
            "ID Transaksi", "Bank", "No Rek", "Atas Nama"};
    private final PembayaranDAO dao = new PembayaranDAO();
    private final JTextField[] fields = new JTextField[KOLOM.length];
    private final JButton[] buttons = {new JButton("Tambah"), new JButton("Ubah"),
            new JButton("Hapus"), new JButton("Muat Ulang")};
    private final JLabel status = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private interface Tugas { void jalankan() throws Exception; }

    public PembayaranGUI() {
        super("Jastiplah - Pembayaran");
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        for (int i = 0; i < KOLOM.length; i++) {
            fields[i] = new JTextField();
            form.add(new JLabel(KOLOM[i] + (i == 2 ? " (yyyy-MM-dd HH:mm:ss)" : "")));
            form.add(fields[i]);
        }
        JPanel tombol = new JPanel();
        for (JButton b : buttons) tombol.add(b);
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        buttons[0].addActionListener(e -> {
            String[] d = bacaForm();
            if (d != null) proses("Saving...", () -> dao.insert(d));
        });
        buttons[1].addActionListener(e -> {
            String[] d = bacaForm();
            if (d != null) proses("Saving...", () -> dao.update(d));
        });
        buttons[2].addActionListener(e -> {
            String id = fields[0].getText().trim();
            String idTrx = fields[5].getText().trim();
            if (!id.isEmpty() && JOptionPane.showConfirmDialog(this, "Hapus " + id + "?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                proses("Deleting...", () -> dao.delete(id, idTrx));
            }
        });
        buttons[3].addActionListener(e -> proses("Loading...", () -> {}));
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) return;
            for (int i = 0; i < KOLOM.length; i++) fields[i].setText((String) model.getValueAt(r, i));
        });

        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        proses("Loading...", () -> {});
    }

    private String[] bacaForm() {
        String[] d = new String[KOLOM.length];
        for (int i = 0; i < d.length; i++) d[i] = fields[i].getText().trim();
        if (d[0].isEmpty() || d[5].isEmpty() || !d[1].matches("\\d{1,9}")) {
            JOptionPane.showMessageDialog(this, "ID Bayar dan ID Transaksi wajib diisi, Jumlah harus angka");
            return null;
        }
        return d;
    }

    // Disable tombol > label > DB di thread > invokeLater > GUI
    private void proses(String pesan, Tugas tugas) {
        for (JButton b : buttons) b.setEnabled(false);
        status.setText(pesan);
        new Thread(() -> {
            try {
                tugas.jalankan();
                List<String[]> data = dao.findAll();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (String[] row : data) model.addRow(row);
                    for (JTextField f : fields) f.setText("");
                    selesai("Selesai");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    selesai("Gagal");
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                });
            }
        }).start();
    }

    private void selesai(String pesan) {
        status.setText(pesan);
        for (JButton b : buttons) b.setEnabled(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PembayaranGUI().setVisible(true));
    }
}
