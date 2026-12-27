package vista;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.net.URL;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicLabelUI;
import sesion.Sesion;

public class PanelInicio extends javax.swing.JPanel {

    private static final int MARGEN = 24;
    private static final int ANCHO_DESCRIPCION = 672;
    private static final int PUNTO_CORTE = 768;
    private static final Color CAPA_OSCURA = new Color(0, 0, 0, 179);
    private static final String DESCRIPCION =
            "GestCafe. La plataforma diseñada para optimizar la gestión de tu finca cafetera. "
            + "Controla la producción, administra trabajadores y realiza pagos "
            + "de forma sencilla y eficiente.";

    private final Image fondo;
    private final String titulo;

    public PanelInicio() {
        initComponents();
        fondo = cargarFondo();
        titulo = crearTitulo(Sesion.getNombreFinca());
        configurarDistribucion();
        ajustarTextos();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                ajustarTextos();
            }
        });
    }

    private Image cargarFondo() {
        URL recurso = getClass().getResource("/images/home.jpg");
        return recurso == null ? null : new ImageIcon(recurso).getImage();
    }

    private void configurarDistribucion() {
        setBackground(new Color(26, 77, 46));
        setMinimumSize(new Dimension(0, 0));

        GridBagLayout layout = (GridBagLayout) getLayout();

        GridBagConstraints posicion = new GridBagConstraints();
        posicion.gridx = 0;
        posicion.gridy = 0;
        posicion.anchor = GridBagConstraints.CENTER;
        posicion.insets = new Insets(0, MARGEN, 24, MARGEN);
        layout.setConstraints(lblTitulo, posicion);

        posicion.gridy = 1;
        posicion.insets = new Insets(0, MARGEN, 0, MARGEN);
        layout.setConstraints(lblDescripcion, posicion);
    }

    private String crearTitulo(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return "¡Bienvenido a GestCafe!";
        }

        Locale espanol = Locale.forLanguageTag("es");
        StringBuilder nombreFormateado = new StringBuilder();

        for (String palabra : nombre.strip().toLowerCase(espanol).split("\\s+")) {
            if (nombreFormateado.length() > 0) {
                nombreFormateado.append(' ');
            }
            nombreFormateado.append(palabra.substring(0, 1).toUpperCase(espanol))
                    .append(palabra.substring(1));
        }

        return "¡Bienvenido a Finca Cafetera " + nombreFormateado + "!";
    }

    private void ajustarTextos() {
        int anchoPanel = getWidth() > 0 ? getWidth() : getPreferredSize().width;
        int anchoDisponible = Math.max(1, anchoPanel - 2 * MARGEN);
        boolean compacto = anchoPanel < PUNTO_CORTE;

        configurarTexto(lblTitulo, titulo, Font.BOLD, compacto ? 36 : 60, compacto ? 40 : 60,
                anchoDisponible);
        configurarTexto(lblDescripcion, DESCRIPCION, Font.PLAIN,
                compacto ? 18 : 20, 28, Math.min(anchoDisponible, ANCHO_DESCRIPCION));

        revalidate();
        repaint();
    }

    private void configurarTexto(JLabel etiqueta, String texto, int estilo,
            int tamano, int altoLinea, int ancho) {

        Font fuente = new Font("Segoe UI", estilo, tamano);
        etiqueta.setFont(fuente);
        etiqueta.setText(texto);
        FontMetrics medidas = etiqueta.getFontMetrics(fuente);

        List<String> lineas = new ArrayList<>();
        String linea = "";

        for (String palabra : texto.split("\\s+")) {
            String candidata = linea.isEmpty() ? palabra : linea + " " + palabra;

            if (!linea.isEmpty() && medidas.stringWidth(candidata) > ancho) {
                lineas.add(linea);
                linea = palabra;
            } else {
                linea = candidata;
            }
        }

        lineas.add(linea);
        etiqueta.setUI(new TextoCentrado(lineas, altoLinea));
    }

    // Conserva los JLabel del diseñador y reproduce el interlineado de Tailwind.
    private static final class TextoCentrado extends BasicLabelUI {

        private final List<String> lineas;
        private final int altoLinea;

        TextoCentrado(List<String> lineas, int altoLinea) {
            this.lineas = List.copyOf(lineas);
            this.altoLinea = altoLinea;
        }

        @Override
        public Dimension getPreferredSize(JComponent componente) {
            FontMetrics medidas = componente.getFontMetrics(componente.getFont());
            int ancho = lineas.stream().mapToInt(medidas::stringWidth).max().orElse(0);
            return new Dimension(ancho, lineas.size() * altoLinea);
        }

        @Override
        public void paint(Graphics g, JComponent componente) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(componente.getFont());
                g2.setColor(componente.getForeground());
                FontMetrics medidas = g2.getFontMetrics();
                int y = (componente.getHeight() - lineas.size() * altoLinea) / 2
                        + (altoLinea - medidas.getHeight()) / 2 + medidas.getAscent();

                for (String linea : lineas) {
                    int x = (componente.getWidth() - medidas.stringWidth(linea)) / 2;
                    g2.drawString(linea, x, y);
                    y += altoLinea;
                }
            } finally {
                g2.dispose();
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            dibujarFondo(g2);
            g2.setColor(CAPA_OSCURA);
            g2.fillRect(0, 0, getWidth(), getHeight());
        } finally {
            g2.dispose();
        }
    }

    private void dibujarFondo(Graphics2D g2) {
        if (fondo == null || getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        int anchoImagen = fondo.getWidth(this);
        int altoImagen = fondo.getHeight(this);

        if (anchoImagen <= 0 || altoImagen <= 0) {
            return;
        }

        // Equivalente a object-cover de CSS: llenar sin deformar.
        double escala = Math.max((double) getWidth() / anchoImagen,
                (double) getHeight() / altoImagen);

        int ancho = (int) Math.ceil(anchoImagen * escala);
        int alto = (int) Math.ceil(altoImagen * escala);
        int x = (getWidth() - ancho) / 2;
        int y = (getHeight() - alto) / 2;

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(fondo, x, y, ancho, alto, this);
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
