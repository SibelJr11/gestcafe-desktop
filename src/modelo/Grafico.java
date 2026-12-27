package modelo;

import java.math.BigDecimal;
import java.util.List;

/** Datos de un gráfico, independientes de Swing y del formato JSON del API. */
public record Grafico(String titulo, String ejeX, Tipo tipo, Serie izquierda,
        Serie derecha, List<Punto> puntos) {

    public Grafico {
        puntos = List.copyOf(puntos);
    }

    public boolean dobleEje() {
        return derecha != null;
    }

    public enum Tipo { BARRAS, LINEA }

    public record Serie(String nombre, String eje, boolean moneda) {}

    public record Punto(String categoria, BigDecimal izquierda, BigDecimal derecha) {}
}
