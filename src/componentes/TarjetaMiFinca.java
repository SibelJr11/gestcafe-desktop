package componentes;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JPanel;
import modelo.Finca;

public class TarjetaMiFinca extends JPanel {

    public TarjetaMiFinca() {
        initComponents();
        EstiloFincas.boton(btnEditar);
        EstiloFincas.boton(btnEliminar);
        EstiloFincas.boton(btnAdmin);
        EstiloFincas.flecha(btnAbrir);
    }

    public TarjetaMiFinca(Finca finca, Runnable abrir, Runnable editar,
            Runnable eliminar, Runnable asignar) {
        this();
        mostrarDatos(finca);
        btnAbrir.addActionListener(e -> abrir.run());
        btnEditar.addActionListener(e -> editar.run());
        btnEliminar.addActionListener(e -> eliminar.run());
        btnAdmin.addActionListener(e -> asignar.run());
    }

    private void mostrarDatos(Finca finca) {
        lblNombre.setText("FINCA " + finca.nombre());
        lblAdministrador.setText("ADMINISTRADOR: " + (finca.administrador().isBlank()
                ? "Sin administrador" : finca.administrador()));
        lblUbicacion.setText("UBICACIÓN: " + finca.ubicacion());
        lblHectareas.setText("HECTÁREAS: " + finca.hectareas());
        lblNombre.setToolTipText(lblNombre.getText());
        lblAdministrador.setToolTipText(lblAdministrador.getText());
        lblUbicacion.setToolTipText(lblUbicacion.getText());
    }

    public void habilitarAcciones(boolean habilitado) {
        for (JButton boton : new JButton[]{btnAbrir, btnEditar, btnEliminar, btnAdmin}) {
            boton.setEnabled(habilitado);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int i = 4; i > 0; i--) {
            g2.setColor(new Color(0, 0, 0, 8));
            g2.fillRoundRect(0, i, getWidth(), getHeight() - 4, 24, 24);
        }
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight() - 4, 24, 24);
        g2.dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblNombre = new javax.swing.JLabel();
        btnAbrir = new javax.swing.JButton();
        lblAdministrador = new javax.swing.JLabel();
        lblUbicacion = new javax.swing.JLabel();
        lblHectareas = new javax.swing.JLabel();
        btnEditar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnAdmin = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));
        setOpaque(false);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(32, 32, 36, 32));
        setPreferredSize(new java.awt.Dimension(348, 228));
        lblNombre.setFont(new java.awt.Font("Segoe UI Semibold", 0, 18));
        lblNombre.setForeground(new java.awt.Color(63, 63, 63));
        lblNombre.setText("FINCA EL RUBI");
        btnAbrir.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnAbrir.setBackground(new java.awt.Color(255, 255, 255));
        btnAbrir.setForeground(new java.awt.Color(26, 77, 46));
        btnAbrir.setText("");
        btnAbrir.setFocusPainted(false);
        btnAbrir.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/fincas/flecha.png")));
        btnAbrir.setIconTextGap(4);
        btnAbrir.setToolTipText("Gestionar finca");
        lblAdministrador.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblAdministrador.setForeground(new java.awt.Color(94, 94, 94));
        lblAdministrador.setText("ADMINISTRADOR: PEPITO PERES");
        lblUbicacion.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblUbicacion.setForeground(new java.awt.Color(94, 94, 94));
        lblUbicacion.setText("UBICACIÓN: SUAZA");
        lblHectareas.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblHectareas.setForeground(new java.awt.Color(94, 94, 94));
        lblHectareas.setText("HECTÁREAS: 3");
        btnEditar.setFont(new java.awt.Font("Segoe UI", 0, 12));
        btnEditar.setBackground(new java.awt.Color(26, 77, 46));
        btnEditar.setForeground(new java.awt.Color(244, 227, 192));
        btnEditar.setText("Editar");
        btnEditar.setFocusPainted(false);
        btnEditar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/fincas/editar.png")));
        btnEditar.setIconTextGap(4);
        btnEliminar.setFont(new java.awt.Font("Segoe UI", 0, 12));
        btnEliminar.setBackground(new java.awt.Color(26, 77, 46));
        btnEliminar.setForeground(new java.awt.Color(244, 227, 192));
        btnEliminar.setText("Eliminar");
        btnEliminar.setFocusPainted(false);
        btnEliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/fincas/editar.png")));
        btnEliminar.setIconTextGap(4);
        btnAdmin.setFont(new java.awt.Font("Segoe UI", 0, 12));
        btnAdmin.setBackground(new java.awt.Color(26, 77, 46));
        btnAdmin.setForeground(new java.awt.Color(244, 227, 192));
        btnAdmin.setText("Asig admin");
        btnAdmin.setFocusPainted(false);
        btnAdmin.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/fincas/admin.png")));
        btnAdmin.setIconTextGap(4);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                .addComponent(lblNombre, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnAbrir, 32, 32, 32))
                .addComponent(lblAdministrador, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblUbicacion, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblHectareas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createSequentialGroup()
                .addComponent(btnEditar, 74, 74, 74)
                .addGap(10, 10, 10)
                .addComponent(btnEliminar, 86, 86, 86)
                .addGap(10, 10, 10)
                .addComponent(btnAdmin, 104, 104, 104)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(lblNombre, 32, 32, 32)
                .addComponent(btnAbrir, 32, 32, 32))
                .addGap(6, 6, 6)
                .addComponent(lblAdministrador, 18, 18, 18)
                .addGap(6, 6, 6)
                .addComponent(lblUbicacion, 18, 18, 18)
                .addGap(6, 6, 6)
                .addComponent(lblHectareas, 18, 18, 18)
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(btnEditar, 32, 32, 32)
                .addComponent(btnEliminar, 32, 32, 32)
                .addComponent(btnAdmin, 32, 32, 32)))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblNombre;
    private javax.swing.JButton btnAbrir;
    private javax.swing.JLabel lblAdministrador;
    private javax.swing.JLabel lblUbicacion;
    private javax.swing.JLabel lblHectareas;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnAdmin;
    // End of variables declaration//GEN-END:variables
}
