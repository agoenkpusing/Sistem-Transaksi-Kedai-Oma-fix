package com.kedaioma;

import com.kedaioma.view.Login;
import javax.swing.SwingUtilities;

/** Titik masuk aplikasi Sistem Transaksi Kedai Oma. */
public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }
}
