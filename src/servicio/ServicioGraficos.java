package servicio;

import api.ApiFincas;
import api.VentasApi;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.math.BigDecimal;
import java.net.http.HttpResponse;
import java.time.Year;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import modelo.Grafico;
import modelo.Grafico.Punto;
import modelo.Grafico.Serie;
import modelo.Grafico.Tipo;
import utils.TrabajoSwing;

/** Reutiliza las cinco consultas que utiliza AnalyticsPage. */
public class ServicioGraficos {

    private static final Serie KILOS = new Serie("Kilos recolectados", "Producción (kg)", false);
    private static final Serie PAGOS = new Serie("Pago de trabajadores", "Valor (CO)", true);
    private static final Serie CANTIDAD = new Serie("Cantidad en kilos", "Producción (kg)", false);

    public record Resultado(List<Grafico> graficos, List<String> errores) {
        public Resultado {
            graficos = List.copyOf(graficos);
            errores = List.copyOf(errores);
        }
    }

    private record Consulta(List<Grafico> graficos, String error) {}

    public Resultado cargar(String idFinca, String idUsuario, int anio) throws Exception {
        if (idFinca == null || !idFinca.matches("[0-9]+")) {
            throw new IllegalArgumentException("Selecciona una finca para consultar sus estadísticas.");
        }
        if (anio < 2022 || anio > Year.now(ZoneId.of("America/Bogota")).getValue()) {
            throw new IllegalArgumentException("Selecciona un año válido.");
        }

        List<Callable<Consulta>> tareas = new ArrayList<>();
        tareas.add(tarea("Pagos y recolección", () -> totalesFinca(idFinca, anio)));
        if (idUsuario != null && idUsuario.matches("[0-9]+")) {
            tareas.add(tarea("Comparación por finca", () -> comparacionFincas(idUsuario, anio)));
        }
        tareas.add(tarea("Café seco", () -> ventas("CAFÉ SECO", "Valor café seco",
                VentasApi.getInfoVentasCafeSeco(idFinca, anio))));
        tareas.add(tarea("Café verde", () -> ventas("CAFÉ VERDE", "Valor café verde",
                VentasApi.getInfoVentasCafeVerde(idFinca, anio))));
        tareas.add(tarea("Pasilla", () -> ventas("PASILLA", "Valor pasilla",
                VentasApi.getInfoVentasPasilla(idFinca, anio))));

        List<Grafico> graficos = new ArrayList<>();
        List<String> errores = new ArrayList<>();

        // Cada consulta se ejecuta en paralelo; una falla no oculta las demás.
        try (var ejecutor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (var futuro : ejecutor.invokeAll(tareas)) {
                Consulta consulta = futuro.get();
                graficos.addAll(consulta.graficos());
                if (consulta.error() != null) errores.add(consulta.error());
            }
        }
        return new Resultado(graficos, errores);
    }

    private Callable<Consulta> tarea(String nombre, Callable<List<Grafico>> consulta) {
        return () -> {
            try {
                return new Consulta(consulta.call(), null);
            } catch (Exception e) {
                return new Consulta(List.of(), nombre + ": " + TrabajoSwing.mensaje(e));
            }
        };
    }

    private List<Grafico> totalesFinca(String id, int anio) throws Exception {
        List<Punto> datos = leerDatos(ApiFincas.getPagos_KilosByIdFincaYAño(id, String.valueOf(anio)),
                "mes", "total_kilos", "total_pagos");
        if (datos.isEmpty()) return List.of();

        List<Punto> pagos = datos.stream()
                .map(p -> new Punto(p.categoria(), p.derecha(), null)).toList();
        List<Punto> kilos = datos.stream()
                .map(p -> new Punto(p.categoria(), p.izquierda(), null)).toList();

        return List.of(
                new Grafico("Pago Mensual a trabajadores", "Meses", Tipo.BARRAS,
                        new Serie("Pago de Trabajadores", "Valor (CO)", true), null, pagos),
                new Grafico("Kilos recolectados por mes", "", Tipo.LINEA, KILOS, null, kilos));
    }

    private List<Grafico> comparacionFincas(String idUsuario, int anio) throws Exception {
        List<Punto> datos = leerDatos(ApiFincas.getPagos_KilosByIdPropietarioYAño(
                idUsuario, String.valueOf(anio)), "nombre", "total_kilos", "total_pagos");
        if (datos.isEmpty()) return List.of();

        // Ejes independientes para no comparar kilos y pesos en la misma escala.
        return List.of(new Grafico("Pago y Recolecta de café por finca", "Fincas",
                Tipo.BARRAS, KILOS, PAGOS, datos));
    }

    private List<Grafico> ventas(String tipo, String nombreValor, HttpResponse<String> respuesta) {
        List<Punto> datos = leerDatos(respuesta, "mes", "total_cantidad", "total_valor");
        if (datos.isEmpty()) return List.of();
        return List.of(new Grafico("Producción Mensual de " + tipo, "Meses", Tipo.BARRAS,
                CANTIDAD, new Serie(nombreValor, "Valor (CO)", true), datos));
    }

    private List<Punto> leerDatos(HttpResponse<String> respuesta, String categoria,
            String izquierda, String derecha) {
        JsonObject json = leerRespuesta(respuesta);
        JsonElement data = json.get("data");
        if (data == null || !data.isJsonArray()) {
            throw new IllegalStateException("No se recibió una lista de datos.");
        }
        List<Punto> puntos = new ArrayList<>();
        for (JsonElement elemento : data.getAsJsonArray()) {
            JsonObject fila = elemento.getAsJsonObject();
            JsonElement etiqueta = fila.get(categoria);
            if (etiqueta == null || !etiqueta.isJsonPrimitive()) {
                throw new IllegalStateException("No se recibió la categoría " + categoria + ".");
            }
            puntos.add(new Punto(etiqueta.getAsString(), numero(fila, izquierda),
                    numero(fila, derecha)));
        }
        return List.copyOf(puntos);
    }

    private BigDecimal numero(JsonObject fila, String clave) {
        JsonElement valor = fila.get(clave);
        if (valor == null) throw new IllegalStateException("Falta el campo " + clave + ".");
        if (valor.isJsonNull()) return BigDecimal.ZERO;
        try {
            BigDecimal n = new BigDecimal(valor.getAsString());
            if (n.signum() < 0 || !Double.isFinite(n.doubleValue())) {
                throw new NumberFormatException();
            }
            return n;
        } catch (RuntimeException e) {
            throw new IllegalStateException("Valor no válido en " + clave + ".");
        }
    }

    private JsonObject leerRespuesta(HttpResponse<String> respuesta) {
        JsonObject json = null;
        try {
            JsonElement elemento = JsonParser.parseString(respuesta.body());
            if (elemento.isJsonObject()) json = elemento.getAsJsonObject();
        } catch (RuntimeException ignorado) {}

        if (respuesta.statusCode() < 200 || respuesta.statusCode() >= 300) {
            if (json != null) {
                for (String clave : List.of("error", "message")) {
                    JsonElement dato = json.get(clave);
                    if (dato != null && dato.isJsonPrimitive()) {
                        throw new IllegalStateException(dato.getAsString());
                    }
                }
            }
            throw new IllegalStateException("El servidor respondió con HTTP " + respuesta.statusCode() + ".");
        }
        if (json == null) throw new IllegalStateException("Respuesta JSON no válida.");
        return json;
    }
}
