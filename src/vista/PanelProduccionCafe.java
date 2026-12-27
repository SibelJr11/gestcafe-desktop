package vista;

import componentes.TablaVentas;
import componentes.EstiloGestion;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import modelo.VentaCafe;
import modelo.VentasTableModel;
import servicio.ServicioVentas;
import sesion.Sesion;
import utils.TrabajoSwing;

public class PanelProduccionCafe extends JPanel {

    private static final int POR_PAGINA = 5;
    private final String idFinca;
    private final ServicioVentas servicio;
    private final VentasTableModel modelo = new VentasTableModel();
    private List<VentaCafe> ventas = List.of();
    private int paginaActual = 1;
    private boolean cargando;
    private boolean iniciado;

    public PanelProduccionCafe() {
        this(Sesion.getIdFinca(), new ServicioVentas());
    }

    PanelProduccionCafe(String idFinca, ServicioVentas servicio) {
        this.idFinca = idFinca;
        this.servicio = servicio;
        initComponents();
        configurarVista();
    }

    private void configurarVista() {
        // Los controles estáticos pertenecen al formulario de NetBeans.
        TablaVentas.configurar(tblVentas, modelo, this::abrirVenta);
        TablaVentas.configurarScroll(scrollVentas, tblVentas);
        pnlCard.setOpaque(false);
        pnlCuerpo.setOpaque(false);
        scrollGeneral.setBorder(null);
        scrollGeneral.setOpaque(false);
        scrollGeneral.getViewport().setOpaque(false);
        scrollGeneral.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        scrollGeneral.getViewport().addChangeListener(e -> repaint());
        scrollGeneral.getVerticalScrollBar().setUnitIncrement(20);

        for (JButton boton : List.of(btnNueva, btnAnterior, btnSiguiente, btnReintentar)) {
            // Conserva el JButton del .form y aplica el estilo de GestCafe con FlatLaf.
            boton.putClientProperty("JButton.buttonType", null);
            boton.putClientProperty("FlatLaf.style", "arc: 12");
            boton.setFont(EstiloGestion.fuente(Font.BOLD, 13));
            boton.setIconTextGap(5);
            boton.setBorderPainted(false);
            boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            boton.setMargin(new Insets(0, 6, 0, 6));
        }
        btnAnterior.setToolTipText("Página anterior");
        btnSiguiente.setToolTipText("Página siguiente");
        btnAnterior.getAccessibleContext().setAccessibleName("Página anterior");
        btnSiguiente.getAccessibleContext().setAccessibleName("Página siguiente");
        btnNueva.addActionListener(e -> abrirVenta(null));
        btnReintentar.addActionListener(e -> cargarVentas());
        btnAnterior.addActionListener(e -> { if (paginaActual > 1) { paginaActual--; mostrarVentas(); } });
        btnSiguiente.addActionListener(e -> { if (paginaActual < totalPaginas()) { paginaActual++; mostrarVentas(); } });
        lblEstado.setVisible(false);
        btnReintentar.setVisible(false);
        mostrarVentas();
    }

    @Override public void addNotify() {
        super.addNotify();
        if (!iniciado) {
            iniciado = true;
            cargarVentas();
        }
    }

    private void cargarVentas() {
        if (cargando) return;
        if (idFinca == null || idFinca.isBlank()) {
            mostrarEstado("Selecciona una finca para consultar las ventas.", false);
            btnNueva.setEnabled(false);
            return;
        }
        cargando = true;
        mostrarEstado("Cargando ventas...", false);
        actualizarControles();

        TrabajoSwing.ejecutar(() -> servicio.cargar(idFinca), resultado -> {
            ventas = resultado;
            cargando = false;
            paginaActual = Math.max(1, Math.min(paginaActual, totalPaginas()));
            mostrarEstado(ventas.isEmpty() ? "No hay ventas registradas." : "", false);
            mostrarVentas();
        }, error -> {
            cargando = false;
            mostrarEstado(TrabajoSwing.mensaje(error), true);
            actualizarControles();
        });
    }

    private int totalPaginas() {
        return (ventas.size() + POR_PAGINA - 1) / POR_PAGINA;
    }

