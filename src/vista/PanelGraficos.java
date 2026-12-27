package vista;

import com.google.gson.JsonObject;
import componentes.TarjetaGrafico;
import java.beans.Beans;
import java.time.Year;
import java.time.ZoneId;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import modelo.Grafico;
import servicio.ServicioGraficos;
import sesion.Sesion;
import utils.TrabajoSwing;

public class PanelGraficos extends JPanel {

    private final String idFinca;
    private final String idUsuario;
    private final ServicioGraficos servicio;
    private boolean iniciado;
    private boolean cargando;

    public PanelGraficos() {
        this(Sesion.getIdFinca(), Sesion.getNombreFinca(), obtenerUsuario(),
                new ServicioGraficos());
    }

    PanelGraficos(String idFinca, String nombre, String idUsuario,
            ServicioGraficos servicio) {
        this.idFinca = idFinca;
        this.idUsuario = idUsuario;
        this.servicio = servicio;
        initComponents();
        configurarVista(nombre);
    }

    private static String obtenerUsuario() {
        JsonObject usuario = Sesion.getUsuario();
        return usuario != null && usuario.get("no_identificacion") != null
                && !usuario.get("no_identificacion").isJsonNull()
                ? usuario.get("no_identificacion").getAsString() : null;
    }

    private void configurarVista(String nombre) {
        if (!Beans.isDesignTime()) {
            lblTitulo.setText("Análisis de Café" + (nombre == null || nombre.isBlank()
                    ? "" : " (Finca " + nombre + ")"));
        }

        cmbAnio.removeAllItems();
        for (int anio = Year.now(ZoneId.of("America/Bogota")).getValue(); anio >= 2022; anio--) {
            cmbAnio.addItem(String.valueOf(anio));
        }
        cmbAnio.putClientProperty("FlatLaf.style",
                "arc: 16; focusWidth: 0; innerFocusWidth: 0; buttonBackground: #ffffff; borderColor: #ffffff; focusedBorderColor: #ffffff");
        btnReintentar.putClientProperty("FlatLaf.style", "arc: 12; focusWidth: 0; borderWidth: 0");
        pnlGraficos.setLayout(new BoxLayout(pnlGraficos, BoxLayout.Y_AXIS));
        scrollGraficos.setBorder(null);
        scrollGraficos.getViewport().setBackground(getBackground());
        scrollGraficos.getVerticalScrollBar().setUnitIncrement(20);
        cmbAnio.addActionListener(e -> {
            if (iniciado) cargarGraficos();
        });
        btnReintentar.addActionListener(e -> cargarGraficos());
        mostrarEstado("", false, null);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (!iniciado && !Beans.isDesignTime()) {
            iniciado = true;
            cargarGraficos();
        }
    }

    private void cargarGraficos() {
        if (cargando) return;
        if (idFinca == null || !idFinca.matches("[0-9]+")) {
            cmbAnio.setEnabled(false);
            mostrarEstado("Selecciona una finca para consultar sus estadísticas.", false, null);
            return;
        }

        int anio = Integer.parseInt((String) cmbAnio.getSelectedItem());
        cambiarCarga(true);
        mostrarGraficos(List.of());
        mostrarEstado("Cargando estadísticas...", false, null);

        TrabajoSwing.ejecutar(() -> servicio.cargar(idFinca, idUsuario, anio),
                this::mostrarResultado, this::mostrarError);
    }

    private void mostrarResultado(ServicioGraficos.Resultado resultado) {
        cambiarCarga(false);
        mostrarGraficos(resultado.graficos());
        if (!resultado.errores().isEmpty()) {
            String mensaje = resultado.graficos().isEmpty()
                    ? "No se pudieron cargar las estadísticas."
                    : "No se pudieron cargar algunos gráficos.";
            mostrarEstado(mensaje, true, String.join(" | ", resultado.errores()));
        } else if (resultado.graficos().isEmpty()) {
            mostrarEstado("No hay datos para el año seleccionado.", false, null);
        } else {
            mostrarEstado("", false, null);
        }
    }

    private void mostrarGraficos(List<Grafico> graficos) {
        pnlGraficos.removeAll();
        for (Grafico grafico : graficos) {
            if (pnlGraficos.getComponentCount() > 0) {
                pnlGraficos.add(Box.createVerticalStrut(8));
            }
            TarjetaGrafico tarjeta = new TarjetaGrafico(grafico);
            tarjeta.setAlignmentX(LEFT_ALIGNMENT);
            pnlGraficos.add(tarjeta);
        }
        pnlGraficos.revalidate();
        pnlGraficos.repaint();
        pnlContenido.revalidate();
        scrollGraficos.getVerticalScrollBar().setValue(0);
    }

