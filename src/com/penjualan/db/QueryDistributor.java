package com.penjualan.db;

import com.penjualan.model.Distributor;
import java.sql.*;
import java.util.ArrayList;

public class QueryDistributor {

    public static ArrayList<Distributor> getAll() {
        ArrayList<Distributor> list = new ArrayList<>();
        String sql = "SELECT * FROM distributor ORDER BY nama";
        try (Connection conn = DBConnection.getConnection();
             Statement  stmt = conn.createStatement();
             ResultSet  rs   = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            showError(e);
        }
        return list;
    }

    public static ArrayList<Distributor> cari(String keyword) {
        ArrayList<Distributor> list = new ArrayList<>();
        String sql = "SELECT * FROM distributor WHERE nama LIKE ? OR telepon LIKE ? ORDER BY nama";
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

    public static boolean simpan(Distributor d) {
        String sql = "INSERT INTO distributor (nama, telepon, alamat, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getNama());
            ps.setString(2, d.getTelepon());
            ps.setString(3, d.getAlamat());
            ps.setString(4, d.getEmail());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            showError(e);
            return false;
        }
    }

    public static boolean update(Distributor d) {
        String sql = "UPDATE distributor SET nama=?, telepon=?, alamat=?, email=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getNama());
            ps.setString(2, d.getTelepon());
            ps.setString(3, d.getAlamat());
            ps.setString(4, d.getEmail());
            ps.setInt(5, d.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            showError(e);
            return false;
        }
    }

    public static boolean hapus(int id) {
        String sql = "DELETE FROM distributor WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            showError(e);
            return false;
        }
    }

    private static Distributor map(ResultSet rs) throws SQLException {
        return new Distributor(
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