    private void mostrarVentas() {
        int inicio = Math.min((paginaActual - 1) * POR_PAGINA, ventas.size());
        int fin = Math.min(inicio + POR_PAGINA, ventas.size());

        if (tblVentas.isEditing()) tblVentas.getCellEditor().cancelCellEditing();
        modelo.setVentas(ventas.subList(inicio, fin));
        lblCantidad.setText("Ventas: " + ventas.size());
        lblPagina.setText("Página " + (ventas.isEmpty() ? 0 : paginaActual)
                + " de " + totalPaginas());

        int alto = TablaVentas.ALTO_ENCABEZADO + modelo.getRowCount() * TablaVentas.ALTO_FILA
                + scrollVentas.getHorizontalScrollBar().getPreferredSize().height + 2;
        scrollVentas.setPreferredSize(new Dimension(790, alto));
        actualizarControles();
        pnlCard.revalidate();
        pnlCard.repaint();
        repaint();
    }

    private void actualizarControles() {
        btnNueva.setEnabled(!cargando && idFinca != null && !idFinca.isBlank());
        configurarBotonPagina(btnAnterior, !cargando && paginaActual > 1);
        configurarBotonPagina(btnSiguiente, !cargando && paginaActual < totalPaginas());
        tblVentas.setEnabled(!cargando);
    }

    private void configurarBotonPagina(JButton boton, boolean habilitado) {
        boton.setEnabled(habilitado);
        boton.setBackground(habilitado ? EstiloGestion.VERDE : EstiloGestion.BORDE);
    }

    private void mostrarEstado(String mensaje, boolean reintentar) {
        lblEstado.setText(mensaje);
        lblEstado.setToolTipText(mensaje);
        lblEstado.setVisible(!mensaje.isBlank());
        btnReintentar.setVisible(reintentar);
        pnlCard.revalidate();
        repaint();
    }

