package vista;

import componentes.TarjetaPago;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.HashSet;
import java.util.Set;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import modelo.PaginaPagos;
import modelo.PagoHistorial;
import servicio.ServicioHistorialPagos;
import sesion.Sesion;
import utils.TrabajoSwing;

public class PanelHistorial extends JPanel {

    private final String idFinca;
    private final ServicioHistorialPagos servicio;
    private final Set<String> idsMostrados = new HashSet<>();
    private int paginaActual;
    private int totalPaginas = 1;
    private boolean cargando;
    private boolean iniciado;

    public PanelHistorial() {
        this(Sesion.getIdFinca(), new ServicioHistorialPagos());
    }

    PanelHistorial(String idFinca, ServicioHistorialPagos servicio) {
        this.idFinca = idFinca;
        this.servicio = servicio;
        initComponents();
        configurarVista();
    }

    private void configurarVista() {
        // El resto de los componentes se configura desde Design.
        pnlPagos.setLayout(new BoxLayout(pnlPagos, BoxLayout.Y_AXIS));
        pnlPagos.setPreferredSize(null);
        pnlContenido.setOpaque(false);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        btnVerMas.putClientProperty("JButton.buttonType", "roundRect");
        btnVerMas.addActionListener(e -> cargarPagos());
        mostrarPie("", false, "");
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (!iniciado) {
            iniciado = true;
            cargarPagos();
        }
    }

    private void cargarPagos() {
        if (cargando || paginaActual >= totalPaginas) {
            return;
        }
        if (idFinca == null || idFinca.isBlank()) {
            mostrarPie("Selecciona una finca para consultar sus pagos.", false, "");
            return;
        }

        cargando = true;
        btnVerMas.setEnabled(false);
        mostrarPie("", true, "Cargando...");

        int siguiente = paginaActual + 1;
        TrabajoSwing.ejecutar(
                () -> servicio.cargar(idFinca, siguiente),
                resultado -> mostrarPagos(resultado, siguiente),
                this::mostrarError);
    }

    private void mostrarPagos(PaginaPagos resultado, int pagina) {
        int posicion = scroll.getVerticalScrollBar().getValue();

        for (PagoHistorial pago : resultado.pagos()) {
            String id = pago.idPago();
            if (id != null && !id.isBlank() && !idsMostrados.add(id)) {
                continue;
            }
            if (pnlPagos.getComponentCount() > 0) {
                pnlPagos.add(Box.createVerticalStrut(12));
            }
            pnlPagos.add(new TarjetaPago(pago));
        }

        paginaActual = pagina;
        totalPaginas = resultado.totalPaginas();
        cargando = false;
        btnVerMas.setEnabled(true);

        String mensaje = pnlPagos.getComponentCount() == 0
                ? "No hay pagos registrados." : "";
        mostrarPie(mensaje, paginaActual < totalPaginas, "Ver más");

        pnlPagos.revalidate();
        pnlPagos.repaint();
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(posicion));
    }

    private void mostrarError(Throwable error) {
        cargando = false;
        btnVerMas.setEnabled(true);
        mostrarPie(TrabajoSwing.mensaje(error), true, "Reintentar");
    }

    private void mostrarPie(String mensaje, boolean mostrarBoton, String textoBoton) {
        lblEstado.setText(mensaje);
        lblEstado.setToolTipText(mensaje);
        lblEstado.setVisible(!mensaje.isBlank());
        btnVerMas.setText(textoBoton);
        btnVerMas.setVisible(mostrarBoton);
        pnlPie.setVisible(mostrarBoton || !mensaje.isBlank());
        pnlContenido.revalidate();
        pnlContenido.repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(pnlContenido.getBackground());
        g2.fillRoundRect(scroll.getX(), scroll.getY(),
                scroll.getViewport().getWidth(), scroll.getHeight(), 32, 32);
        g2.dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scroll = new javax.swing.JScrollPane();
        pnlContenido = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        pnlPagos = new javax.swing.JPanel();
        pnlPie = new javax.swing.JPanel();
        lblEstado = new javax.swing.JLabel();
        btnVerMas = new javax.swing.JButton();

        setBackground(new java.awt.Color(229, 231, 235));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setLayout(new java.awt.BorderLayout());

        pnlContenido.setBackground(new java.awt.Color(255, 255, 255));
        pnlContenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(27, 27, 27));
        lblTitulo.setText("Historial de Pagos");

        pnlPagos.setOpaque(false);
        pnlPagos.setPreferredSize(new java.awt.Dimension(720, 200));

        pnlPie.setOpaque(false);

        lblEstado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblEstado.setForeground(new java.awt.Color(94, 94, 94));
        lblEstado.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        btnVerMas.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnVerMas.setBackground(new java.awt.Color(26, 77, 46));
        btnVerMas.setForeground(new java.awt.Color(244, 227, 192));
        btnVerMas.setText("Ver más");
        btnVerMas.setFocusPainted(false);

        javax.swing.GroupLayout pnlPieLayout = new javax.swing.GroupLayout(pnlPie);
        pnlPie.setLayout(pnlPieLayout);
        pnlPieLayout.setHorizontalGroup(
            pnlPieLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblEstado, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlPieLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnVerMas, 104, 104, 104)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlPieLayout.setVerticalGroup(
            pnlPieLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPieLayout.createSequentialGroup()
                .addComponent(lblEstado)
                .addGap(8, 8, 8)
                .addComponent(btnVerMas, 44, 44, 44))
        );

        javax.swing.GroupLayout pnlContenidoLayout = new javax.swing.GroupLayout(pnlContenido);
        pnlContenido.setLayout(pnlContenidoLayout);
        pnlContenidoLayout.setHorizontalGroup(
            pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTitulo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlPagos, 0, 865, Short.MAX_VALUE)
            .addComponent(pnlPie, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlContenidoLayout.setVerticalGroup(
            pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContenidoLayout.createSequentialGroup()
                .addComponent(lblTitulo, 32, 32, 32)
                .addGap(16, 16, 16)
                .addComponent(pnlPagos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(pnlPie, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 84, Short.MAX_VALUE))
        );

        scroll.setViewportView(pnlContenido);

        add(scroll, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnVerMas;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlContenido;
    private javax.swing.JPanel pnlPagos;
    private javax.swing.JPanel pnlPie;
    private javax.swing.JScrollPane scroll;
    // End of variables declaration//GEN-END:variables
}
