package main;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Verificar conexion antes de lanzar la ventana
        Conexion conexion = new Conexion();
        if (conexion.getConnection() != null) {
            SwingUtilities.invokeLater(() -> {
                Login ventana = new Login();
                ventana.setVisible(true);
            });
        }
    }
}