    private void abrirVenta(VentaCafe venta) {
        if (cargando || idFinca == null || idFinca.isBlank()) return;
        if (venta != null && !venta.tieneId()) return;
        DialogVenta formulario = new DialogVenta(SwingUtilities.getWindowAncestor(this));
        if (formulario.abrir(idFinca, servicio, venta)) {
            if (venta == null) paginaActual = 1;
            cargarVentas();
        }
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (pnlCard == null || pnlCard.getParent() == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Rectangle r = SwingUtilities.convertRectangle(pnlCard.getParent(), pnlCard.getBounds(), this);
        Rectangle visible = SwingUtilities.convertRectangle(scrollGeneral,
                scrollGeneral.getViewport().getBounds(), this);
        g2.clip(visible);
        for (int i = 8; i > 0; i--) {
            g2.setColor(new Color(0, 0, 0, 7));
            g2.fillRoundRect(r.x, r.y + i, r.width, r.height, 32, 32);
        }
        g2.setColor(pnlCard.getBackground());
        g2.fillRoundRect(r.x, r.y, r.width, r.height, 32, 32);
        g2.dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        scrollGeneral = new javax.swing.JScrollPane();
        pnlCuerpo = new javax.swing.JPanel();
        pnlCard = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        btnNueva = new javax.swing.JButton();
        scrollVentas = new javax.swing.JScrollPane();
        tblVentas = new javax.swing.JTable();
        lblEstado = new javax.swing.JLabel();
        btnReintentar = new javax.swing.JButton();
        lblCantidad = new javax.swing.JLabel();
        lblPagina = new javax.swing.JLabel();
        btnAnterior = new javax.swing.JButton();
        btnSiguiente = new javax.swing.JButton();

        setBackground(new java.awt.Color(229, 231, 235));
        setLayout(new java.awt.BorderLayout());
        scrollGeneral.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        pnlCuerpo.setBackground(new java.awt.Color(229, 231, 235));
        pnlCuerpo.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        pnlCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(27, 27, 27));
        lblTitulo.setText("Ventas de café");
        btnNueva.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNueva.setBackground(new java.awt.Color(26, 77, 46));
        btnNueva.setForeground(new java.awt.Color(244, 227, 192));
        btnNueva.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/ventas/carrito.png"))); // NOI18N
        btnNueva.setText("Nueva venta");
        btnNueva.setFocusPainted(false);

        scrollVentas.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        scrollVentas.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_ALWAYS);
        scrollVentas.setPreferredSize(new java.awt.Dimension(790, 133));
        tblVentas.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tblVentas.setForeground(new java.awt.Color(63, 63, 63));
        tblVentas.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][] {},
            new String[] {"Fecha", "Kilos", "Cargas", "Precio", "Tipo de café", "Opciones"}
        ) {
            boolean[] canEdit = new boolean[] {false, false, false, false, false, false};
            public boolean isCellEditable(int rowIndex, int columnIndex) { return canEdit[columnIndex]; }
        });
        tblVentas.setRowHeight(72);
        scrollVentas.setViewportView(tblVentas);

        lblEstado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblEstado.setForeground(new java.awt.Color(94, 94, 94));
        lblEstado.setText("");
        btnReintentar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnReintentar.setBackground(new java.awt.Color(26, 77, 46));
        btnReintentar.setForeground(new java.awt.Color(244, 227, 192));
        btnReintentar.setText("Reintentar");
        btnReintentar.setFocusPainted(false);

        lblCantidad.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblCantidad.setForeground(new java.awt.Color(27, 27, 27));
        lblCantidad.setText("Ventas: 0");
        lblPagina.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPagina.setForeground(new java.awt.Color(27, 27, 27));
        lblPagina.setText("Página 0 de 0");
        btnAnterior.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnAnterior.setBackground(new java.awt.Color(26, 77, 46));
        btnAnterior.setForeground(new java.awt.Color(244, 227, 192));
        btnAnterior.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/gestion/ChevronLeft.png"))); // NOI18N
        btnAnterior.setText("");
        btnAnterior.setFocusPainted(false);
        btnSiguiente.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSiguiente.setBackground(new java.awt.Color(26, 77, 46));
        btnSiguiente.setForeground(new java.awt.Color(244, 227, 192));
        btnSiguiente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/gestion/ChevronRight.png"))); // NOI18N
        btnSiguiente.setText("");
        btnSiguiente.setFocusPainted(false);

        javax.swing.GroupLayout pnlCardLayout = new javax.swing.GroupLayout(pnlCard);
        pnlCard.setLayout(pnlCardLayout);
        pnlCardLayout.setHorizontalGroup(
            pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCardLayout.createSequentialGroup()
                .addComponent(lblTitulo)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnNueva, 139, 139, 139))
            .addComponent(scrollVentas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlCardLayout.createSequentialGroup()
                .addComponent(lblEstado, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(btnReintentar, 104, 104, 104))
            .addGroup(pnlCardLayout.createSequentialGroup()
                .addComponent(lblCantidad)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(lblPagina)
                .addGap(12, 12, 12)
                .addComponent(btnAnterior, 40, 40, 40)
                .addGap(12, 12, 12)
                .addComponent(btnSiguiente, 40, 40, 40))
        );
        pnlCardLayout.setVerticalGroup(
            pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCardLayout.createSequentialGroup()
                .addGroup(pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblTitulo, 32, 32, 32)
                    .addComponent(btnNueva, 48, 48, 48))
                .addGap(24, 24, 24)
                .addComponent(scrollVentas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblEstado)
                    .addComponent(btnReintentar, 32, 32, 32))
                .addGap(16, 16, 16)
                .addGroup(pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblCantidad)
                    .addComponent(lblPagina)
                    .addComponent(btnAnterior, 32, 32, 32)
                    .addComponent(btnSiguiente, 32, 32, 32)))
        );

        javax.swing.GroupLayout pnlCuerpoLayout = new javax.swing.GroupLayout(pnlCuerpo);
        pnlCuerpo.setLayout(pnlCuerpoLayout);
        pnlCuerpoLayout.setHorizontalGroup(
            pnlCuerpoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlCard, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlCuerpoLayout.setVerticalGroup(
            pnlCuerpoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCuerpoLayout.createSequentialGroup()
                .addComponent(pnlCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        scrollGeneral.setViewportView(pnlCuerpo);
        add(scrollGeneral, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnterior;
    private javax.swing.JButton btnNueva;
    private javax.swing.JButton btnReintentar;
    private javax.swing.JButton btnSiguiente;
    private javax.swing.JLabel lblCantidad;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblPagina;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlCard;
    private javax.swing.JPanel pnlCuerpo;
    private javax.swing.JScrollPane scrollGeneral;
    private javax.swing.JScrollPane scrollVentas;
    private javax.swing.JTable tblVentas;
    // End of variables declaration//GEN-END:variables
}
