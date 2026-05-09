package com.penjualan.ui;

import com.penjualan.db.QueryBarang;
import com.penjualan.db.QueryKonsumen;
import com.penjualan.db.QueryTransaksiPenjualan;
import com.penjualan.model.Barang;
import com.penjualan.model.DetailTransaksi;
import com.penjualan.model.Konsumen;
import com.penjualan.model.TransaksiPenjualan;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormTransaksiPenjualan extends JDialog {

    // Header controls
    private JTextField txtNomor, txtTanggal, txtKeterangan, txtCari;
    private JComboBox<Konsumen> cboKonsumen;
    private JLabel lblTotal;

    // Detail controls
    private JComboBox<Barang> cboBarang;
    private JTextField txtJumlah, txtHargaSatuan;
    private JButton btnTambahItem, btnHapusItem;

    // Buttons
    private JButton btnSimpan, btnUpdate, btnHapus, btnReset, btnCari;

    // Main transaction table
    private JTable tabelTrx;
    private DefaultTableModel modelTrx;

    // Detail table (items in current transaction)
    private JTable tabelDetail;
    private DefaultTableModel modelDetail;

    private int selectedTrxId = -1;
    private final NumberFormat nf = NumberFormat.getInstance(new Locale("id","ID"));

    public FormTransaksiPenjualan(Frame parent) {
        super(parent, "Transaksi Penjualan", true);
        setSize(1050, 700);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(6, 6));

        add(buatPanelHeader(),    BorderLayout.NORTH);
        add(buatPanelTengah(),    BorderLayout.CENTER);
        add(buatPanelTrx(),       BorderLayout.SOUTH);

        reset();
        setVisible(false);
    }

    // ================================================================
    //  PANEL HEADER — nomor, tanggal, konsumen, keterangan
    // ================================================================
    private JPanel buatPanelHeader() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Header Transaksi"));
        panel.setBackground(new Color(248, 245, 255));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 8, 4, 8); g.fill = GridBagConstraints.HORIZONTAL;

        txtNomor     = new JTextField(16); txtNomor.setEditable(false);
        txtTanggal   = new JTextField(10);
        txtKeterangan= new JTextField(30);
        cboKonsumen  = new JComboBox<>(); isiKonsumen();

        Object[][] baris = {
            {"No. Transaksi", txtNomor,   "Tanggal (YYYY-MM-DD)", txtTanggal},
            {"Konsumen",      cboKonsumen,"Keterangan",           txtKeterangan},
        };
        for (int r = 0; r < baris.length; r++) {
            for (int c = 0; c < 4; c += 2) {
                g.gridx = c; g.gridy = r; g.weightx = 0;
                panel.add(new JLabel(baris[r][c].toString()), g);
                g.gridx = c + 1; g.weightx = 1;
                panel.add((Component) baris[r][c + 1], g);
            }
        }

        // Tombol aksi utama + total
        btnSimpan = tombol("Simpan",  new Color(40,160,80));
        btnUpdate = tombol("Update",  new Color(210,160,0));
        btnHapus  = tombol("Hapus",   new Color(200,50,50));
        btnReset  = tombol("Reset",   Color.GRAY);
        btnCari   = tombol("Cari",    new Color(30,130,200));
        txtCari   = new JTextField(16);
        lblTotal  = new JLabel("Total: Rp 0", SwingConstants.RIGHT);
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTotal.setForeground(new Color(30, 80, 160));
        setTombolState(btnUpdate, false); setTombolState(btnHapus, false);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(btnSimpan); btnPanel.add(btnUpdate); btnPanel.add(btnHapus); btnPanel.add(btnReset);
        btnPanel.add(new JLabel("  Cari:")); btnPanel.add(txtCari); btnPanel.add(btnCari);
        btnPanel.add(Box.createHorizontalStrut(20)); btnPanel.add(lblTotal);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 4; g.weightx = 1;
        panel.add(btnPanel, g);

        btnSimpan.addActionListener(e -> aksiSimpan());
        btnUpdate.addActionListener(e -> aksiUpdate());
        btnHapus.addActionListener(e  -> aksiHapus());
        btnReset.addActionListener(e  -> reset());
        btnCari.addActionListener(e   -> aksiCari());

        return panel;
    }

    // ================================================================
    //  PANEL TENGAH — tabel detail + form tambah item
    // ================================================================
    private JSplitPane buatPanelTengah() {
        // -- Form tambah item --
        JPanel panelItem = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panelItem.setBorder(BorderFactory.createTitledBorder("Item Transaksi"));
        panelItem.setBackground(new Color(245, 248, 255));

        txtJumlah      = new JTextField("1", 5);
        txtHargaSatuan = new JTextField(10);
        cboBarang      = new JComboBox<>(); isiBarang();
        btnTambahItem  = tombol("+ Tambah Item", new Color(30, 130, 200));
        btnHapusItem   = tombol("- Hapus Item",  new Color(200, 50, 50));
        setTombolState(btnHapusItem, false);

        // auto-isi harga saat barang dipilih
        cboBarang.addActionListener(e -> {
            Barang b = (Barang) cboBarang.getSelectedItem();
            if (b != null) txtHargaSatuan.setText(String.valueOf(b.getHargaJual()));
        });

        panelItem.add(new JLabel("Barang:")); panelItem.add(cboBarang);
        panelItem.add(new JLabel("Jumlah:")); panelItem.add(txtJumlah);
        panelItem.add(new JLabel("Harga Satuan:")); panelItem.add(txtHargaSatuan);
        panelItem.add(btnTambahItem); panelItem.add(btnHapusItem);

        // -- Tabel detail --
        String[] kolom = {"ID Barang", "Kode", "Nama Barang", "Jumlah", "Harga Satuan", "Subtotal"};
        modelDetail = new DefaultTableModel(kolom, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelDetail = new JTable(modelDetail);
        tabelDetail.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelDetail.getColumnModel().getColumn(0).setMaxWidth(0); // hidden ID
        tabelDetail.getColumnModel().getColumn(0).setMinWidth(0);
        tabelDetail.getColumnModel().getColumn(0).setWidth(0);
        tabelDetail.getTableHeader().setBackground(new Color(80, 60, 160));
        tabelDetail.getTableHeader().setForeground(Color.WHITE);
        tabelDetail.setRowHeight(22);

        tabelDetail.getSelectionModel().addListSelectionListener(e -> {
            setTombolState(btnHapusItem, !e.getValueIsAdjusting() && tabelDetail.getSelectedRow() >= 0);
        });

        JPanel detailPanel = new JPanel(new BorderLayout(4, 4));
        detailPanel.add(panelItem, BorderLayout.NORTH);
        detailPanel.add(new JScrollPane(tabelDetail), BorderLayout.CENTER);

        btnTambahItem.addActionListener(e -> aksiTambahItem());
        btnHapusItem.addActionListener(e  -> aksiHapusItem());

        // -- Tabel transaksi (list semua) --
        String[] kolomTrx = {"ID", "No. Transaksi", "Tanggal", "Konsumen", "Total"};
        modelTrx = new DefaultTableModel(kolomTrx, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelTrx = new JTable(modelTrx);
        tabelTrx.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelTrx.getColumnModel().getColumn(0).setMaxWidth(50);
        tabelTrx.getTableHeader().setBackground(new Color(80, 60, 160));
        tabelTrx.getTableHeader().setForeground(Color.WHITE);
        tabelTrx.setRowHeight(22);

        tabelTrx.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabelTrx.getSelectedRow() >= 0) {
                int row = tabelTrx.getSelectedRow();
                selectedTrxId = (int) modelTrx.getValueAt(row, 0);
                isiFormDariTrx(selectedTrxId);
                setTombolState(btnUpdate, true); setTombolState(btnHapus, true); setTombolState(btnSimpan, false);
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            detailPanel, new JScrollPane(tabelTrx));
        split.setDividerLocation(280);
        return split;
    }

    private JPanel buatPanelTrx() { return new JPanel(); } // placeholder (split pane di CENTER)

    // ================================================================
    //  Aksi CRUD
    // ================================================================
    private void aksiTambahItem() {
        Barang b = (Barang) cboBarang.getSelectedItem();
        if (b == null) return;
        try {
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            double harga = Double.parseDouble(txtHargaSatuan.getText().trim());
            if (jumlah <= 0) { JOptionPane.showMessageDialog(this, "Jumlah harus > 0"); return; }
            if (jumlah > b.getStok()) {
                JOptionPane.showMessageDialog(this, "Stok tidak mencukupi! Stok tersedia: " + b.getStok());
                return;
            }
            double subtotal = jumlah * harga;
            modelDetail.addRow(new Object[]{
                b.getId(), b.getKodeBarang(), b.getNamaBarang(), jumlah, harga, subtotal
            });
            perbaruiTotal();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah dan harga harus angka!", "Validasi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiHapusItem() {
        int row = tabelDetail.getSelectedRow();
        if (row >= 0) { modelDetail.removeRow(row); perbaruiTotal(); }
    }

    private void aksiSimpan() {
        TransaksiPenjualan trx = formKeTransaksi();
        if (trx == null) return;
        if (QueryTransaksiPenjualan.simpan(trx)) {
            JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan.");
            reset();
        }
    }

    private void aksiUpdate() {
        if (selectedTrxId < 0) return;
        TransaksiPenjualan trx = formKeTransaksi();
        if (trx == null) return;
        trx.setId(selectedTrxId);
        if (QueryTransaksiPenjualan.update(trx)) {
            JOptionPane.showMessageDialog(this, "Transaksi berhasil diperbarui.");
            reset();
        }
    }

    private void aksiHapus() {
        if (selectedTrxId < 0) return;
        int ok = JOptionPane.showConfirmDialog(this,
            "Hapus transaksi ini? Stok barang akan dikembalikan.", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION && QueryTransaksiPenjualan.hapus(selectedTrxId)) {
            JOptionPane.showMessageDialog(this, "Transaksi berhasil dihapus.");
            reset();
        }
    }

    private void aksiCari() {
        String kw = txtCari.getText().trim();
        muatTabelTrx(kw.isEmpty() ? QueryTransaksiPenjualan.getAll() : QueryTransaksiPenjualan.cari(kw));
    }

    // ================================================================
    //  Helpers
    // ================================================================
    private TransaksiPenjualan formKeTransaksi() {
        if (txtTanggal.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tanggal wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (modelDetail.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tambahkan minimal satu item!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        Konsumen k = (Konsumen) cboKonsumen.getSelectedItem();
        TransaksiPenjualan trx = new TransaksiPenjualan();
        trx.setNomorTransaksi(txtNomor.getText().trim());
        trx.setTanggal(txtTanggal.getText().trim());
        trx.setIdKonsumen(k != null ? k.getId() : 0);
        trx.setKeterangan(txtKeterangan.getText().trim());

        for (int i = 0; i < modelDetail.getRowCount(); i++) {
            DetailTransaksi d = new DetailTransaksi();
            d.setIdBarang((int) modelDetail.getValueAt(i, 0));
            d.setKodeBarang(modelDetail.getValueAt(i, 1).toString());
            d.setNamaBarang(modelDetail.getValueAt(i, 2).toString());
            d.setJumlah((int) modelDetail.getValueAt(i, 3));
            d.setHargaSatuan((double) modelDetail.getValueAt(i, 4));
            d.setSubtotal((double) modelDetail.getValueAt(i, 5));
            trx.addDetail(d);
        }
        trx.hitungTotal();
        return trx;
    }

    private void isiFormDariTrx(int id) {
        TransaksiPenjualan trx = QueryTransaksiPenjualan.getById(id);
        if (trx == null) return;
        txtNomor.setText(trx.getNomorTransaksi());
        txtTanggal.setText(trx.getTanggal());
        txtKeterangan.setText(trx.getKeterangan());
        for (int i = 0; i < cboKonsumen.getItemCount(); i++) {
            if (cboKonsumen.getItemAt(i).getId() == trx.getIdKonsumen()) {
                cboKonsumen.setSelectedIndex(i); break;
            }
        }
        modelDetail.setRowCount(0);
        for (DetailTransaksi d : trx.getDetails()) {
            modelDetail.addRow(new Object[]{
                d.getIdBarang(), d.getKodeBarang(), d.getNamaBarang(),
                d.getJumlah(), d.getHargaSatuan(), d.getSubtotal()
            });
        }
        perbaruiTotal();
    }

    private void perbaruiTotal() {
        double total = 0;
        for (int i = 0; i < modelDetail.getRowCount(); i++)
            total += (double) modelDetail.getValueAt(i, 5);
        lblTotal.setText("Total: Rp " + nf.format(total));
    }

    private void muatTabelTrx(ArrayList<TransaksiPenjualan> list) {
        modelTrx.setRowCount(0);
        for (TransaksiPenjualan t : list)
            modelTrx.addRow(new Object[]{
                t.getId(), t.getNomorTransaksi(), t.getTanggal(),
                t.getNamaKonsumen(), "Rp " + nf.format(t.getTotalHarga())
            });
    }

    private void isiKonsumen() {
        cboKonsumen.removeAllItems();
        for (Konsumen k : QueryKonsumen.getAll()) cboKonsumen.addItem(k);
    }

    private void isiBarang() {
        cboBarang.removeAllItems();
        for (Barang b : QueryBarang.getAll()) cboBarang.addItem(b);
        // trigger isi harga satuan
        if (cboBarang.getItemCount() > 0) {
            Barang b = (Barang) cboBarang.getSelectedItem();
            if (b != null) txtHargaSatuan.setText(String.valueOf(b.getHargaJual()));
        }
    }

    private void reset() {
        selectedTrxId = -1;
        txtNomor.setText(QueryTransaksiPenjualan.generateNomor());
        txtTanggal.setText(LocalDate.now().toString());
        txtKeterangan.setText("");
        txtCari.setText("");
        txtJumlah.setText("1");
        modelDetail.setRowCount(0);
        isiKonsumen(); isiBarang();
        tabelTrx.clearSelection(); tabelDetail.clearSelection();
        lblTotal.setText("Total: Rp 0");
        setTombolState(btnSimpan, true); setTombolState(btnUpdate, false); setTombolState(btnHapus, false);
        muatTabelTrx(QueryTransaksiPenjualan.getAll());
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
