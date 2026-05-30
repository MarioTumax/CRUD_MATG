package main;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class Login extends JFrame {

    private JLabel lblTitulo, lblNombre, lblCorreo, lblContrasena;
    private JTextField txtNombre, txtCorreo, txtContrasena;
    private JButton btnGuardar, btnLimpiar;
    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;

    private Conexion conexion = new Conexion();

    public Login() {
        configurarVentana();
        agregarFormulario();
        agregarTabla();
        cargarUsuarios();
    }

    private void configurarVentana() {
        setTitle("Registro de Usuario");
        setSize(600, 510);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null);
    }

    private void agregarFormulario() {

        lblTitulo = new JLabel("Registro de Usuario");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTitulo.setBounds(190, 15, 240, 25);
        add(lblTitulo);

        lblNombre = new JLabel("Nombre:");
        lblNombre.setBounds(30, 60, 80, 25);
        add(lblNombre);

        txtNombre = new JTextField();
        txtNombre.setBounds(120, 60, 420, 25);
        add(txtNombre);

        lblCorreo = new JLabel("Correo:");
        lblCorreo.setBounds(30, 100, 80, 25);
        add(lblCorreo);

        txtCorreo = new JTextField();
        txtCorreo.setBounds(120, 100, 420, 25);
        add(txtCorreo);

        lblContrasena = new JLabel("Contraseña:");
        lblContrasena.setBounds(30, 140, 85, 25);
        add(lblContrasena);

        txtContrasena = new JTextField();
        txtContrasena.setBounds(120, 140, 420, 25);
        add(txtContrasena);

        btnGuardar = new JButton("Guardar");
        btnGuardar.setBounds(130, 185, 150, 30);
        btnGuardar.setBackground(new Color(33, 150, 83));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        add(btnGuardar);
        btnGuardar.addActionListener(e -> guardarUsuario());

        btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setBounds(310, 185, 150, 30);
        btnLimpiar.setBackground(new Color(200, 60, 60));
        btnLimpiar.setForeground(Color.WHITE);
        btnLimpiar.setFocusPainted(false);
        add(btnLimpiar);
        btnLimpiar.addActionListener(e -> limpiarCampos());

        JSeparator sep = new JSeparator();
        sep.setBounds(20, 230, 555, 2);
        add(sep);
    }

    private void agregarTabla() {

        JLabel lblTabla = new JLabel("Usuarios Registrados");
        lblTabla.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTabla.setBounds(20, 240, 200, 25);
        add(lblTabla);

        modeloTabla = new DefaultTableModel(
                new String[]{"ID", "Nombre", "Correo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        tablaUsuarios = new JTable(modeloTabla);
        tablaUsuarios.setRowHeight(22);

        JTableHeader header = tablaUsuarios.getTableHeader();
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 12));

        tablaUsuarios.getColumnModel().getColumn(0).setPreferredWidth(40);
        tablaUsuarios.getColumnModel().getColumn(1).setPreferredWidth(200);
        tablaUsuarios.getColumnModel().getColumn(2).setPreferredWidth(280);

        JScrollPane scroll = new JScrollPane(tablaUsuarios);
        scroll.setBounds(20, 270, 555, 195);
        add(scroll);
    }

    private void cargarUsuarios() {
        modeloTabla.setRowCount(0);
        String sql = "SELECT id, nombre, correo FROM usuarios";
        try (Connection conn = conexion.getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                modeloTabla.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("correo")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar usuarios:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardarUsuario() {
        String nombre = txtNombre.getText().trim();
        String correo = txtCorreo.getText().trim();
        String contrasena = txtContrasena.getText().trim();

        if (nombre.isEmpty() || correo.isEmpty() || contrasena.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Por favor, complete todos los campos.",
                    "Campos vacíos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "INSERT INTO usuarios (nombre, correo, contrasena) VALUES (?, ?, ?)";
        try (Connection conn = conexion.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, correo);
            ps.setString(3, contrasena);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this,
                    "Usuario guardado correctamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarCampos();
            cargarUsuarios();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al guardar:\n" + ex.getMessage(),
                    "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarCampos() {
        txtNombre.setText("");
        txtCorreo.setText("");
        txtContrasena.setText("");
        txtNombre.requestFocus();
    }
}
