package modelo;

import java.util.List;

public record PaginaPagos(List<PagoHistorial> pagos, int totalPaginas) {
    public PaginaPagos {
        pagos = List.copyOf(pagos);
    }
}
