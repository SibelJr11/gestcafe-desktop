package componentes;

import static componentes.EstiloGestion.*;
import java.awt.*;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import modelo.VentaCafe;
import modelo.VentasTableModel;

/** Estilos y controles dinámicos del JTable diseñado en NetBeans. */
public final class TablaVentas {

    public static final int ALTO_FILA = 72;
    public static final int ALTO_ENCABEZADO = 44;
    private static final int[] ANCHOS = {335, 90, 107, 152, 187, 176};
    private static final int[] MINIMOS = {190, 55, 65, 105, 125, 115};

    private TablaVentas() {}

    public static void configurar(JTable tabla, VentasTableModel modelo, Consumer<VentaCafe> editar) {
        tabla.setModel(modelo);
        tabla.setFont(fuente(Font.PLAIN, 14));
        tabla.setBackground(Color.WHITE);
        tabla.setForeground(TEXTO);
        tabla.setRowHeight(ALTO_FILA);
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(BORDE);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setSelectionBackground(Color.WHITE);
        tabla.setSelectionForeground(TEXTO);
        tabla.setFillsViewportHeight(false);
        tabla.setRowSelectionAllowed(false);
        tabla.setColumnSelectionAllowed(false);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tabla.getTableHeader().setOpaque(true);
        tabla.getTableHeader().setBackground(VERDE);
        tabla.getTableHeader().setForeground(new Color(224, 210, 184));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setResizingAllowed(false);
        tabla.getTableHeader().setPreferredSize(new Dimension(0, ALTO_ENCABEZADO));
        tabla.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean s, boolean f, int fila, int columna) {
                super.getTableCellRendererComponent(t, v, false, false, fila, columna);
                setFont(fuente(Font.BOLD, 14));
                setForeground(new Color(224, 210, 184));
                setBackground(VERDE);
                setHorizontalAlignment(LEFT);
                setOpaque(true);
                setBorder(new EmptyBorder(0, 12, 0, 4));
                return this;
            }
        });

        for (int i = 0; i < ANCHOS.length; i++) {
            var columna = tabla.getColumnModel().getColumn(i);
            columna.setMinWidth(MINIMOS[i]);
            columna.setPreferredWidth(ANCHOS[i]);
            columna.setCellRenderer(new CeldaTexto(i == 0 || i == 3 ? Font.BOLD : Font.PLAIN,
                    i == 3 ? 17 : 14));
        }
        tabla.getColumnModel().getColumn(4).setCellRenderer(new TipoCafeRenderer());
        tabla.getColumnModel().getColumn(5).setCellRenderer(new EditarCelda(editar));
        tabla.getColumnModel().getColumn(5).setCellEditor(new EditarCelda(editar));
    }

    /** Conserva el JTable de Design y permite desplazamiento si no caben sus columnas. */
    public static void configurarScroll(JScrollPane scroll, JTable tabla) {
        scroll.setColumnHeaderView(tabla.getTableHeader());
        scroll.setBorder(null);
        scroll.setViewportBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getColumnHeader().setBackground(VERDE);
        scroll.getHorizontalScrollBar().setUnitIncrement(24);
        scroll.getViewport().addChangeListener(e -> ajustarAncho(tabla, scroll.getViewport().getWidth()));
    }

    private static void ajustarAncho(JTable tabla, int ancho) {
        if (ancho <= 0) return;
        int minimo = 0;
        for (int valor : MINIMOS) minimo += valor;

        int modo = ancho < minimo ? JTable.AUTO_RESIZE_OFF : JTable.AUTO_RESIZE_ALL_COLUMNS;
        if (tabla.getAutoResizeMode() != modo) {
            tabla.setAutoResizeMode(modo);
            if (modo == JTable.AUTO_RESIZE_OFF) {
                for (int i = 0; i < ANCHOS.length; i++) {
                    tabla.getColumnModel().getColumn(i).setWidth(ANCHOS[i]);
                }
            }
            tabla.revalidate();
        }
    }

    private static final class CeldaTexto extends DefaultTableCellRenderer {
        private final Font font;
        CeldaTexto(int estilo, int tamano) { font = fuente(estilo, tamano); }

        @Override public Component getTableCellRendererComponent(JTable t, Object v,
                boolean s, boolean f, int fila, int columna) {
            super.getTableCellRendererComponent(t, v, false, false, fila, columna);
            setFont(font);
            setForeground(TEXTO);
            setBackground(Color.WHITE);
            setHorizontalAlignment(LEFT);
            setOpaque(true);
            setBorder(new EmptyBorder(0, 12, 0, 5));
            setToolTipText(String.valueOf(v));
            return this;
        }
    }

    private static final class TipoCafeRenderer extends JPanel implements TableCellRenderer {
        private final JLabel badge = new JLabel("", SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };

        TipoCafeRenderer() {
            super(new FlowLayout(FlowLayout.CENTER, 0, 19));
            setBackground(Color.WHITE);
            badge.setFont(fuente(Font.BOLD, 14));
            badge.setOpaque(false);
            badge.setBorder(new EmptyBorder(4, 12, 4, 12));
            add(badge);
        }

        @Override public Component getTableCellRendererComponent(JTable t, Object v,
                boolean s, boolean f, int fila, int columna) {
            String tipo = String.valueOf(v);
            badge.setText(tipo);
            badge.setBackground(switch (tipo) {
                case "CAFÉ VERDE" -> new Color(0x2E7D32);
                case "CAFÉ SECO" -> new Color(0xEFF170);
                case "PASILLA" -> new Color(0x553A07);
                default -> FONDO;
            });
            badge.setForeground(tipo.equals("CAFÉ VERDE") || tipo.equals("PASILLA") ? CREMA : TITULO);
            badge.setPreferredSize(null);
            badge.setPreferredSize(new Dimension(badge.getPreferredSize().width, 32));
            setSize(t.getCellRect(fila, columna, false).getSize());
            doLayout();
            return this;
        }
    }

    private static final class EditarCelda extends AbstractCellEditor
            implements TableCellRenderer, TableCellEditor {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 11));
        private final JButton boton = boton("Editar", null, 93, 48);
        private VentaCafe venta;

        EditarCelda(Consumer<VentaCafe> editar) {
            panel.setBackground(Color.WHITE);
            panel.setBorder(new EmptyBorder(0, 12, 0, 0));
            boton.setIcon(new ImageIcon(TablaVentas.class.getResource("/images/ventas/editar.png")));
            panel.add(boton);
            boton.addActionListener(e -> {
                VentaCafe seleccion = venta;
                fireEditingStopped();
                if (seleccion != null && seleccion.tieneId()) editar.accept(seleccion);
            });
        }

        private VentaCafe obtener(JTable tabla, int fila) {
            return ((VentasTableModel) tabla.getModel()).getVenta(tabla.convertRowIndexToModel(fila));
        }

        @Override public Component getTableCellRendererComponent(JTable t, Object v,
                boolean s, boolean f, int fila, int columna) {
            boton.setEnabled(t.isEnabled() && obtener(t, fila).tieneId());
            panel.setSize(t.getCellRect(fila, columna, false).getSize());
            panel.doLayout();
            return panel;
        }

        @Override public Component getTableCellEditorComponent(JTable t, Object v,
                boolean s, int fila, int columna) {
            venta = obtener(t, fila);
            boton.setEnabled(t.isEnabled() && venta.tieneId());
            return panel;
        }

        @Override public Object getCellEditorValue() { return "Editar"; }
    }
}