    private void cambiarCarga(boolean cargando) {
        this.cargando = cargando;
        cmbAnio.setEnabled(!cargando);
        btnReintentar.setEnabled(!cargando);
    }

    private void mostrarEstado(String mensaje, boolean reintentar, String detalle) {
        lblEstado.setText(mensaje);
        lblEstado.setToolTipText(detalle);
        btnReintentar.setVisible(reintentar);
        pnlEstado.setVisible(!mensaje.isBlank());
        pnlContenido.revalidate();
        pnlContenido.repaint();
    }

    private void mostrarError(Throwable error) {
        cambiarCarga(false);
        mostrarEstado(TrabajoSwing.mensaje(error), true, null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scrollGraficos = new javax.swing.JScrollPane();
        pnlContenido = new javax.swing.JPanel();
        pnlCabecera = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        cmbAnio = new javax.swing.JComboBox<>();
        pnlEstado = new javax.swing.JPanel();
        lblEstado = new javax.swing.JLabel();
        btnReintentar = new javax.swing.JButton();
        pnlGraficos = new javax.swing.JPanel();

        setBackground(new java.awt.Color(229, 231, 235));
        setPreferredSize(new java.awt.Dimension(1126, 530));
        setLayout(new java.awt.BorderLayout());

        scrollGraficos.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollGraficos.setOpaque(false);

        pnlContenido.setBackground(new java.awt.Color(229, 231, 235));
        pnlContenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));

        pnlCabecera.setBackground(new java.awt.Color(229, 231, 235));
        pnlCabecera.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8));

        lblTitulo.setFont(new java.awt.Font("Segoe UI Semibold", 0, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(27, 27, 27));
        lblTitulo.setText("Análisis de Café (Finca NAPOLES)");

        cmbAnio.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cmbAnio.setForeground(new java.awt.Color(27, 27, 27));
        cmbAnio.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "2026" }));

        javax.swing.GroupLayout pnlCabeceraLayout = new javax.swing.GroupLayout(pnlCabecera);
        pnlCabecera.setLayout(pnlCabeceraLayout);
        pnlCabeceraLayout.setHorizontalGroup(
            pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabeceraLayout.createSequentialGroup()
                .addComponent(lblTitulo, 0, 452, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(cmbAnio, 97, 97, 97))
        );
        pnlCabeceraLayout.setVerticalGroup(
            pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(lblTitulo, 48, 48, 48)
                .addComponent(cmbAnio, 48, 48, 48))
        );

        pnlEstado.setBackground(new java.awt.Color(229, 231, 235));

        lblEstado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblEstado.setForeground(new java.awt.Color(94, 94, 94));
        lblEstado.setText("Cargando estadísticas...");

        btnReintentar.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnReintentar.setBackground(new java.awt.Color(26, 77, 46));
        btnReintentar.setForeground(new java.awt.Color(244, 227, 192));
        btnReintentar.setText("Reintentar");
        btnReintentar.setFocusPainted(false);

        javax.swing.GroupLayout pnlEstadoLayout = new javax.swing.GroupLayout(pnlEstado);
        pnlEstado.setLayout(pnlEstadoLayout);
        pnlEstadoLayout.setHorizontalGroup(
            pnlEstadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEstadoLayout.createSequentialGroup()
                .addComponent(lblEstado, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(btnReintentar, 110, 110, 110))
        );
        pnlEstadoLayout.setVerticalGroup(
            pnlEstadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEstadoLayout.createSequentialGroup()
                .addGroup(pnlEstadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblEstado, 36, 36, 36)
                    .addComponent(btnReintentar, 36, 36, 36))
                .addGap(8, 8, 8))
        );

        pnlGraficos.setBackground(new java.awt.Color(229, 231, 235));
        pnlGraficos.setLayout(new java.awt.BorderLayout());

        javax.swing.GroupLayout pnlContenidoLayout = new javax.swing.GroupLayout(pnlContenido);
        pnlContenido.setLayout(pnlContenidoLayout);
        pnlContenidoLayout.setHorizontalGroup(
            pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlCabecera, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlEstado, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlGraficos, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlContenidoLayout.setVerticalGroup(
            pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContenidoLayout.createSequentialGroup()
                .addComponent(pnlCabecera, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(pnlEstado, 0, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlGraficos, 0, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        scrollGraficos.setViewportView(pnlContenido);

        add(scrollGraficos, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnReintentar;
    private javax.swing.JComboBox<String> cmbAnio;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlContenido;
    private javax.swing.JPanel pnlEstado;
    private javax.swing.JPanel pnlGraficos;
    private javax.swing.JScrollPane scrollGraficos;
    // End of variables declaration//GEN-END:variables
}
