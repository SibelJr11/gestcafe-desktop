package modelo;

import java.util.List;

public record EstadoGestion(String idSemana, List<EmpleadoTabla> empleados) {
    public EstadoGestion {
        empleados = List.copyOf(empleados);
    }

    public boolean semanaActiva() {
        return idSemana != null && !idSemana.isBlank();
    }
}
