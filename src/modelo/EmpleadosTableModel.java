package modelo;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import utils.Formateador;

public class EmpleadosTableModel extends AbstractTableModel {

    private static final String[] COLUMNAS = {
        "Empleado",
        "Kilos",
        "Salario",
        "Adelantos",
        "Total a pagar",
        "Opciones"
    };

    private List<EmpleadoTabla> empleados = new ArrayList<>();

    public void setEmpleados(List<EmpleadoTabla> empleados) {
        this.empleados = new ArrayList<>(empleados);
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return empleados.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public Object getValueAt(int fila, int columna) {

        EmpleadoTabla empleado = empleados.get(fila);

        return switch (columna) {
            case 0 -> empleado.getNombre();
            case 1 -> empleado.getKilos();
            case 2 -> Formateador.convertirAPesosColombianos(
                    empleado.getSalario());
            case 3 -> Formateador.convertirAPesosColombianos(
                    empleado.getAdelantos());
            case 4 -> Formateador.convertirAPesosColombianos(
                    empleado.getTotalPagar());
            case 5 -> "";
            default -> null;
        };
    }

    @Override
    public boolean isCellEditable(int fila, int columna) {
        return columna == 5;
    }

    public EmpleadoTabla getEmpleado(int fila) {
        return empleados.get(fila);
    }
}