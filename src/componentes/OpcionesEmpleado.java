package componentes;

import java.awt.*;
import java.util.function.BiConsumer;
import javax.swing.*;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import modelo.EmpleadoTabla;
import modelo.EmpleadosTableModel;

public class OpcionesEmpleado extends AbstractCellEditor implements TableCellRenderer, TableCellEditor {
    public enum Accion { KILOS, ADELANTOS, HISTORIAL, PAGAR }

    private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 11));
    private final JButton btnHistorial;
    private final BiConsumer<Accion, EmpleadoTabla> ejecutarAccion;
    private EmpleadoTabla empleado;

    public OpcionesEmpleado(BiConsumer<Accion, EmpleadoTabla> ejecutarAccion) {
        this.ejecutarAccion = ejecutarAccion;
        panel.setOpaque(true);
        panel.setBackground(Color.WHITE);
        panel.add(crearBoton("Kilos", "Scale", Accion.KILOS, 88));
        panel.add(crearBoton("Adelantos", "Banknotes", Accion.ADELANTOS, 115));
        btnHistorial = crearBoton("Historial", "Clock", Accion.HISTORIAL, 105);
        panel.add(btnHistorial);
        panel.add(crearBoton("Pagar", "CurrencyDollar", Accion.PAGAR, 88));
    }

    private JButton crearBoton(String texto, String icono, Accion accion, int ancho) {
        JButton btn = EstiloGestion.boton(texto, icono, ancho, 48);
        btn.addActionListener(e -> {
            EmpleadoTabla seleccionado = empleado;
            fireEditingStopped();
            if (seleccionado != null) ejecutarAccion.accept(accion, seleccionado);
        });
        return btn;
    }

    private EmpleadoTabla obtenerEmpleado(JTable tabla, int fila) {
        return ((EmpleadosTableModel) tabla.getModel()).getEmpleado(tabla.convertRowIndexToModel(fila));
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor,
            boolean seleccionado, boolean foco, int fila, int columna) {
        btnHistorial.setEnabled(obtenerEmpleado(tabla, fila).getKilos() > 0 && tabla.isEnabled());
        for (Component c : panel.getComponents())
            if (c != btnHistorial) c.setEnabled(tabla.isEnabled());
        panel.setSize(tabla.getCellRect(fila, columna, false).getSize());
        panel.doLayout();
        return panel;
    }

    @Override
    public Component getTableCellEditorComponent(JTable tabla, Object valor,
            boolean seleccionado, int fila, int columna) {
        empleado = obtenerEmpleado(tabla, fila);
        btnHistorial.setEnabled(empleado.getKilos() > 0);
        return panel;
    }

    @Override
    public Object getCellEditorValue() { return ""; }
}
