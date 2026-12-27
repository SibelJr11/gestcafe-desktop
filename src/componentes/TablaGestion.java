package componentes;

import java.awt.*;
import java.util.function.BiConsumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import modelo.EmpleadoTabla;
import modelo.EmpleadosTableModel;

/** JTable ajustable al ancho disponible, con desplazamiento horizontal si es necesario. */
public final class TablaGestion extends JTable {
    private static final int[] ANCHOS = {190, 65, 112, 112, 130, 445};
    private static final int[] MINIMOS = {145, 56, 100, 100, 115, 436};
    private static final int ALTURA_FILA = 72;
    private static final int ALTURA_ENCABEZADO = 44;

    public TablaGestion(EmpleadosTableModel modelo,
            BiConsumer<OpcionesEmpleado.Accion, EmpleadoTabla> accion) {
        super(modelo);
        setBackground(Color.WHITE);
        setForeground(EstiloGestion.TEXTO);
        setFont(EstiloGestion.fuente(Font.PLAIN, 14));
        setRowHeight(ALTURA_FILA);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(EstiloGestion.BORDE);
        setIntercellSpacing(new Dimension(0, 1));
        setSelectionBackground(Color.WHITE);
        setSelectionForeground(EstiloGestion.TEXTO);
        setRowSelectionAllowed(false);
        setColumnSelectionAllowed(false);
        setAutoResizeMode(AUTO_RESIZE_ALL_COLUMNS);
        getTableHeader().setReorderingAllowed(false);
        getTableHeader().setResizingAllowed(false);
        getTableHeader().setPreferredSize(new Dimension(0, ALTURA_ENCABEZADO));
        getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(table, value, false, false, row, column);
                setBackground(EstiloGestion.VERDE);
                setForeground(new Color(224, 210, 184));
                setFont(EstiloGestion.fuente(Font.BOLD, 14));
                setHorizontalAlignment(LEFT);
                setBorder(new EmptyBorder(0, 12, 0, 4));
                return this;
            }
        });
        for (int i = 0; i < ANCHOS.length; i++) {
            var columna = getColumnModel().getColumn(i);
            columna.setMinWidth(MINIMOS[i]);
            columna.setPreferredWidth(ANCHOS[i]);
            if (i == 5) {
                columna.setCellRenderer(new OpcionesEmpleado(accion));
                columna.setCellEditor(new OpcionesEmpleado(accion));
            } else if (i == 0) {
                columna.setCellRenderer((tabla, valor, selected, focused, fila, col) -> {
                    JTextArea nombre = new JTextArea(String.valueOf(valor));
                    nombre.setEditable(false);
                    nombre.setLineWrap(true);
                    nombre.setWrapStyleWord(true);
                    nombre.setOpaque(true);
                    nombre.setBackground(Color.WHITE);
                    nombre.setForeground(EstiloGestion.TEXTO);
                    nombre.setFont(EstiloGestion.fuente(Font.BOLD, 14));
                    nombre.setBorder(new EmptyBorder(0, 12, 0, 8));
                    int ancho = tabla.getColumnModel().getColumn(col).getWidth();
                    nombre.setSize(Math.max(1, ancho), Short.MAX_VALUE);
                    int alto = nombre.getPreferredSize().height;
                    int margen = Math.max(4, (tabla.getRowHeight(fila) - alto) / 2);
                    nombre.setBorder(new EmptyBorder(margen, 12, 0, 8));
                    nombre.setToolTipText(String.valueOf(valor));
                    return nombre;
                });
            } else {
                columna.setCellRenderer(crearRenderizador(i == 1 ? Font.PLAIN : Font.BOLD,
                        i == 1 ? 14 : 17));
            }
        }
    }

    private DefaultTableCellRenderer crearRenderizador(int estilo, int tamano) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object valor,
                    boolean seleccionado, boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(tabla, valor, false, false, fila, columna);
                setFont(EstiloGestion.fuente(estilo, tamano));
                setForeground(EstiloGestion.TEXTO);
                setBackground(Color.WHITE);
                setHorizontalAlignment(LEFT);
                setBorder(new EmptyBorder(0, 12, 0, 5));
                setToolTipText(String.valueOf(valor));
                return this;
            }
        };
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        if (getParent() instanceof JViewport viewport && getColumnModel() != null) {
            int minimo = 0;
            for (int i = 0; i < getColumnCount(); i++) minimo += getColumnModel().getColumn(i).getMinWidth();
            return viewport.getWidth() >= minimo;
        }
        return super.getScrollableTracksViewportWidth();
    }

    @Override
    public void doLayout() {
        if (!getScrollableTracksViewportWidth()) {
            for (int i = 0; i < getColumnCount(); i++)
                getColumnModel().getColumn(i).setWidth(getColumnModel().getColumn(i).getPreferredWidth());
        } else {
            super.doLayout();
        }
    }

    public JScrollPane crearScroll() {
        JScrollPane scroll = new JScrollPane(this, ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_ALWAYS) {
            @Override
            public Dimension getPreferredSize() {
                int barra = getHorizontalScrollBar().getPreferredSize().height;
                return new Dimension(1060, ALTURA_ENCABEZADO + getRowCount() * ALTURA_FILA + barra + 2);
            }

            @Override
            public Dimension getMinimumSize() {
                return new Dimension(100, getPreferredSize().height);
            }
        };
        scroll.setColumnHeaderView(getTableHeader());
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getHorizontalScrollBar().setUnitIncrement(24);
        scroll.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) { scroll.revalidate(); }
        });
        return scroll;
    }
}
