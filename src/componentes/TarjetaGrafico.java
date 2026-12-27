package componentes;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import modelo.Grafico;

public class TarjetaGrafico extends JPanel {

    public TarjetaGrafico() {
        initComponents();
    }

    public TarjetaGrafico(Grafico grafico) {
        this();
        lblTitulo.setText(grafico.titulo());
        pnlGrafica.add(new GraficoCafe(grafico), BorderLayout.CENTER);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int i = 8; i > 0; i--) {
            g2.setColor(new Color(0, 0, 0, 5));
            g2.fillRoundRect(0, i, getWidth(), getHeight() - 8, 32, 32);
        }
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight() - 8, 32, 32);
        g2.dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblTitulo = new javax.swing.JLabel();
        pnlGrafica = new javax.swing.JPanel();

        setBackground(new java.awt.Color(255, 255, 255));
        setOpaque(false);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 32, 24));
        setPreferredSize(new java.awt.Dimension(600, 356));
        setMinimumSize(new java.awt.Dimension(0, 356));
        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblTitulo.setForeground(new java.awt.Color(63, 63, 63));
        lblTitulo.setText("Producción Mensual de CAFÉ SECO");
        lblTitulo.setHorizontalAlignment(0);
        pnlGrafica.setOpaque(false);
        pnlGrafica.setLayout(new java.awt.BorderLayout());
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblTitulo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addComponent(pnlGrafica, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addComponent(lblTitulo, 24, 24, 24).addGap(4, 4, 4).addComponent(pnlGrafica, 272, 272, 272))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlGrafica;
    // End of variables declaration//GEN-END:variables
}
