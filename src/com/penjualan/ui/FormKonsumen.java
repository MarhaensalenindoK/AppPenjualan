package com.penjualan.ui;

import com.penjualan.db.QueryKonsumen;
import com.penjualan.model.Konsumen;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormKonsumen extends JDialog {

    private JTextField txtNama, txtTelepon, txtAlamat, txtEmail, txtCari;
    private JButton btnSimpan, btnUpdate, btnHapus, btnReset, btnCari;
    private JTable tabel;
    private DefaultTableModel modelTabel;
    private int selectedId = -1;

    public FormKonsumen(Frame parent) {
        super(parent, "Kelola Konsumen", true);
        setSize(880, 580);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(8, 8));

        add(buatPanelForm(),  BorderLayout.NORTH);
        add(buatPanelTabel(), BorderLayout.CENTER);

        muatData(QueryKonsumen.getAll());
        setVisible(false);
    }

    // ---------------------------------------------------------------
    //  Panel Form Input
    // ---------------------------------------------------------------
    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Data Konsumen"));
        panel.setBackground(new Color(250, 252, 255));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill   = GridBagConstraints.HORIZONTAL;

        txtNama    = new JTextField(20);
        txtTelepon = new JTextField(15);
        txtAlamat  = new JTextField(30);
        txtEmail   = new JTextField(25);
        txtCari    = new JTextField(20);

        String[] labels = {"Nama *", "Telepon", "Alamat", "Email"};
        JTextField[] fields = {txtNama, txtTelepon, txtAlamat, txtEmail};

        for (int i = 0; i < labels.length; i++) {
            g.gridx = (i % 2) * 2; g.gridy = i / 2;
            g.weightx = 0;
            panel.add(new JLabel(labels[i]), g);
            g.gridx++;
            g.weightx = 1;
            panel.add(fields[i], g);
        }

        // Baris tombol
        btnSimpan = tombol("Simpan",  new Color(40, 160, 80));
        btnUpdate = tombol("Update",  new Color(210, 160, 0));
        btnHapus  = tombol("Hapus",   new Color(200, 50, 50));
        btnReset  = tombol("Reset",   Color.GRAY);
        btnCari   = tombol("Cari",    new Color(30, 130, 200));
        setTombolState(btnUpdate, false);
        setTombolState(btnHapus, false);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(btnSimpan);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnHapus);
        btnPanel.add(btnReset);
        btnPanel.add(new JLabel("  Cari:"));
        btnPanel.add(txtCari);
        btnPanel.add(btnCari);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 4; g.weightx = 1;
        panel.add(btnPanel, g);

        // Events
        btnSimpan.addActionListener(e -> aksiSimpan());
        btnUpdate.addActionListener(e -> aksiUpdate());
        btnHapus.addActionListener(e  -> aksiHapus());
        btnReset.addActionListener(e  -> reset());
        btnCari.addActionListener(e   -> aksiCari());

        return panel;
    }

    // ---------------------------------------------------------------
    //  Panel Tabel
    // ---------------------------------------------------------------
    private JScrollPane buatPanelTabel() {
        String[] kolom = {"ID", "Nama", "Telepon", "Alamat", "Email"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(modelTabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(0).setMaxWidth(50);
        tabel.getTableHeader().setBackground(new Color(30, 80, 160));
        tabel.getTableHeader().setForeground(Color.WHITE);
        tabel.setRowHeight(24);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabel.getSelectedRow() >= 0) {
                int row = tabel.getSelectedRow();
                selectedId = (int) modelTabel.getValueAt(row, 0);
                txtNama.setText(modelTabel.getValueAt(row, 1).toString());
                txtTelepon.setText(modelTabel.getValueAt(row, 2).toString());
                txtAlamat.setText(modelTabel.getValueAt(row, 3).toString());
                txtEmail.setText(modelTabel.getValueAt(row, 4).toString());
                setTombolState(btnUpdate, true);
                setTombolState(btnHapus, true);
                setTombolState(btnSimpan, false);
            }
        });

        return new JScrollPane(tabel);
    }

    // ---------------------------------------------------------------
    //  Aksi CRUD
    // ---------------------------------------------------------------
    private void aksiSimpan() {
        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Konsumen k = new Konsumen(0, txtNama.getText().trim(),
            txtTelepon.getText().trim(), txtAlamat.getText().trim(), txtEmail.getText().trim());
        if (QueryKonsumen.simpan(k)) {
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan.");
            reset();
            muatData(QueryKonsumen.getAll());
        }
    }

    private void aksiUpdate() {
        if (selectedId < 0) return;
        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Konsumen k = new Konsumen(selectedId, txtNama.getText().trim(),
            txtTelepon.getText().trim(), txtAlamat.getText().trim(), txtEmail.getText().trim());
        if (QueryKonsumen.update(k)) {
            JOptionPane.showMessageDialog(this, "Data berhasil diperbarui.");
            reset();
            muatData(QueryKonsumen.getAll());
        }
    }

    private void aksiHapus() {
        if (selectedId < 0) return;
        int ok = JOptionPane.showConfirmDialog(this,
            "Hapus data konsumen ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            if (QueryKonsumen.hapus(selectedId)) {
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus.");
                reset();
                muatData(QueryKonsumen.getAll());
            }
        }
    }

    private void aksiCari() {
        String keyword = txtCari.getText().trim();
        muatData(keyword.isEmpty() ? QueryKonsumen.getAll() : QueryKonsumen.cari(keyword));
    }

    // ---------------------------------------------------------------
    //  Helpers
    // ---------------------------------------------------------------
    private void muatData(ArrayList<Konsumen> list) {
        modelTabel.setRowCount(0);
        for (Konsumen k : list) {
            modelTabel.addRow(new Object[]{k.getId(), k.getNama(), k.getTelepon(), k.getAlamat(), k.getEmail()});
        }
    }

    private void reset() {
        selectedId = -1;
        txtNama.setText(""); txtTelepon.setText(""); txtAlamat.setText(""); txtEmail.setText("");
        txtCari.setText("");
        tabel.clearSelection();
        setTombolState(btnSimpan, true);
        setTombolState(btnUpdate, false);
        setTombolState(btnHapus, false);
        muatData(QueryKonsumen.getAll());
    }

    private JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty("warna", warna);
        return b;
    }

    private void setTombolState(JButton btn, boolean aktif) {
        btn.setEnabled(aktif);
        Color w = (Color) btn.getClientProperty("warna");
        if (w != null) btn.setBackground(aktif ? w : w.darker());
    }
}
