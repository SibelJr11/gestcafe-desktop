package componentes;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JComponent;
import modelo.Grafico;
import modelo.Grafico.Punto;
import modelo.Grafico.Serie;

/** Un solo componente para barras, líneas y ejes dobles, sin bibliotecas externas. */
public final class GraficoCafe extends JComponent {

    private static final Color VERDE = new Color(26, 77, 46);
    private static final Color VERDE_CLARO = new Color(46, 125, 50);
    private static final Color TEXTO = new Color(63, 63, 63);
    private static final Color EJE = new Color(110, 112, 121);
    private static final Color REJILLA = new Color(218, 226, 239);

    private final Grafico grafico;
    private final List<Rectangle> categorias = new ArrayList<>();
    private Rectangle leyendaIzquierda, leyendaDerecha;
    private boolean mostrarIzquierda = true, mostrarDerecha = true;

    public GraficoCafe(Grafico grafico) {
        this.grafico = grafico;
        setOpaque(false);
        setFont(new Font("Segoe UI", Font.PLAIN, 12));
        setToolTipText("");
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (leyendaIzquierda != null && leyendaIzquierda.contains(e.getPoint())) {
                    mostrarIzquierda = !mostrarIzquierda;
                    repaint();
                } else if (leyendaDerecha != null && leyendaDerecha.contains(e.getPoint())) {
                    mostrarDerecha = !mostrarDerecha;
                    repaint();
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics original) {
        super.paintComponent(original);
        categorias.clear();
        leyendaIzquierda = leyendaDerecha = null;
        if (grafico.puntos().isEmpty()) return;

        Graphics2D g = (Graphics2D) original.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(getFont());

        Escala izq = escala(false);
        Escala der = grafico.dobleEje() ? escala(true) : null;
        FontMetrics fm = g.getFontMetrics();
        int margenIzq = Math.max((int) (getWidth() * .09), fm.stringWidth(izq.texto(izq.tope())) + 13);
        int margenDer = Math.max((int) (getWidth() * .07),
                der == null ? 36 : fm.stringWidth(der.texto(der.tope())) + 13);
        Rectangle area = new Rectangle(margenIzq, 32,
                getWidth() - margenIzq - margenDer, getHeight() - 122);

        if (area.width >= 30 && area.height >= 20) {
            dibujarEje(g, area, izq, grafico.izquierda().eje(), false);
            if (der != null) dibujarEje(g, area, der, grafico.derecha().eje(), true);
            dibujarDatos(g, area, izq, der);
            dibujarCategorias(g, area);
            dibujarLeyenda(g);
        }
        g.dispose();
    }

    private void dibujarEje(Graphics2D g, Rectangle area, Escala escala, String titulo, boolean derecho) {
        int base = area.y + area.height;
        int x = derecho ? area.x + area.width : area.x;
        FontMetrics fm = g.getFontMetrics();
        g.setColor(EJE);
        textoCentrado(g, titulo, x, area.y - 18);

        for (int i = 0; i <= escala.marcas(); i++) {
            double valor = escala.paso() * i;
            int y = base - (int) Math.round(area.height * (double) i / escala.marcas());
            g.setColor(i == 0 ? EJE : REJILLA);
            g.drawLine(area.x, y, area.x + area.width, y);
            g.setColor(EJE);
            String etiqueta = escala.texto(valor);
            g.drawString(etiqueta, derecho ? x + 8 : x - 8 - fm.stringWidth(etiqueta),
                    y + (fm.getAscent() - fm.getDescent()) / 2);
        }
    }

    private void dibujarDatos(Graphics2D g, Rectangle area, Escala izq, Escala der) {
        List<Punto> puntos = grafico.puntos();
        double ancho = area.width / (double) puntos.size();
        double base = area.y + area.height;
        Color primaria = grafico.dobleEje() ? VERDE : VERDE_CLARO;
        Path2D linea = new Path2D.Double();

        for (int i = 0; i < puntos.size(); i++) {
            Punto p = puntos.get(i);
            double centro = area.x + ancho * (i + .5);
            double alto = area.height * (p.izquierda().doubleValue() / izq.tope());
            int inicio = (int) (area.x + ancho * i);
            int fin = (int) Math.ceil(area.x + ancho * (i + 1));
            categorias.add(new Rectangle(inicio, area.y, Math.max(1, fin - inicio), area.height));

            if (grafico.tipo() == Grafico.Tipo.LINEA) {
                if (i == 0) linea.moveTo(centro, base - alto);
                else linea.lineTo(centro, base - alto);
                continue;
            }

            // La distribución es equivalente al grupo de barras de ECharts.
            if (der != null) {
                double barra = ancho * .73 / 2.2;
                double separacion = barra * .2;
                double comienzo = centro - barra - separacion / 2;
                if (mostrarIzquierda) barra(g, comienzo, base, barra, alto, primaria);
                double altoDerecha = area.height * (p.derecha().doubleValue() / der.tope());
                if (mostrarDerecha) barra(g, comienzo + barra + separacion,
                        base, barra, altoDerecha, VERDE_CLARO);
            } else if (mostrarIzquierda) {
                double barra = ancho * .62;
                barra(g, centro - barra / 2, base, barra, alto, primaria);
            }
        }

        if (grafico.tipo() == Grafico.Tipo.LINEA && mostrarIzquierda) {
            g.setColor(primaria);
            g.setStroke(new BasicStroke(2f));
            g.draw(linea);
            for (int i = 0; i < puntos.size(); i++) {
                double x = area.x + ancho * (i + .5);
                double y = base - area.height * (puntos.get(i).izquierda().doubleValue() / izq.tope());
                g.fillOval((int) Math.round(x - 3), (int) Math.round(y - 3), 6, 6);
            }
            g.setStroke(new BasicStroke(1f));
        }
    }

    private void barra(Graphics2D g, double x, double base, double ancho, double alto, Color color) {
        if (alto <= 0) return;
        g.setColor(color);
        g.fill(new Rectangle2D.Double(x, base - alto, Math.max(.5, ancho), alto));
    }

    private void dibujarCategorias(Graphics2D g, Rectangle area) {
        int cantidad = grafico.puntos().size();
        double ancho = area.width / (double) cantidad;
        int base = area.y + area.height;
        boolean rotar = cantidad > 4;
        int cada = Math.max(1, (int) Math.ceil((rotar ? 16 : 35) / ancho));

        g.setColor(EJE);
        g.setFont(getFont().deriveFont(10f));
        FontMetrics fm = g.getFontMetrics();
        for (int i = 0; i < cantidad; i += cada) {
            int x = (int) Math.round(area.x + ancho * (i + .5));
            String nombre = acortar(grafico.puntos().get(i).categoria(),
                    rotar ? 73 : Math.max(10, (int) ancho - 8), fm);
            if (rotar) {
                Graphics2D etiqueta = (Graphics2D) g.create();
                etiqueta.translate(x, base + 12);
                etiqueta.rotate(-Math.PI / 4);
                etiqueta.drawString(nombre, -fm.stringWidth(nombre), 0);
                etiqueta.dispose();
            } else {
                textoCentrado(g, nombre, x, base + 16);
            }
        }
        g.setFont(getFont());
        if (!grafico.ejeX().isBlank()) {
            int x = getWidth() - 4 - g.getFontMetrics().stringWidth(grafico.ejeX());
            g.drawString(grafico.ejeX(), x, base + 17);
        }
    }

    private void dibujarLeyenda(Graphics2D g) {
        FontMetrics fm = g.getFontMetrics();
        int anchoIzq = 31 + fm.stringWidth(grafico.izquierda().nombre());
        int anchoDer = grafico.dobleEje() ? 31 + fm.stringWidth(grafico.derecha().nombre()) : 0;
        int x = Math.max(0, (getWidth() - anchoIzq - (grafico.dobleEje() ? 12 + anchoDer : 0)) / 2);
        int y = getHeight() - 26;
        leyendaIzquierda = leyenda(g, x, y, grafico.izquierda().nombre(),
                grafico.dobleEje() ? VERDE : VERDE_CLARO, mostrarIzquierda, anchoIzq);
        if (grafico.dobleEje()) {
            leyendaDerecha = leyenda(g, x + anchoIzq + 12, y, grafico.derecha().nombre(),
                    VERDE_CLARO, mostrarDerecha, anchoDer);
        }
    }

    private Rectangle leyenda(Graphics2D g, int x, int y, String nombre, Color color,
            boolean visible, int ancho) {
        g.setColor(visible ? color : new Color(180, 185, 190));
        g.fillRoundRect(x, y - 7, 25, 14, 5, 5);
        g.setColor(visible ? TEXTO : EJE);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(nombre, x + 30, y + (fm.getAscent() - fm.getDescent()) / 2);
        return new Rectangle(x, y - 11, ancho, 22);
    }

    private void textoCentrado(Graphics2D g, String texto, int x, int y) {
        int inicio = x - g.getFontMetrics().stringWidth(texto) / 2;
        g.drawString(texto, Math.max(0, Math.min(inicio,
                getWidth() - g.getFontMetrics().stringWidth(texto))), y);
    }

    private String acortar(String texto, int ancho, FontMetrics fm) {
        if (fm.stringWidth(texto) <= ancho) return texto;
        while (!texto.isEmpty() && fm.stringWidth(texto + "…") > ancho) {
            texto = texto.substring(0, texto.length() - 1);
        }
        return texto + "…";
    }

    private Escala escala(boolean derecha) {
        double maximo = grafico.puntos().stream()
                .mapToDouble(p -> (derecha ? p.derecha() : p.izquierda()).doubleValue())
                .max().orElse(0);
        return Escala.para(maximo);
    }

    private record Escala(double paso, int marcas) {
        double tope() { return paso * marcas; }

        static Escala para(double maximo) {
            if (maximo < 0.000001) return new Escala(maximo > 0 ? 0.000001 : 1, 5);
            double objetivo = maximo / 5;
            double potencia = Math.pow(10, Math.floor(Math.log10(objetivo)));
            double razon = objetivo / potencia;
            double paso = (razon < 1.5 ? 1 : razon < 2.5 ? 2
                    : razon < 4 ? 3 : razon < 7 ? 5 : 10) * potencia;
            int marcas = Math.max(1, (int) Math.ceil(maximo / paso - 1e-10));
            if (!Double.isFinite(paso * marcas) || paso <= 0) return new Escala(maximo, 1);
            return new Escala(paso, marcas);
        }

        String texto(double valor) {
            NumberFormat formato = NumberFormat.getNumberInstance(Locale.US);
            formato.setMaximumFractionDigits(Math.max(0, Math.min(6,
                    BigDecimal.valueOf(paso).stripTrailingZeros().scale())));
            return formato.format(valor);
        }
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        if (leyendaIzquierda != null && leyendaIzquierda.contains(e.getPoint())) {
            return (mostrarIzquierda ? "Ocultar " : "Mostrar ") + grafico.izquierda().nombre();
        }
        if (leyendaDerecha != null && leyendaDerecha.contains(e.getPoint())) {
            return (mostrarDerecha ? "Ocultar " : "Mostrar ") + grafico.derecha().nombre();
        }
        for (int i = 0; i < categorias.size(); i++) {
            if (categorias.get(i).contains(e.getPoint())) {
                Punto p = grafico.puntos().get(i);
                String html = "<html><b>" + escapar(p.categoria()) + "</b>";
                if (mostrarIzquierda) html += "<br>" + detalle(grafico.izquierda(), p.izquierda());
                if (grafico.dobleEje() && mostrarDerecha) {
                    html += "<br>" + detalle(grafico.derecha(), p.derecha());
                }
                return html + "</html>";
            }
        }
        return null;
    }

    private String detalle(Serie serie, BigDecimal valor) {
        NumberFormat formato = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CO"));
        formato.setMaximumFractionDigits(Math.max(0, Math.min(12, valor.scale())));
        String cantidad = formato.format(valor);
        return escapar(serie.nombre()) + ": " + (serie.moneda() ? "$ " + cantidad + " COP" : cantidad + " kg");
    }

    private String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
