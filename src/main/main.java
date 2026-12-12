package main;
import javax.swing.SwingUtilities;


import Login.Login;

public class main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->{
            new Login().setVisible(true);
        });
    }
}