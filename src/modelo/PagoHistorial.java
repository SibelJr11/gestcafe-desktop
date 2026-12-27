package modelo;

import java.math.BigDecimal;

/** Información de un pago devuelta por el backend. */
public record PagoHistorial(String idPago, String empleado, String fecha,
        String observacion, BigDecimal valor) {
}
