package vista;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.TexturePaint;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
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

    private static final String IMAGEN_WEB =
            "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSX1uqGu7SZaAtCy1btlDXK8bAW-6TzhdyV-Q&s";
    private static final BufferedImage FONDO_LOCAL = cargarFondoLocal();
    private static volatile BufferedImage fondoWeb;
    private static boolean imagenConsultada;

    private String idFinca;
    private String nombreFinca;
    private boolean hover;
    private BufferedImage imagenEscalada;
    private BufferedImage fuenteEscalada;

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

    private static BufferedImage cargarFondoLocal() {
        try (var recurso = TarjetaFinca.class.getResourceAsStream("/images/home.jpg")) {
            if (recurso == null) return null;
            return ImageIO.read(new MemoryCacheImageInputStream(recurso));
        } catch (IOException e) {
            return null;
        }
    }

    // Se invoca fuera del hilo de Swing. Todas las tarjetas comparten la misma imagen.
    static synchronized boolean cargarFondoWeb() throws IOException, InterruptedException {
        if (imagenConsultada) return fondoWeb != null;
        imagenConsultada = true;

        HttpClient cliente = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(4)).build();
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(IMAGEN_WEB))
                .timeout(Duration.ofSeconds(5)).GET().build();
        HttpResponse<byte[]> respuesta = cliente.send(peticion,
                HttpResponse.BodyHandlers.ofByteArray());

        if (respuesta.statusCode() == 200 && respuesta.body().length <= 2_000_000) {
            fondoWeb = ImageIO.read(new MemoryCacheImageInputStream(
                    new ByteArrayInputStream(respuesta.body())));
        }
        return fondoWeb != null;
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

        BufferedImage fuente = fondoWeb != null ? fondoWeb : FONDO_LOCAL;
        if (fuente != null) {
            prepararImagen(fuente, ancho, alto);
            g2.setPaint(new TexturePaint(imagenEscalada, new Rectangle(0, 0, ancho, alto)));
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

    // Equivalente a object-fit: cover; conserva la proporción original de la fotografía.
    private void prepararImagen(BufferedImage fuente, int ancho, int alto) {
        if (fuente == fuenteEscalada && imagenEscalada != null
                && imagenEscalada.getWidth() == ancho && imagenEscalada.getHeight() == alto) return;

        fuenteEscalada = fuente;
        imagenEscalada = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        double escala = Math.max(ancho / (double) fuente.getWidth(),
                alto / (double) fuente.getHeight());
        int w = (int) Math.ceil(fuente.getWidth() * escala);
        int h = (int) Math.ceil(fuente.getHeight() * escala);
        Graphics2D g = imagenEscalada.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(fuente, (ancho - w) / 2, (alto - h) / 2, w, h, null);
        g.dispose();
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
