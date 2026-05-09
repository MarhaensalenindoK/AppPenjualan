package com.penjualan.db;

import com.penjualan.model.Barang;
import java.sql.*;
import java.util.ArrayList;

public class QueryBarang {

    private static final String SELECT_BASE =
        "SELECT b.*, COALESCE(d.nama,'') AS nama_distributor " +
        "FROM barang b LEFT JOIN distributor d ON b.id_distributor = d.id ";

    public static ArrayList<Barang> getAll() {
        ArrayList<Barang> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs= stmt.executeQuery(SELECT_BASE + "ORDER BY b.nama_barang")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            showError(e);
        }
        return list;
    }

    public static ArrayList<Barang> cari(String keyword) {
        ArrayList<Barang> list = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE b.nama_barang LIKE ? OR b.kode_barang LIKE ? ORDER BY b.nama_barang";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            showError(e);
        }
        return list;
    }

    public static Barang getByKode(String kode) {
        String sql = SELECT_BASE + "WHERE b.kode_barang = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            showError(e);
        }
        return null;
    }

    public static boolean simpan(Barang b) {
        String sql = "INSERT INTO barang (kode_barang, nama_barang, harga_beli, harga_jual, stok, id_distributor) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getKodeBarang());
            ps.setString(2, b.getNamaBarang());
            ps.setDouble(3, b.getHargaBeli());
            ps.setDouble(4, b.getHargaJual());
            ps.setInt(5, b.getStok());
            if (b.getIdDistributor() > 0) ps.setInt(6, b.getIdDistributor());
            else ps.setNull(6, Types.INTEGER);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            showError(e);
            return false;
        }
    }

    public static boolean update(Barang b) {
        String sql = "UPDATE barang SET kode_barang=?, nama_barang=?, harga_beli=?, harga_jual=?, stok=?, id_distributor=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getKodeBarang());
            ps.setString(2, b.getNamaBarang());
            ps.setDouble(3, b.getHargaBeli());
            ps.setDouble(4, b.getHargaJual());
            ps.setInt(5, b.getStok());
            if (b.getIdDistributor() > 0) ps.setInt(6, b.getIdDistributor());
            else ps.setNull(6, Types.INTEGER);
            ps.setInt(7, b.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            showError(e);
            return false;
        }
    }

    public static boolean updateStok(int idBarang, int selisih, Connection conn) throws SQLException {
        String sql = "UPDATE barang SET stok = stok + ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selisih);
            ps.setInt(2, idBarang);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean hapus(int id) {
        String sql = "DELETE FROM barang WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            showError(e);
            return false;
        }
    }

    private static Barang map(ResultSet rs) throws SQLException {
        return new Barang(
            rs.getInt("id"),
            rs.getString("kode_barang"),
            rs.getString("nama_barang"),
            rs.getDouble("harga_beli"),
            rs.getDouble("harga_jual"),
            rs.getInt("stok"),
            rs.getInt("id_distributor"),
            rs.getString("nama_distributor")
        );
    }

    private static void showError(SQLException e) {
        javax.swing.JOptionPane.showMessageDialog(null,
            "Kesalahan database: " + e.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
}
