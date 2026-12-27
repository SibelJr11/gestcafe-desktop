package utils;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public final class Formateador {
    private Formateador() {}

    public static String convertirAPesosColombianos(int valor) {
        return convertirAPesosColombianos(BigDecimal.valueOf(valor));
    }

    public static String convertirAPesosColombianos(BigDecimal valor) {
        NumberFormat formato = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CO"));
        formato.setMinimumFractionDigits(0);
        formato.setMaximumFractionDigits(2);
        return "$ " + formato.format(valor);
    }
}
