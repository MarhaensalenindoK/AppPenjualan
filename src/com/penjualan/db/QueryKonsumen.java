package com.penjualan.db;

import com.penjualan.model.Konsumen;
import java.sql.*;
import java.util.ArrayList;

public class QueryKonsumen {

    public static ArrayList<Konsumen> getAll() {
        ArrayList<Konsumen> list = new ArrayList<>();
        String sql = "SELECT * FROM konsumen ORDER BY nama";
        try (Connection conn = DBConnection.getConnection();
             Statement  stmt = conn.createStatement();
             ResultSet  rs   = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            showError(e);
        }
        return list;
    }

    public static ArrayList<Konsumen> cari(String keyword) {
        ArrayList<Konsumen> list = new ArrayList<>();
        String sql = "SELECT * FROM konsumen WHERE nama LIKE ? OR telepon LIKE ? ORDER BY nama";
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

    public static boolean simpan(Konsumen k) {
        String sql = "INSERT INTO konsumen (nama, telepon, alamat, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getNama());
            ps.setString(2, k.getTelepon());
            ps.setString(3, k.getAlamat());
            ps.setString(4, k.getEmail());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            showError(e);
            return false;
        }
    }

    public static boolean update(Konsumen k) {
        String sql = "UPDATE konsumen SET nama=?, telepon=?, alamat=?, email=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getNama());
            ps.setString(2, k.getTelepon());
            ps.setString(3, k.getAlamat());
            ps.setString(4, k.getEmail());
            ps.setInt(5, k.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            showError(e);
            return false;
        }
    }

    public static boolean hapus(int id) {
        String sql = "DELETE FROM konsumen WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            showError(e);
            return false;
        }
    }

    private static Konsumen map(ResultSet rs) throws SQLException {
        return new Konsumen(
            rs.getInt("id"),
            rs.getString("nama"),
            rs.getString("telepon"),
            rs.getString("alamat"),
            rs.getString("email")
        );
    }

    private static void showError(SQLException e) {
        javax.swing.JOptionPane.showMessageDialog(null,
            "Kesalahan database: " + e.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
}
