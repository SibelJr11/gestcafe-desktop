package componentes;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import modelo.PagoHistorial;
import utils.Formateador;

public class TarjetaPago extends JPanel {

    public TarjetaPago() {
        initComponents();
        setOpaque(false);
        lblPagado.setOpaque(false);
        setAlignmentX(LEFT_ALIGNMENT);
    }

    public TarjetaPago(PagoHistorial pago) {
        this();
        mostrarDatos(pago);
    }

    private void mostrarDatos(PagoHistorial pago) {
        lblEmpleado.setText(pago.empleado());
        lblEmpleado.setToolTipText(pago.empleado());
        lblFecha.setText(Formateador.formatearFechaConHora(pago.fecha()));
        lblFecha.setToolTipText(lblFecha.getText());
        lblObservacion.setText(pago.observacion());
        lblObservacion.setToolTipText(pago.observacion());
        lblValor.setText(Formateador.convertirAPesosColombianos(pago.valor()));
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
        g2.setColor(new java.awt.Color(0, 0, 0, 20));
        g2.fillRoundRect(0, 4, getWidth(), getHeight() - 4, 24, 24);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight() - 4, 24, 24);
        g2.setColor(lblPagado.getBackground());
        g2.fillRoundRect(lblPagado.getX(), lblPagado.getY(),
                lblPagado.getWidth(), lblPagado.getHeight(), 16, 16);
        g2.dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblCalendario = new javax.swing.JLabel();
        lblEmpleado = new javax.swing.JLabel();
        lblFecha = new javax.swing.JLabel();
        lblObservacion = new javax.swing.JLabel();
        lblValor = new javax.swing.JLabel();
        lblPagado = new javax.swing.JLabel();

        setBackground(new java.awt.Color(196, 244, 190));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 20, 16));

        lblCalendario.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/historial/calendario.png"))); // NOI18N

        lblEmpleado.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblEmpleado.setForeground(new java.awt.Color(63, 63, 63));
        lblEmpleado.setText("NOMBRE DEL EMPLEADO");

        lblFecha.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblFecha.setForeground(new java.awt.Color(94, 94, 94));
        lblFecha.setText("sábado, 26 de diciembre de 2026, 1:35 a. m.");

        lblObservacion.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblObservacion.setForeground(new java.awt.Color(94, 94, 94));
        lblObservacion.setText("Recolecto 246 kilos. Se pagó la arroba a: $ 10.000 y el kilo a: $ 800.");

        lblValor.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblValor.setForeground(new java.awt.Color(27, 27, 27));
        lblValor.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblValor.setText("$ 196.800");

        lblPagado.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblPagado.setForeground(new java.awt.Color(244, 227, 192));
        lblPagado.setBackground(new java.awt.Color(46, 125, 50));
        lblPagado.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPagado.setText("Pagado");
        lblPagado.setOpaque(true);
        lblPagado.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(lblCalendario, 40, 40, 40)
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblEmpleado, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblFecha, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblObservacion, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblValor)
                    .addComponent(lblPagado)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(lblCalendario, 40, 40, 40)
            .addGroup(layout.createSequentialGroup()
                .addComponent(lblEmpleado, 28, 28, 28)
                .addComponent(lblFecha, 20, 20, 20)
                .addComponent(lblObservacion, 20, 20, 20))
            .addGroup(layout.createSequentialGroup()
                .addComponent(lblValor, 28, 28, 28)
                .addGap(4, 4, 4)
                .addComponent(lblPagado, 28, 28, 28))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblCalendario;
    private javax.swing.JLabel lblEmpleado;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblObservacion;
    private javax.swing.JLabel lblValor;
    private javax.swing.JLabel lblPagado;
    // End of variables declaration//GEN-END:variables
}
