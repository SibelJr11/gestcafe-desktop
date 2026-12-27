package vista;

import componentes.EstiloFincas;
import java.awt.Dialog;
import java.awt.Frame;
import java.awt.Window;
import javax.swing.*;
import modelo.Finca;
import servicio.ServicioMisFincas;
import utils.TrabajoSwing;

public class DialogFinca extends JDialog {
    private String propietario;
    private Finca original;
    private ServicioMisFincas servicio;
    private String mensaje;
    private boolean guardando;

    public DialogFinca(Frame padre, boolean modal) {
        this((Window) padre);
        setModal(modal);
    }

    public DialogFinca(Window padre) {
        super(padre, Dialog.ModalityType.APPLICATION_MODAL);
        initComponents();
        EstiloFincas.campo(txtNombre, "Nombre");
        EstiloFincas.campo(txtUbicacion, "Ubicación");
        EstiloFincas.campo(txtCultivo, "Cultivo");
        EstiloFincas.campo(txtHectareas, "Tamaño");
        EstiloFincas.mayusculas(txtNombre);
        EstiloFincas.mayusculas(txtUbicacion);
        EstiloFincas.mayusculas(txtCultivo);
        EstiloFincas.boton(btnGuardar);
        getRootPane().setDefaultButton(btnGuardar);
        btnGuardar.addActionListener(e -> guardar());
        pack();
        setLocationRelativeTo(padre);
    }

    public String abrir(String propietario, ServicioMisFincas servicio, Finca finca) {
        this.propietario = propietario;
        this.servicio = servicio;
        original = finca;
        mensaje = null;
        boolean editar = finca != null;
        lblTitulo.setText(editar ? "Modificar datos de la finca" : "Registrar finca");
        btnGuardar.setText(editar ? "Modificar" : "Registrar");
        txtNombre.setText(editar ? finca.nombre() : "");
        txtUbicacion.setText(editar ? finca.ubicacion() : "");
        txtCultivo.setText(editar ? finca.cultivo() : "");
        txtHectareas.setText(editar ? finca.hectareas() : "");
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return mensaje;
    }

