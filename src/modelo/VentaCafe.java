package modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public record VentaCafe(String idVenta, LocalDate fecha, BigDecimal cantidad,
        BigDecimal valor, String tipoCafe) {

    public boolean tieneId() {
        return idVenta != null && !idVenta.isBlank();
    }

    public BigDecimal cargas() {
        // Equivalente al Math.round(kilos / 125) de CoffeeSalesControl.
        return cantidad.divide(BigDecimal.valueOf(125), 0, RoundingMode.HALF_UP);
    }
}
