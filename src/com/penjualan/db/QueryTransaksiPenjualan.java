package com.penjualan.db;

import com.penjualan.model.DetailTransaksi;
import com.penjualan.model.TransaksiPenjualan;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class QueryTransaksiPenjualan {

    private static final String SELECT_HEADER =
        "SELECT t.*, COALESCE(k.nama,'') AS nama_konsumen " +
        "FROM transaksi_penjualan t LEFT JOIN konsumen k ON t.id_konsumen = k.id ";

    // ------------------------------------------------------------------
    //  Baca semua transaksi (tanpa detail)
    // ------------------------------------------------------------------
    public static ArrayList<TransaksiPenjualan> getAll() {
        ArrayList<TransaksiPenjualan> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement  stmt = conn.createStatement();
             ResultSet  rs   = stmt.executeQuery(SELECT_HEADER + "ORDER BY t.tanggal DESC, t.id DESC")) {
            while (rs.next()) list.add(mapHeader(rs));
        } catch (SQLException e) {
            showError(e);
        }
        return list;
    }

    public static ArrayList<TransaksiPenjualan> cari(String keyword) {
        ArrayList<TransaksiPenjualan> list = new ArrayList<>();
        String sql = SELECT_HEADER +
            "WHERE t.nomor_transaksi LIKE ? OR k.nama LIKE ? ORDER BY t.tanggal DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapHeader(rs));
            }
        } catch (SQLException e) {
            showError(e);
        }
        return list;
    }

    // ------------------------------------------------------------------
    //  Baca transaksi beserta detail-nya
    // ------------------------------------------------------------------
    public static TransaksiPenjualan getById(int id) {
        TransaksiPenjualan trx = null;
        try (Connection conn = DBConnection.getConnection()) {
            // load header
            try (PreparedStatement ps = conn.prepareStatement(SELECT_HEADER + "WHERE t.id = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) trx = mapHeader(rs);
                }
            }
            if (trx == null) return null;
            // load details
            String sqlDetail =
                "SELECT dt.*, b.kode_barang, b.nama_barang " +
                "FROM detail_transaksi dt JOIN barang b ON dt.id_barang = b.id " +
                "WHERE dt.id_transaksi = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) trx.addDetail(mapDetail(rs));
                }
            }
        } catch (SQLException e) {
            showError(e);
        }
        return trx;
    }

    // ------------------------------------------------------------------
    //  Simpan (INSERT header + details, kurangi stok)
    // ------------------------------------------------------------------
    public static boolean simpan(TransaksiPenjualan trx) {
        String sqlHeader = "INSERT INTO transaksi_penjualan " +
            "(nomor_transaksi, tanggal, id_konsumen, total_harga, keterangan) VALUES (?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_transaksi " +
            "(id_transaksi, id_barang, jumlah, harga_satuan, subtotal) VALUES (?, ?, ?, ?, ?)";

        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            conn.setAutoCommit(false);

            int idTransaksi;
            try (PreparedStatement ps = conn.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, trx.getNomorTransaksi());
                ps.setString(2, trx.getTanggal());
                ps.setInt(3, trx.getIdKonsumen());
                ps.setDouble(4, trx.getTotalHarga());
                ps.setString(5, trx.getKeterangan());
                ps.executeUpdate();
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    gk.next();
                    idTransaksi = gk.getInt(1);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                for (DetailTransaksi d : trx.getDetails()) {
                    ps.setInt(1, idTransaksi);
                    ps.setInt(2, d.getIdBarang());
                    ps.setInt(3, d.getJumlah());
                    ps.setDouble(4, d.getHargaSatuan());
                    ps.setDouble(5, d.getSubtotal());
                    ps.addBatch();
                    // kurangi stok
                    QueryBarang.updateStok(d.getIdBarang(), -d.getJumlah(), conn);
                }
                ps.executeBatch();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ignored) {}
            showError(e);
            return false;
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }

    // ------------------------------------------------------------------
    //  Update (update header, replace details, sesuaikan stok)
    // ------------------------------------------------------------------
    public static boolean update(TransaksiPenjualan trx) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            conn.setAutoCommit(false);

            // Ambil detail lama untuk kembalikan stok
            ArrayList<DetailTransaksi> detailLama = new ArrayList<>();
            String sqlOldDetail =
                "SELECT dt.*, b.kode_barang, b.nama_barang " +
                "FROM detail_transaksi dt JOIN barang b ON dt.id_barang = b.id " +
                "WHERE dt.id_transaksi = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlOldDetail)) {
                ps.setInt(1, trx.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) detailLama.add(mapDetail(rs));
                }
            }
            // Kembalikan stok lama
            for (DetailTransaksi d : detailLama) {
                QueryBarang.updateStok(d.getIdBarang(), d.getJumlah(), conn);
            }

            // Update header
            String sqlHeader = "UPDATE transaksi_penjualan SET " +
                "nomor_transaksi=?, tanggal=?, id_konsumen=?, total_harga=?, keterangan=? WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sqlHeader)) {
                ps.setString(1, trx.getNomorTransaksi());
                ps.setString(2, trx.getTanggal());
                ps.setInt(3, trx.getIdKonsumen());
                ps.setDouble(4, trx.getTotalHarga());
                ps.setString(5, trx.getKeterangan());
                ps.setInt(6, trx.getId());
                ps.executeUpdate();
            }

            // Hapus detail lama, masukkan detail baru
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM detail_transaksi WHERE id_transaksi=?")) {
                ps.setInt(1, trx.getId());
                ps.executeUpdate();
            }

            String sqlDetail = "INSERT INTO detail_transaksi " +
                "(id_transaksi, id_barang, jumlah, harga_satuan, subtotal) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                for (DetailTransaksi d : trx.getDetails()) {
                    ps.setInt(1, trx.getId());
                    ps.setInt(2, d.getIdBarang());
                    ps.setInt(3, d.getJumlah());
                    ps.setDouble(4, d.getHargaSatuan());
                    ps.setDouble(5, d.getSubtotal());
                    ps.addBatch();
                    QueryBarang.updateStok(d.getIdBarang(), -d.getJumlah(), conn);
                }
                ps.executeBatch();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ignored) {}
            showError(e);
            return false;
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }

    // ------------------------------------------------------------------
    //  Hapus (cascade detail, kembalikan stok)
    // ------------------------------------------------------------------
    public static boolean hapus(int id) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            conn.setAutoCommit(false);

            // Kembalikan stok dari detail
            String sqlDetail =
                "SELECT id_barang, jumlah FROM detail_transaksi WHERE id_transaksi=?";
            try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        QueryBarang.updateStok(rs.getInt("id_barang"), rs.getInt("jumlah"), conn);
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM transaksi_penjualan WHERE id=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ignored) {}
            showError(e);
            return false;
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }

    // ------------------------------------------------------------------
    //  Generate nomor transaksi otomatis: TRX-YYYYMMDD-XXX
    // ------------------------------------------------------------------
    public static String generateNomor() {
        String tanggal = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix  = "TRX-" + tanggal + "-";
        String sql = "SELECT COUNT(*) FROM transaksi_penjualan WHERE nomor_transaksi LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int urutan = rs.getInt(1) + 1;
                    return prefix + String.format("%03d", urutan);
                }
            }
        } catch (SQLException e) {
            showError(e);
        }
        return prefix + "001";
    }

    // ------------------------------------------------------------------
    //  Helpers
    // ------------------------------------------------------------------
    private static TransaksiPenjualan mapHeader(ResultSet rs) throws SQLException {
        return new TransaksiPenjualan(
            rs.getInt("id"),
            rs.getString("nomor_transaksi"),
            rs.getString("tanggal"),
            rs.getInt("id_konsumen"),
            rs.getString("nama_konsumen"),
            rs.getDouble("total_harga"),
            rs.getString("keterangan")
        );
    }

    private static DetailTransaksi mapDetail(ResultSet rs) throws SQLException {
        DetailTransaksi d = new DetailTransaksi(
            rs.getInt("id"),
            rs.getInt("id_transaksi"),
            rs.getInt("id_barang"),
            rs.getString("kode_barang"),
            rs.getString("nama_barang"),
            rs.getInt("jumlah"),
            rs.getDouble("harga_satuan")
        );
        d.setSubtotal(rs.getDouble("subtotal"));
        return d;
    }

    private static void showError(SQLException e) {
        javax.swing.JOptionPane.showMessageDialog(null,
            "Kesalahan database: " + e.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
}