    private void guardar() {
        if (guardando || servicio == null) return;
        Finca finca;
        try {
            finca = servicio.validarFormulario(original == null ? null : original.id(),
                    txtNombre.getText(), txtUbicacion.getText(),
                    txtCultivo.getText(), txtHectareas.getText());
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        cambiarEstado(true);
        TrabajoSwing.ejecutar(() -> servicio.guardar(propietario, finca), resultado -> {
            mensaje = resultado;
            cambiarEstado(false);
            dispose();
        }, error -> {
            cambiarEstado(false);
            mostrarError(TrabajoSwing.mensaje(error));
        });
    }

    private void cambiarEstado(boolean ocupado) {
        guardando = ocupado;
        for (JTextField campo : new JTextField[]{txtNombre, txtUbicacion, txtCultivo, txtHectareas}) {
            campo.setEnabled(!ocupado);
        }
        btnGuardar.setEnabled(!ocupado);
        btnGuardar.setText(ocupado ? (original == null ? "Registrando..." : "Modificando...")
                : original == null ? "Registrar" : "Modificar");
        setDefaultCloseOperation(ocupado ? DO_NOTHING_ON_CLOSE : DISPOSE_ON_CLOSE);
    }

    private void mostrarError(String texto) {
        JOptionPane.showMessageDialog(this, texto, "GestCafe", JOptionPane.ERROR_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblTitulo = new javax.swing.JLabel();
        lblNombre = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        lblUbicacion = new javax.swing.JLabel();
        txtUbicacion = new javax.swing.JTextField();
        lblCultivo = new javax.swing.JLabel();
        txtCultivo = new javax.swing.JTextField();
        lblHectareas = new javax.swing.JLabel();
        txtHectareas = new javax.swing.JTextField();
        btnGuardar = new javax.swing.JButton();
        pnlFormulario = new javax.swing.JPanel();

        setDefaultCloseOperation(2);
        setTitle("GestCafe");
        setResizable(false);
        lblTitulo.setFont(new java.awt.Font("Segoe UI Semibold", 0, 24));
        lblTitulo.setForeground(new java.awt.Color(27, 27, 27));
        lblTitulo.setText("Registrar finca");
        lblNombre.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblNombre.setForeground(new java.awt.Color(63, 63, 63));
        lblNombre.setText("Ingrese el nombre de la finca");
        txtNombre.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtNombre.setBackground(new java.awt.Color(249, 250, 251));
        txtNombre.setForeground(new java.awt.Color(27, 27, 27));
        txtNombre.setEditable(true);
        lblUbicacion.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblUbicacion.setForeground(new java.awt.Color(63, 63, 63));
        lblUbicacion.setText("¿Dónde está ubicada la finca?");
        txtUbicacion.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtUbicacion.setBackground(new java.awt.Color(249, 250, 251));
        txtUbicacion.setForeground(new java.awt.Color(27, 27, 27));
        txtUbicacion.setEditable(true);
        lblCultivo.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblCultivo.setForeground(new java.awt.Color(63, 63, 63));
        lblCultivo.setText("¿Cuál es el cultivo principal?");
        txtCultivo.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtCultivo.setBackground(new java.awt.Color(249, 250, 251));
        txtCultivo.setForeground(new java.awt.Color(27, 27, 27));
        txtCultivo.setEditable(true);
        lblHectareas.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblHectareas.setForeground(new java.awt.Color(63, 63, 63));
        lblHectareas.setText("¿Cuántas hectáreas son?");
        txtHectareas.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtHectareas.setBackground(new java.awt.Color(249, 250, 251));
        txtHectareas.setForeground(new java.awt.Color(27, 27, 27));
        txtHectareas.setEditable(true);
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnGuardar.setBackground(new java.awt.Color(26, 77, 46));
        btnGuardar.setForeground(new java.awt.Color(244, 227, 192));
        btnGuardar.setText("Registrar");
        btnGuardar.setFocusPainted(false);
        pnlFormulario.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormulario.setBorder(javax.swing.BorderFactory.createEmptyBorder(32, 32, 32, 32));
        javax.swing.GroupLayout pnlFormularioLayout = new javax.swing.GroupLayout(pnlFormulario);
        pnlFormulario.setLayout(pnlFormularioLayout);
        pnlFormularioLayout.setHorizontalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblTitulo, 0, 448, Short.MAX_VALUE)
                .addComponent(lblNombre, 0, 448, Short.MAX_VALUE)
                .addComponent(txtNombre, 280, 448, Short.MAX_VALUE)
                .addComponent(lblUbicacion, 0, 448, Short.MAX_VALUE)
                .addComponent(txtUbicacion, 280, 448, Short.MAX_VALUE)
                .addComponent(lblCultivo, 0, 448, Short.MAX_VALUE)
                .addComponent(txtCultivo, 280, 448, Short.MAX_VALUE)
                .addComponent(lblHectareas, 0, 448, Short.MAX_VALUE)
                .addComponent(txtHectareas, 280, 448, Short.MAX_VALUE)
                .addComponent(btnGuardar, 280, 448, Short.MAX_VALUE)
        );
        pnlFormularioLayout.setVerticalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addComponent(lblTitulo, 32, 32, 32)
                .addGap(26, 26, 26)
                .addComponent(lblNombre, 18, 18, 18)
                .addGap(8, 8, 8)
                .addComponent(txtNombre, 42, 42, 42)
                .addGap(18, 18, 18)
                .addComponent(lblUbicacion, 18, 18, 18)
                .addGap(8, 8, 8)
                .addComponent(txtUbicacion, 42, 42, 42)
                .addGap(18, 18, 18)
                .addComponent(lblCultivo, 18, 18, 18)
                .addGap(8, 8, 8)
                .addComponent(txtCultivo, 42, 42, 42)
                .addGap(18, 18, 18)
                .addComponent(lblHectareas, 18, 18, 18)
                .addGap(8, 8, 8)
                .addComponent(txtHectareas, 42, 42, 42)
                .addGap(24, 24, 24)
                .addComponent(btnGuardar, 48, 48, 48))
        );
        getContentPane().setLayout(new java.awt.BorderLayout());
        getContentPane().add(pnlFormulario, java.awt.BorderLayout.CENTER);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JLabel lblUbicacion;
    private javax.swing.JTextField txtUbicacion;
    private javax.swing.JLabel lblCultivo;
    private javax.swing.JTextField txtCultivo;
    private javax.swing.JLabel lblHectareas;
    private javax.swing.JTextField txtHectareas;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JPanel pnlFormulario;
    // End of variables declaration//GEN-END:variables
}
