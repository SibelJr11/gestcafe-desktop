package componentes;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Colores y componentes visuales del módulo, sin cambiar el tema global. */
public final class EstiloGestion {
    public static final Color VERDE = new Color(26, 77, 46);
    public static final Color CREMA = new Color(244, 227, 192);
    public static final Color FONDO = new Color(229, 231, 235);
    public static final Color TEXTO = new Color(63, 63, 63);
    public static final Color TITULO = new Color(27, 27, 27);
    public static final Color BORDE = new Color(209, 213, 219);
    public static final Color CAMPO = new Color(249, 250, 251);

    private EstiloGestion() {}

    public static Font fuente(int estilo, int tamano) {
        return new Font("Segoe UI", estilo, tamano);
    }

    public static JLabel etiqueta(String texto, int estilo, int tamano) {
        JLabel label = new JLabel(texto);
        label.setFont(fuente(estilo, tamano));
        label.setForeground(TEXTO);
        return label;
    }

    public static Icon icono(String nombre) {
        if (nombre == null) return null;
        var recurso = EstiloGestion.class.getResource("/images/gestion/" + nombre + ".png");
        return recurso != null ? new ImageIcon(recurso) : null;
    }

    public static JButton boton(String texto, String icono, int ancho, int alto) {
        JButton boton = new JButton(texto, icono(icono)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fondo = !isEnabled() ? BORDE
                        : getModel().isPressed() ? new Color(20, 60, 36)
                        : VERDE;
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                if (isFocusOwner()) {
                    g2.setColor(new Color(128, 174, 138));
                    g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        boton.setFont(fuente(Font.BOLD, 13));
        boton.setForeground(CREMA);
        boton.setBackground(VERDE);
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(0, 5, 0, 5));
        boton.setIconTextGap(5);
        boton.setHorizontalAlignment(SwingConstants.CENTER);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (ancho > 0) boton.setPreferredSize(new Dimension(ancho, alto));
        else boton.setPreferredSize(new Dimension(boton.getPreferredSize().width + 24, alto));
        return boton;
    }

    public static JTextField campo(String placeholder) {
        JTextField campo = new JTextField();
        campo.setFont(fuente(Font.PLAIN, 14));
        campo.setBackground(CAMPO);
        campo.setForeground(TITULO);
        campo.putClientProperty("JTextField.placeholderText", placeholder);
        campo.putClientProperty("FlatLaf.style", "arc: 8");
        campo.setPreferredSize(new Dimension(280, 38));
        campo.getAccessibleContext().setAccessibleName(placeholder);
        return campo;
    }

    /** Buscador con la misma apariencia en Windows, Linux y cualquier LookAndFeel. */
    public static JTextField buscador() {
        JTextField campo = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CAMPO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
                g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                Icon lupa = icono("MagnifyingGlass");
                if (lupa != null) lupa.paintIcon(this, g2, 9, (getHeight()-lupa.getIconHeight())/2);
                if (getText().isEmpty() && !isFocusOwner()) {
                    g2.setColor(new Color(156, 163, 175));
                    g2.setFont(getFont());
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString("Buscar empleado...", 36, (getHeight()-fm.getHeight())/2+fm.getAscent());
                }
                g2.dispose();
            }
        };
        campo.setFont(fuente(Font.PLAIN, 14));
        campo.setBackground(CAMPO);
        campo.setForeground(TITULO);
        campo.setOpaque(false);
        campo.setBorder(new javax.swing.border.AbstractBorder() {
            @Override public Insets getBorderInsets(Component c, Insets insets) {
                insets.set(0, 36, 0, 10);
                return insets;
            }
            @Override public Insets getBorderInsets(Component c) {
                return new Insets(0, 36, 0, 10);
            }
            @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BORDE);
                g2.drawRoundRect(x, y, w-1, h-1, 12, 12);
                g2.dispose();
            }
        });
        campo.setPreferredSize(new Dimension(288, 34));
        campo.getAccessibleContext().setAccessibleName("Buscar empleado");
        return campo;
    }

    public static JPanel transparente(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel tarjeta(LayoutManager layout, int padding) {
        JPanel panel = new JPanel(layout) {
            @Override
            public Dimension getMinimumSize() {
                return new Dimension(0, getPreferredSize().height);
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                for (int i = 4; i >= 1; i--) {
                    g2.setColor(new Color(0, 0, 0, 7));
                    g2.fillRoundRect(0, i, getWidth(), Math.max(0, getHeight() - i), 17, 17);
                }
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), Math.max(0, getHeight() - 4), 16, 16);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(padding, padding, padding + 4, padding));
        return panel;
    }

    public static JPanel columna() {
        JPanel panel = transparente(null);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }
}
