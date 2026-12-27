package vista;

import componentes.EstiloFincas;
import java.awt.Dialog;
import java.awt.Frame;
import java.awt.Window;
import javax.swing.*;
import modelo.Finca;
import servicio.ServicioMisFincas;
import utils.TrabajoSwing;

public class DialogAsignarAdmin extends JDialog {

    private ServicioMisFincas servicio;
    private Finca finca;
    private String mensaje;
    private boolean asignando;

    public DialogAsignarAdmin(Frame padre, boolean modal) {
        this((Window) padre);
        setModal(modal);
    }

    public DialogAsignarAdmin(Window padre) {
        super(padre, Dialog.ModalityType.APPLICATION_MODAL);
        initComponents();
        EstiloFincas.campo(txtFinca, "");
        EstiloFincas.campo(txtCedula, "Cédula");
        txtFinca.setFocusable(false);
        EstiloFincas.boton(btnAsignar);
        getRootPane().setDefaultButton(btnAsignar);
        btnAsignar.addActionListener(e -> asignar());
        pack();
        setLocationRelativeTo(padre);
    }

    public String abrir(ServicioMisFincas servicio, Finca finca) {
        this.servicio = servicio;
        this.finca = finca;
        mensaje = null;
        txtFinca.setText(finca.nombre());
        txtCedula.setText(finca.idAdministrador());
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return mensaje;
    }

    private void asignar() {
        if (asignando || servicio == null || finca == null) return;
        String cedula = txtCedula.getText().trim();
        try {
            servicio.validarCedula(cedula);
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        cambiarEstado(true);
        TrabajoSwing.ejecutar(() -> servicio.asignarAdministrador(finca.id(), cedula), resultado -> {
            mensaje = resultado;
            cambiarEstado(false);
            dispose();
        }, error -> {
            cambiarEstado(false);
            mostrarError(TrabajoSwing.mensaje(error));
        });
    }

    private void cambiarEstado(boolean ocupado) {
        asignando = ocupado;
        txtCedula.setEnabled(!ocupado);
        btnAsignar.setEnabled(!ocupado);
        btnAsignar.setText(ocupado ? "Asignando..." : "Asignar");
        setDefaultCloseOperation(ocupado ? DO_NOTHING_ON_CLOSE : DISPOSE_ON_CLOSE);
    }

    private void mostrarError(String texto) {
        JOptionPane.showMessageDialog(this, texto, "GestCafe", JOptionPane.ERROR_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblTitulo = new javax.swing.JLabel();
        lblFinca = new javax.swing.JLabel();
        txtFinca = new javax.swing.JTextField();
        lblCedula = new javax.swing.JLabel();
        txtCedula = new javax.swing.JTextField();
        btnAsignar = new javax.swing.JButton();
        pnlFormulario = new javax.swing.JPanel();

        setDefaultCloseOperation(2);
        setTitle("GestCafe");
        setResizable(false);
        lblTitulo.setFont(new java.awt.Font("Segoe UI Semibold", 0, 20));
        lblTitulo.setForeground(new java.awt.Color(27, 27, 27));
        lblTitulo.setText("Asignar administrador");
        lblFinca.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblFinca.setForeground(new java.awt.Color(63, 63, 63));
        lblFinca.setText("Finca.");
        txtFinca.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtFinca.setBackground(new java.awt.Color(249, 250, 251));
        txtFinca.setForeground(new java.awt.Color(27, 27, 27));
        txtFinca.setEditable(false);
        lblCedula.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblCedula.setForeground(new java.awt.Color(63, 63, 63));
        lblCedula.setText("Ingresa la cédula del administrador.");
        txtCedula.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtCedula.setBackground(new java.awt.Color(249, 250, 251));
        txtCedula.setForeground(new java.awt.Color(27, 27, 27));
        txtCedula.setEditable(true);
        btnAsignar.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnAsignar.setBackground(new java.awt.Color(26, 77, 46));
        btnAsignar.setForeground(new java.awt.Color(244, 227, 192));
        btnAsignar.setText("Asignar");
        btnAsignar.setFocusPainted(false);
        pnlFormulario.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormulario.setBorder(javax.swing.BorderFactory.createEmptyBorder(32, 32, 32, 32));
        javax.swing.GroupLayout pnlFormularioLayout = new javax.swing.GroupLayout(pnlFormulario);
        pnlFormulario.setLayout(pnlFormularioLayout);
        pnlFormularioLayout.setHorizontalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(lblTitulo, 0, 320, Short.MAX_VALUE)
                .addComponent(lblFinca, 0, 320, Short.MAX_VALUE)
                .addComponent(txtFinca, 280, 320, Short.MAX_VALUE)
                .addComponent(lblCedula, 0, 320, Short.MAX_VALUE)
                .addComponent(txtCedula, 280, 320, Short.MAX_VALUE)
                .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnAsignar, 92, 92, 92))
        );
        pnlFormularioLayout.setVerticalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addComponent(lblTitulo, 30, 30, 30)
                .addGap(24, 24, 24)
                .addComponent(lblFinca, 18, 18, 18)
                .addGap(8, 8, 8)
                .addComponent(txtFinca, 42, 42, 42)
                .addGap(18, 18, 18)
                .addComponent(lblCedula, 18, 18, 18)
                .addGap(8, 8, 8)
                .addComponent(txtCedula, 42, 42, 42)
                .addGap(32, 32, 32)
                .addComponent(btnAsignar, 48, 48, 48))
        );
        getContentPane().setLayout(new java.awt.BorderLayout());
        getContentPane().add(pnlFormulario, java.awt.BorderLayout.CENTER);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblFinca;
    private javax.swing.JTextField txtFinca;
    private javax.swing.JLabel lblCedula;
    private javax.swing.JTextField txtCedula;
    private javax.swing.JButton btnAsignar;
    private javax.swing.JPanel pnlFormulario;
    // End of variables declaration//GEN-END:variables
}
