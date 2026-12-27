package modelo;

import java.math.BigDecimal;
import java.util.Objects;

/** Una asignación semanal. Los kilos son enteros y el dinero es decimal exacto. */
public final class EmpleadoTabla {
    private final String idAsignacion;
    private final String idEmpleado;
    private final String nombre;
    private final int kilos;
    private final BigDecimal adelantos;
    private final BigDecimal salario;

    public EmpleadoTabla(String idAsignacion, String idEmpleado, String nombre,
            int kilos, BigDecimal adelantos, BigDecimal salario) {
        this.idAsignacion = Objects.requireNonNull(idAsignacion);
        this.idEmpleado = Objects.requireNonNull(idEmpleado);
        this.nombre = Objects.requireNonNull(nombre);
        this.kilos = kilos;
        this.adelantos = Objects.requireNonNull(adelantos);
        this.salario = Objects.requireNonNull(salario);
    }

    public String getIdAsignacion() { return idAsignacion; }
    public String getIdEmpleado() { return idEmpleado; }
    public String getNombre() { return nombre; }
    public int getKilos() { return kilos; }
    public BigDecimal getSalario() { return salario; }
    public BigDecimal getAdelantos() { return adelantos; }
    public BigDecimal getTotalPagar() { return salario.subtract(adelantos); }

    public EmpleadoTabla conPrecio(BigDecimal precioArroba) {
        return new EmpleadoTabla(idAsignacion, idEmpleado, nombre, kilos, adelantos,
                calcularSalario(kilos, precioArroba));
    }

    public static BigDecimal calcularSalario(int kilos, BigDecimal precioArroba) {
        return valorKilo(precioArroba).multiply(BigDecimal.valueOf(kilos));
    }

    public static BigDecimal valorKilo(BigDecimal precioArroba) {
        if (precioArroba.signum() <= 0) throw new IllegalArgumentException("Precio de arroba inválido.");
        return precioArroba.divide(new BigDecimal("12.5"));
    }
}
