package vista;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.TexturePaint;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import javax.swing.AbstractAction;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import navegacion.Navegacion;
import navegacion.Ruta;
import sesion.Sesion;

public class TarjetaFinca extends JPanel {

    private static final BufferedImage FONDO = cargarFondo();

    private String idFinca;
    private String nombreFinca;
    private boolean hover;

    // Constructor visual para NetBeans Design.
    public TarjetaFinca() {
        initComponents();
        configurarInteraccion();
    }

    public TarjetaFinca(JsonObject finca) {
        this();
        idFinca = texto(finca, "id_finca");
        nombreFinca = texto(finca, "nombre");
        mostrarDatos(finca);
    }

    private static BufferedImage cargarFondo() {
        try (var recurso = TarjetaFinca.class.getResourceAsStream("/images/fincas/fondo-finca.jpg")) {
            return recurso == null ? null
                    : ImageIO.read(new MemoryCacheImageInputStream(recurso));
        } catch (IOException e) {
            return null;
        }
    }

    private void mostrarDatos(JsonObject finca) {
        JsonElement idAdmin = finca.get("id_administrador");
        boolean tieneAdmin = idAdmin != null && !idAdmin.isJsonNull()
                && !idAdmin.getAsString().isBlank();
        String administrador = (tieneAdmin
                ? texto(finca, "nombres_admin") + " " + texto(finca, "apellidos_admin")
                : texto(finca, "nombres_prop") + " " + texto(finca, "apellidos_prop")).trim();

        lblNombre.setText("FINCA " + nombreFinca);
        lblAdministrador.setText("ADMINISTRADOR: " + administrador);
        lblUbicacion.setText("UBICACIÓN: " + texto(finca, "ubicacion"));
        lblHectareas.setText("HECTÁREAS: " + texto(finca, "hectareas"));

        for (JLabel label : new JLabel[]{lblNombre, lblAdministrador, lblUbicacion, lblHectareas}) {
            label.setToolTipText(label.getText());
        }
        getAccessibleContext().setAccessibleName(lblNombre.getText());
    }

    private String texto(JsonObject objeto, String clave) {
        JsonElement dato = objeto.get(clave);
        return dato != null && dato.isJsonPrimitive() ? dato.getAsString() : "";
    }

    private void configurarInteraccion() {
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFocusable(true);
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override public void mouseExited(MouseEvent e) {
                hover = contains(SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), TarjetaFinca.this));
                repaint();
            }

            @Override public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) abrirFinca();
            }
        };
        addMouseListener(mouse);
        for (JLabel label : new JLabel[]{lblNombre, lblAdministrador, lblUbicacion, lblHectareas}) {
            label.addMouseListener(mouse);
        }

        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke("ENTER"), "abrir");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke("SPACE"), "abrir");
        getActionMap().put("abrir", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                abrirFinca();
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    private void abrirFinca() {
        if (idFinca == null || idFinca.isBlank()) return;
        Sesion.setIdFinca(idFinca);
        Sesion.setNombreFinca(nombreFinca);
        Navegacion.irA(Ruta.INICIO);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int ancho = getWidth();
        int alto = getHeight() - 4;
        if (ancho < 1 || alto < 1) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D forma = new RoundRectangle2D.Float(0, 0, ancho, alto, 24, 24);

        for (int i = 4; i > 0; i--) {
            g2.setColor(new Color(0, 0, 0, hover ? 18 : 9));
            g2.fillRoundRect(0, i, ancho, alto, 24, 24);
        }

        if (FONDO != null) {
            // Equivalente a object-cover de React: ocupar todo sin deformar.
            double escala = Math.max(ancho / (double) FONDO.getWidth(),
                    alto / (double) FONDO.getHeight());
            double w = FONDO.getWidth() * escala;
            double h = FONDO.getHeight() * escala;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setPaint(new TexturePaint(FONDO,
                    new Rectangle2D.Double((ancho - w) / 2, (alto - h) / 2, w, h)));
        } else {
            g2.setColor(new Color(26, 77, 46));
        }
        g2.fill(forma);
        g2.setColor(new Color(18, 33, 40, hover ? 132 : 157));
        g2.fill(forma);
        if (hasFocus()) {
            g2.setColor(new Color(244, 227, 192));
            g2.draw(new RoundRectangle2D.Float(1, 1, ancho - 2, alto - 2, 22, 22));
        }
        g2.dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblNombre = new javax.swing.JLabel();
        lblAdministrador = new javax.swing.JLabel();
        lblUbicacion = new javax.swing.JLabel();
        lblHectareas = new javax.swing.JLabel();

        setBackground(new java.awt.Color(255, 255, 255));
        setOpaque(false);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(32, 32, 36, 32));
        setPreferredSize(new java.awt.Dimension(297, 174));
        lblNombre.setFont(new java.awt.Font("Segoe UI Semibold", 0, 18));
        lblNombre.setForeground(new java.awt.Color(244, 227, 192));
        lblNombre.setText("FINCA EL RUBI");
        lblAdministrador.setFont(new java.awt.Font("Segoe UI Semibold", 0, 12));
        lblAdministrador.setForeground(new java.awt.Color(224, 210, 184));
        lblAdministrador.setText("ADMINISTRADOR: PEPITO PERES");
        lblUbicacion.setFont(new java.awt.Font("Segoe UI Semibold", 0, 12));
        lblUbicacion.setForeground(new java.awt.Color(224, 210, 184));
        lblUbicacion.setText("UBICACIÓN: SUAZA");
        lblHectareas.setFont(new java.awt.Font("Segoe UI Semibold", 0, 12));
        lblHectareas.setForeground(new java.awt.Color(224, 210, 184));
        lblHectareas.setText("HECTÁREAS: 3");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblNombre, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addComponent(lblAdministrador, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addComponent(lblUbicacion, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addComponent(lblHectareas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addComponent(lblNombre, 26, 26, 26).addGap(7, 7, 7).addComponent(lblAdministrador, 20, 20, 20).addGap(6, 6, 6).addComponent(lblUbicacion, 20, 20, 20).addGap(6, 6, 6).addComponent(lblHectareas, 20, 20, 20))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblAdministrador;
    private javax.swing.JLabel lblUbicacion;
    private javax.swing.JLabel lblHectareas;
    // End of variables declaration//GEN-END:variables
}
