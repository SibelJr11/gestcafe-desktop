package vista;

import api.FincasApi;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import componentes.CuadriculaFincas;
import java.awt.Color;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.beans.Beans;
import java.net.http.HttpResponse;
import java.time.Year;
import java.time.ZoneId;
import javax.swing.JPanel;
import sesion.Sesion;
import utils.TrabajoSwing;

public class PanelFincas extends JPanel {

    private boolean iniciado;

    public PanelFincas() {
        initComponents();
        configurarVista();
    }

    private void configurarVista() {
        pnlTargetas.setLayout(new CuadriculaFincas());
        scrollFincas.setBorder(null);
        scrollFincas.getViewport().setBackground(Color.WHITE);
        scrollFincas.getVerticalScrollBar().setUnitIncrement(20);
        scrollFincas.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                pnlTargetas.revalidate();
                pnlTargetas.repaint();
            }
        });
        lblCopyright.setText("COPYRIGHT © "
                + Year.now(ZoneId.of("America/Bogota")).getValue() + " GESTCAFÉ");
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (!iniciado && !Beans.isDesignTime()) {
            iniciado = true;
            getFincas();
            // La imagen original de React se descarga una sola vez en segundo plano.
            TrabajoSwing.ejecutar(TarjetaFinca::cargarFondoWeb,
                    disponible -> pnlTargetas.repaint(), error -> {});
        }
    }

    private void getFincas() {
        JsonObject usuario = Sesion.getUsuario();
        if (usuario == null || texto(usuario, "no_identificacion").isBlank()) {
            mostrarEstado("Inicia sesión para consultar tus fincas.");
            return;
        }

        String rol = texto(usuario, "rol");
        String id = texto(usuario, "no_identificacion");
        mostrarEstado("Cargando fincas...");

        TrabajoSwing.ejecutar(() -> consultarFincas(rol, id), this::mostrarFincas,
                error -> mostrarEstado(TrabajoSwing.mensaje(error)));
    }

    private JsonArray consultarFincas(String rol, String id) throws Exception {
        HttpResponse<String> respuesta = "PROPIETARIO".equals(rol)
                ? FincasApi.getFincasPorIdPropietario(id)
                : FincasApi.getFincasPorIdAdministrador(id);

        if (respuesta.statusCode() < 200 || respuesta.statusCode() >= 300) {
            throw new IllegalStateException("No se pudieron consultar las fincas.");
        }

        JsonObject json = JsonParser.parseString(respuesta.body()).getAsJsonObject();
        JsonElement datos = json.get("data");
        if (datos == null || !datos.isJsonArray()) {
            throw new IllegalStateException("No se recibió la lista de fincas.");
        }
        return datos.getAsJsonArray();
    }

    private void mostrarFincas(JsonArray fincas) {
        pnlTargetas.removeAll();
        for (JsonElement elemento : fincas) {
            if (!elemento.isJsonObject()) continue;
            JsonObject finca = elemento.getAsJsonObject();
            if (!texto(finca, "id_finca").isBlank()) {
                pnlTargetas.add(new TarjetaFinca(finca));
            }
        }
        mostrarEstado(pnlTargetas.getComponentCount() == 0
                ? "No tienes fincas asignadas." : "");
        pnlTargetas.revalidate();
        pnlTargetas.repaint();
    }

    private void mostrarEstado(String mensaje) {
        lblEstado.setText(mensaje);
        lblEstado.setToolTipText(mensaje.isBlank() ? null : mensaje);
        lblEstado.setVisible(!mensaje.isBlank());
        revalidate();
        repaint();
    }

    private String texto(JsonObject objeto, String clave) {
        JsonElement dato = objeto.get(clave);
        return dato != null && dato.isJsonPrimitive() ? dato.getAsString() : "";
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblTitulo = new javax.swing.JLabel();
        lblInstruccion = new javax.swing.JLabel();
        lblEstado = new javax.swing.JLabel();
        pnlTargetas = new javax.swing.JPanel();
        scrollFincas = new javax.swing.JScrollPane();
        lblCopyright = new javax.swing.JLabel();
        lblDesarrollo = new javax.swing.JLabel();
        lblColombia = new javax.swing.JLabel();
        pnlFooter = new javax.swing.JPanel();

        setBackground(new java.awt.Color(255, 255, 255));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(32, 16, 24, 16));
        setPreferredSize(new java.awt.Dimension(1366, 613));
        lblTitulo.setFont(new java.awt.Font("Segoe UI Semibold", 0, 24));
        lblTitulo.setForeground(new java.awt.Color(27, 27, 27));
        lblTitulo.setText("Mis fincas cafeteras");
        lblTitulo.setHorizontalAlignment(0);
        lblInstruccion.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblInstruccion.setForeground(new java.awt.Color(63, 63, 63));
        lblInstruccion.setText("Selecciona o haz clic en la finca que deseas gestionar.");
        lblEstado.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblEstado.setForeground(new java.awt.Color(94, 94, 94));
        lblEstado.setText("Cargando fincas...");
        pnlTargetas.setBackground(new java.awt.Color(255, 255, 255));
        scrollFincas.setHorizontalScrollBarPolicy(31);
        scrollFincas.setOpaque(false);
        lblCopyright.setFont(new java.awt.Font("Segoe UI Semibold", 0, 12));
        lblCopyright.setForeground(new java.awt.Color(27, 27, 27));
        lblCopyright.setText("COPYRIGHT © 2026 GESTCAFÉ");
        lblCopyright.setHorizontalAlignment(0);
        lblDesarrollo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblDesarrollo.setForeground(new java.awt.Color(63, 63, 63));
        lblDesarrollo.setText("<html>Desarrollado por <b>Sibel Dev 11</b></html>");
        lblDesarrollo.setHorizontalAlignment(0);
        lblColombia.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblColombia.setForeground(new java.awt.Color(94, 94, 94));
        lblColombia.setText("<html>Hecho con <font color='#c71919'>♥</font> en Colombia</html>");
        lblColombia.setHorizontalAlignment(0);
        pnlFooter.setBackground(new java.awt.Color(255, 255, 255));
        pnlTargetas.setLayout(new java.awt.BorderLayout());
        scrollFincas.setViewportView(pnlTargetas);
        javax.swing.GroupLayout pnlFooterLayout = new javax.swing.GroupLayout(pnlFooter);
        pnlFooter.setLayout(pnlFooterLayout);
        pnlFooterLayout.setHorizontalGroup(
            pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblCopyright, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addComponent(lblDesarrollo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addComponent(lblColombia, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlFooterLayout.setVerticalGroup(
            pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(pnlFooterLayout.createSequentialGroup().addComponent(lblCopyright, 17, 17, 17).addComponent(lblDesarrollo, 17, 17, 17).addComponent(lblColombia, 17, 17, 17))
        );
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblTitulo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addComponent(lblInstruccion, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addComponent(lblEstado, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addComponent(scrollFincas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addComponent(pnlFooter, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addComponent(lblTitulo, 32, 32, 32).addGap(16, 16, 16).addComponent(lblInstruccion, 20, 20, 20).addGap(24, 24, 24).addComponent(lblEstado, 0, 24, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(scrollFincas, 0, 300, Short.MAX_VALUE).addGap(16, 16, 16).addComponent(pnlFooter, 51, 51, 51))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblInstruccion;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JPanel pnlTargetas;
    private javax.swing.JScrollPane scrollFincas;
    private javax.swing.JLabel lblCopyright;
    private javax.swing.JLabel lblDesarrollo;
    private javax.swing.JLabel lblColombia;
    private javax.swing.JPanel pnlFooter;
    // End of variables declaration//GEN-END:variables
}
