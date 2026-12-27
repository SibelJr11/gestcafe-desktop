
package vista;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Color;
import javax.swing.ImageIcon;
public class PanelInicio extends javax.swing.JPanel {

 
private final Image fondo;

public PanelInicio() {
    initComponents();

    fondo = new ImageIcon(
        getClass().getResource("/images/home.jpg")
    ).getImage();
}


@Override
protected void paintComponent(Graphics g) {

    super.paintComponent(g);

    Graphics2D g2 = (Graphics2D) g.create();

    // Imagen de fondo
    g2.drawImage(fondo, 0, 0,
            getWidth(), getHeight(), this);

    // Capa oscura
    g2.setColor(new Color(0, 0, 0, 140));

    g2.fillRect(0, 0, getWidth(), getHeight());

    g2.dispose();
}
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        lblTitulo = new javax.swing.JLabel();
        lblDescripcion = new javax.swing.JLabel();

        setPreferredSize(new java.awt.Dimension(1100, 680));
        setLayout(new java.awt.GridBagLayout());

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 60)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitulo.setText("<html><center>¡Bienvenido a Finca Cafetera El<br>Rubi!</center></html>");
        add(lblTitulo, new java.awt.GridBagConstraints());

        lblDescripcion.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        lblDescripcion.setForeground(new java.awt.Color(255, 255, 255));
        lblDescripcion.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblDescripcion.setText("<html><center>GestCafe. La plataforma diseñada para optimizar la gestión de tu finca<br>cafetera. Controla la producción, administra trabajadores y realiza pagos de<br>forma sencilla y eficiente.</center></html>");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.weightx = 1.0;
        add(lblDescripcion, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblDescripcion;
    private javax.swing.JLabel lblTitulo;
    // End of variables declaration//GEN-END:variables
}
