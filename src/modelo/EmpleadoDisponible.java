package modelo;

public record EmpleadoDisponible(String idEmpleado, String nombre) {
    @Override
    public String toString() { return nombre; }
}
