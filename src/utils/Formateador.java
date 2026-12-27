package utils;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public final class Formateador {
    private static final Locale COLOMBIA = Locale.forLanguageTag("es-CO");
    private static final ZoneId ZONA_COLOMBIA = ZoneId.of("America/Bogota");
    private static final DateTimeFormatter FECHA_HORA =
            DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' uuuu, h:mm a", COLOMBIA);
    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' uuuu", COLOMBIA);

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

    public static String formatearFechaConHora(String fechaIso) {
        if (fechaIso == null || fechaIso.isBlank()) {
            return "";
        }

        String fecha = fechaIso.strip().replace(' ', 'T');
        try {
            LocalDateTime local = OffsetDateTime.parse(fecha)
                    .atZoneSameInstant(ZONA_COLOMBIA).toLocalDateTime();
            return normalizarFecha(local.format(FECHA_HORA));
        } catch (DateTimeParseException ignorado) {
            // Una fecha sin zona se interpreta como hora local de Colombia.
        }

        try {
            return normalizarFecha(LocalDateTime.parse(fecha).format(FECHA_HORA));
        } catch (DateTimeParseException ignorado) {
            try {
                return LocalDate.parse(fecha).format(FECHA);
            } catch (DateTimeParseException invalida) {
                return fechaIso;
            }
        }
    }

    private static String normalizarFecha(String fecha) {
        return fecha.toLowerCase(COLOMBIA).replace('\u00a0', ' ').replace('\u202f', ' ');
    }
}
