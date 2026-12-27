package modelo;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.table.AbstractTableModel;
import utils.Formateador;

public class VentasTableModel extends AbstractTableModel {

    private static final String[] COLUMNAS = {
        "Fecha", "Kilos", "Cargas", "Precio", "Tipo de café", "Opciones"
    };
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern(
            "EEEE, d 'de' MMMM 'de' uuuu", Locale.forLanguageTag("es-CO"));
    private List<VentaCafe> ventas = List.of();

    public void setVentas(List<VentaCafe> ventas) {
        this.ventas = List.copyOf(ventas);
        fireTableDataChanged();
    }

    public VentaCafe getVenta(int fila) {
        return ventas.get(fila);
    }

    @Override public int getRowCount() { return ventas.size(); }
    @Override public int getColumnCount() { return COLUMNAS.length; }
    @Override public String getColumnName(int columna) { return COLUMNAS[columna]; }

    @Override
    public Object getValueAt(int fila, int columna) {
        VentaCafe venta = ventas.get(fila);
        return switch (columna) {
            case 0 -> venta.fecha().format(FECHA);
            case 1 -> venta.cantidad().stripTrailingZeros().toPlainString();
            case 2 -> venta.cargas().toPlainString();
            case 3 -> Formateador.convertirAPesosColombianos(venta.valor());
            case 4 -> venta.tipoCafe();
            case 5 -> "Editar";
            default -> "";
        };
    }

    @Override
    public boolean isCellEditable(int fila, int columna) {
        return columna == 5 && getVenta(fila).tieneId();
    }
}
