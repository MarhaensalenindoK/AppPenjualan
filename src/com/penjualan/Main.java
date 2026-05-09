package com.penjualan;

import com.penjualan.ui.FormMenu;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormMenu());
    }
}
