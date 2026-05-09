package com.penjualan.ui;

import com.penjualan.db.QueryBarang;
import com.penjualan.db.QueryDistributor;
import com.penjualan.model.Barang;
import com.penjualan.model.Distributor;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormBarang extends JDialog {

    private JTextField txtKode, txtNama, txtHargaBeli, txtHargaJual, txtStok, txtCari;
    private JComboBox<Distributor> cboDistributor;
    private JButton btnSimpan, btnUpdate, btnHapus, btnReset, btnCari;
    private JTable tabel;
    private DefaultTableModel modelTabel;
    private int selectedId = -1;

    public FormBarang(Frame parent) {
        super(parent, "Kelola Barang", true);
        setSize(960, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(8, 8));

        add(buatPanelForm(),  BorderLayout.NORTH);
        add(buatPanelTabel(), BorderLayout.CENTER);

        muatData(QueryBarang.getAll());
        setVisible(false);
    }

    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Data Barang"));
        panel.setBackground(new Color(255, 252, 245));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        txtKode       = new JTextField(12);
        txtNama       = new JTextField(25);
        txtHargaBeli  = new JTextField(12);
        txtHargaJual  = new JTextField(12);
        txtStok       = new JTextField(8);
        txtCari       = new JTextField(18);
        cboDistributor = new JComboBox<>();
        isiDistributor();

        Object[][] rows = {
            {"Kode Barang *", txtKode,      "Nama Barang *", txtNama},
            {"Harga Beli",    txtHargaBeli, "Harga Jual",    txtHargaJual},
            {"Stok",          txtStok,      "Distributor",   cboDistributor},
        };

        for (int r = 0; r < rows.length; r++) {
            for (int col = 0; col < 4; col += 2) {
                g.gridx = col; g.gridy = r; g.weightx = 0;
                panel.add(new JLabel(rows[r][col].toString()), g);
                g.gridx = col + 1; g.weightx = 1;
                panel.add((Component) rows[r][col + 1], g);
            }
        }

        btnSimpan = tombol("Simpan",  new Color(40, 160, 80));
        btnUpdate = tombol("Update",  new Color(210, 160, 0));
        btnHapus  = tombol("Hapus",   new Color(200, 50, 50));
        btnReset  = tombol("Reset",   Color.GRAY);
        btnCari   = tombol("Cari",    new Color(30, 130, 200));
        setTombolState(btnUpdate, false);
        setTombolState(btnHapus, false);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(btnSimpan); btnPanel.add(btnUpdate); btnPanel.add(btnHapus); btnPanel.add(btnReset);
        btnPanel.add(new JLabel("  Cari:")); btnPanel.add(txtCari); btnPanel.add(btnCari);

        g.gridx = 0; g.gridy = 3; g.gridwidth = 4; g.weightx = 1;
        panel.add(btnPanel, g);

        btnSimpan.addActionListener(e -> aksiSimpan());
        btnUpdate.addActionListener(e -> aksiUpdate());
        btnHapus.addActionListener(e  -> aksiHapus());
        btnReset.addActionListener(e  -> reset());
        btnCari.addActionListener(e   -> aksiCari());

        return panel;
    }

    private JScrollPane buatPanelTabel() {
        String[] kolom = {"ID", "Kode", "Nama Barang", "Harga Beli", "Harga Jual", "Stok", "Distributor"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(modelTabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(0).setMaxWidth(45);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabel.getColumnModel().getColumn(5).setMaxWidth(60);
        tabel.getTableHeader().setBackground(new Color(160, 100, 20));
        tabel.getTableHeader().setForeground(Color.WHITE);
        tabel.setRowHeight(24);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabel.getSelectedRow() >= 0) {
                int row = tabel.getSelectedRow();
                selectedId = (int) modelTabel.getValueAt(row, 0);
                txtKode.setText(modelTabel.getValueAt(row, 1).toString());
                txtNama.setText(modelTabel.getValueAt(row, 2).toString());
                txtHargaBeli.setText(modelTabel.getValueAt(row, 3).toString());
                txtHargaJual.setText(modelTabel.getValueAt(row, 4).toString());
                txtStok.setText(modelTabel.getValueAt(row, 5).toString());
                // pilih distributor di combobox
                String namaDistr = modelTabel.getValueAt(row, 6).toString();
                for (int i = 0; i < cboDistributor.getItemCount(); i++) {
                    if (cboDistributor.getItemAt(i).getNama().equals(namaDistr)) {
                        cboDistributor.setSelectedIndex(i);
                        break;
                    }
                }
                setTombolState(btnUpdate, true); setTombolState(btnHapus, true); setTombolState(btnSimpan, false);
            }
        });

        return new JScrollPane(tabel);
    }

    private void aksiSimpan() {
        if (!validasi()) return;
        Barang b = formKeBarang(0);
        if (QueryBarang.simpan(b)) {
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan.");
            reset(); muatData(QueryBarang.getAll());
        }
    }

    private void aksiUpdate() {
        if (selectedId < 0 || !validasi()) return;
        Barang b = formKeBarang(selectedId);
        if (QueryBarang.update(b)) {
            JOptionPane.showMessageDialog(this, "Data berhasil diperbarui.");
            reset(); muatData(QueryBarang.getAll());
        }
    }

    private void aksiHapus() {
        if (selectedId < 0) return;
        int ok = JOptionPane.showConfirmDialog(this, "Hapus barang ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION && QueryBarang.hapus(selectedId)) {
            JOptionPane.showMessageDialog(this, "Data berhasil dihapus.");
            reset(); muatData(QueryBarang.getAll());
        }
    }

    private void aksiCari() {
        String kw = txtCari.getText().trim();
        muatData(kw.isEmpty() ? QueryBarang.getAll() : QueryBarang.cari(kw));
    }

    private boolean validasi() {
        if (txtKode.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode dan Nama Barang wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            Double.parseDouble(txtHargaBeli.getText().trim().isEmpty() ? "0" : txtHargaBeli.getText().trim());
            Double.parseDouble(txtHargaJual.getText().trim().isEmpty() ? "0" : txtHargaJual.getText().trim());
            Integer.parseInt(txtStok.getText().trim().isEmpty() ? "0" : txtStok.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga dan Stok harus berupa angka!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private Barang formKeBarang(int id) {
        Distributor d = (Distributor) cboDistributor.getSelectedItem();
        return new Barang(id,
            txtKode.getText().trim(),
            txtNama.getText().trim(),
            Double.parseDouble(txtHargaBeli.getText().trim().isEmpty() ? "0" : txtHargaBeli.getText().trim()),
            Double.parseDouble(txtHargaJual.getText().trim().isEmpty() ? "0" : txtHargaJual.getText().trim()),
            Integer.parseInt(txtStok.getText().trim().isEmpty() ? "0" : txtStok.getText().trim()),
            d != null ? d.getId() : 0,
            d != null ? d.getNama() : ""
        );
    }

    private void isiDistributor() {
        cboDistributor.removeAllItems();
        for (Distributor d : QueryDistributor.getAll()) cboDistributor.addItem(d);
    }

    private void muatData(ArrayList<Barang> list) {
        modelTabel.setRowCount(0);
        for (Barang b : list)
            modelTabel.addRow(new Object[]{
                b.getId(), b.getKodeBarang(), b.getNamaBarang(),
                b.getHargaBeli(), b.getHargaJual(), b.getStok(), b.getNamaDistributor()
            });
    }

    private void reset() {
        selectedId = -1;
        txtKode.setText(""); txtNama.setText(""); txtHargaBeli.setText("");
        txtHargaJual.setText(""); txtStok.setText(""); txtCari.setText("");
        isiDistributor(); tabel.clearSelection();
        setTombolState(btnSimpan, true); setTombolState(btnUpdate, false); setTombolState(btnHapus, false);
        muatData(QueryBarang.getAll());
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
