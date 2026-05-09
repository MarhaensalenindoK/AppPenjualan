package com.penjualan.ui;

import com.penjualan.db.DBConnection;
import java.awt.*;
import javax.swing.*;

public class FormMenu extends JFrame {

    public FormMenu() {
        setTitle("Aplikasi Penjualan — " + DBConnection.getEnvironment().toUpperCase());
        setSize(480, 360);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 248, 255));

        // Header
        JLabel lblJudul = new JLabel("APLIKASI PENJUALAN", SwingConstants.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblJudul.setForeground(new Color(30, 60, 120));
        lblJudul.setBorder(BorderFactory.createEmptyBorder(30, 0, 10, 0));

        JLabel lblSub = new JLabel("Pilih menu yang tersedia", SwingConstants.CENTER);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSub.setForeground(Color.GRAY);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.add(lblJudul, BorderLayout.NORTH);
        headerPanel.add(lblSub,   BorderLayout.CENTER);

        // Tombol-tombol menu
        JButton btnKonsumen    = buatTombol("Kelola Konsumen",    new Color(30, 130, 200));
        JButton btnDistributor = buatTombol("Kelola Distributor", new Color(60, 160, 80));
        JButton btnBarang      = buatTombol("Kelola Barang",      new Color(200, 140, 30));
        JButton btnTransaksi   = buatTombol("Transaksi Penjualan",new Color(140, 60, 200));
        JButton btnKeluar      = buatTombol("Keluar",             new Color(200, 50, 50));

        JPanel btnPanel = new JPanel(new GridLayout(5, 1, 8, 8));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(20, 60, 40, 60));
        btnPanel.add(btnKonsumen);
        btnPanel.add(btnDistributor);
        btnPanel.add(btnBarang);
        btnPanel.add(btnTransaksi);
        btnPanel.add(btnKeluar);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(btnPanel,    BorderLayout.CENTER);
        add(panel);

        btnKonsumen.addActionListener(e    -> new FormKonsumen(this).setVisible(true));
        btnDistributor.addActionListener(e -> new FormDistributor(this).setVisible(true));
        btnBarang.addActionListener(e      -> new FormBarang(this).setVisible(true));
        btnTransaksi.addActionListener(e   -> new FormTransaksiPenjualan(this).setVisible(true));
        btnKeluar.addActionListener(e -> {
            int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin keluar?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (konfirmasi == JOptionPane.YES_OPTION) System.exit(0);
        });

        setVisible(true);
    }

    private JButton buatTombol(String teks, Color warna) {
        JButton btn = new JButton(teks);
        btn.setBackground(warna);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
