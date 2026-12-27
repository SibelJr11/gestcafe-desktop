package servicio;

import api.*;
import com.google.gson.*;
import java.math.BigDecimal;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import modelo.*;
import utils.Formateador;

/** Reglas de negocio y adaptación del contrato JSON del frontend de GestCafe. */
public class ServicioGestionDiaria {

    public EstadoGestion cargar(String idFinca, BigDecimal precio) throws Exception {
        exigirId(idFinca);
        JsonElement datoSemana = dato(SemanasApi.traerUltimoIdSemana(idFinca));
        String idSemana = interpretarSemana(datoSemana);
        if (idSemana.isEmpty()) return new EstadoGestion("", List.of());
        return new EstadoGestion(idSemana, cargarEmpleados(idFinca, precio));
    }

    /** Consulta solo las asignaciones cuando la semana no ha cambiado. */
    public List<EmpleadoTabla> cargarEmpleados(String idFinca, BigDecimal precio) throws Exception {
        exigirId(idFinca);
        List<EmpleadoTabla> empleados = new ArrayList<>();
        for (JsonElement elemento : arreglo(AsignacionesApi.recuperarEmpleadosAsignados(idFinca))) {
            JsonObject e = elemento.getAsJsonObject();
            int kilos = numero(e, "kilos").intValueExact();
            BigDecimal adelantos = numero(e, "adelantos");
            if (kilos < 0 || adelantos.signum() < 0)
                throw new IllegalStateException("El servidor devolvió kilos o adelantos negativos.");
            empleados.add(new EmpleadoTabla(texto(e, "id_asignacion"),
                    texto(e, "id_empleado"), texto(e, "nombre"), kilos, adelantos,
                    EmpleadoTabla.calcularSalario(kilos, precio)));
        }
        return List.copyOf(empleados);
    }

    public String nuevaSemana(String idFinca, LocalDate inicio, LocalDate fin) throws Exception {
        exigirId(idFinca);
        if (fin.isBefore(inicio)) throw new IllegalArgumentException("La fecha final no puede ser anterior a la inicial.");
        JsonObject semana = new JsonObject();
        semana.addProperty("id_finca", idFinca);
        semana.addProperty("fecha_inicio", inicio.toString());
        semana.addProperty("fecha_fin", fin.toString());
        return mensaje(SemanasApi.registrarNuevaSemana(semana.toString()));
    }

    public String finalizarSemana(String idSemana) throws Exception {
        exigirId(idSemana);
        return mensaje(SemanasApi.finalizarSemana(idSemana));
    }

    public String registrarEmpleado(String nombre) throws Exception {
        nombre = nombre.strip().toUpperCase(Locale.ROOT);
        if (!nombre.matches("[a-zA-ZñÑáéíóúÁÉÍÓÚüÜ ]+") || nombre.isBlank())
            throw new IllegalArgumentException("El nombre es obligatorio y solo admite letras y espacios.");
        JsonObject empleado = new JsonObject();
        empleado.addProperty("nombre", nombre);
        return mensaje(EmpleadosApi.registrarNuevoEmpleado(empleado.toString()));
    }

    public List<EmpleadoDisponible> buscarEmpleados(String nombre) throws Exception {
        if (nombre.isBlank()) return List.of();
        List<EmpleadoDisponible> resultado = new ArrayList<>();
        for (JsonElement item : arreglo(EmpleadosApi.getEmpleadosByName(nombre.strip()))) {
            JsonObject e = item.getAsJsonObject();
            resultado.add(new EmpleadoDisponible(texto(e, "id_empleado"), texto(e, "nombre")));
        }
        return resultado;
    }

    public String asignarEmpleado(String idSemana, String idEmpleado) throws Exception {
        exigirId(idSemana);
        exigirId(idEmpleado);
        JsonObject asignacion = new JsonObject();
        asignacion.addProperty("id_semana", idSemana);
        asignacion.addProperty("id_empleado", idEmpleado);
        return mensaje(AsignacionesApi.registrarAsignacion(asignacion.toString()));
    }

    public String agregarKilos(String idAsignacion, int kilos) throws Exception {
        exigirId(idAsignacion);
        if (kilos <= 0) throw new IllegalArgumentException("Los kilos deben ser positivos.");
        JsonObject jornal = new JsonObject();
        jornal.addProperty("id_asignacion", idAsignacion);
        jornal.addProperty("kilos", kilos);
        return mensaje(JornalesApi.registrarKilos(jornal.toString()));
    }

    public String registrarAdelanto(String idAsignacion, BigDecimal valor) throws Exception {
        exigirId(idAsignacion);
        if (valor.signum() <= 0 || valor.stripTrailingZeros().scale() > 0)
            throw new IllegalArgumentException("El monto debe ser un número entero positivo.");
        JsonObject adelanto = new JsonObject();
        adelanto.addProperty("id_asignacion", idAsignacion);
        // React envía el valor del campo de texto como cadena.
        adelanto.addProperty("valor", valor.toPlainString());
        return mensaje(AdelantosApi.registrarAdelanto(adelanto.toString()));
    }

    public List<RegistroHistorial> historialKilos(String id) throws Exception {
        exigirId(id);
        return historial(JornalesApi.getHistorialKilosByEmpleado(id), "kilos");
    }

    public List<RegistroHistorial> historialAdelantos(String id) throws Exception {
        exigirId(id);
        return historial(AdelantosApi.getHistorialAdelantosByEmpleado(id), "valor");
    }

    public String registrarPago(EmpleadoTabla empleado, BigDecimal precio) throws Exception {
        if (empleado.getKilos() <= 0)
            throw new IllegalArgumentException("No puedes realizarle el pago porque aún no ha trabajado.");
        // Contrato exacto de TableGestion en React: valor BRUTO; el neto es solo visual.
        JsonObject pago = new JsonObject();
        pago.addProperty("id_asignacion", empleado.getIdAsignacion());
        pago.addProperty("valor", EmpleadoTabla.calcularSalario(empleado.getKilos(), precio));
        pago.addProperty("observacion", "Recolecto " + empleado.getKilos()
                + " kilos. Se pagó la arroba a: " + Formateador.convertirAPesosColombianos(precio)
                + " y el kilo a: " + Formateador.convertirAPesosColombianos(EmpleadoTabla.valorKilo(precio)) + ".");
        return mensaje(PagosApi.registrarPago(pago.toString()));
    }

    private List<RegistroHistorial> historial(HttpResponse<String> respuesta, String campo) throws Exception {
        List<RegistroHistorial> lista = new ArrayList<>();
        for (JsonElement item : arreglo(respuesta)) {
            JsonObject registro = item.getAsJsonObject();
            lista.add(new RegistroHistorial(texto(registro, "fecha"),
                    texto(registro, "hora"), numero(registro, campo)));
        }
        return lista;
    }

    private static String interpretarSemana(JsonElement dato) {
        if (dato.isJsonNull()) return "";
        if (!dato.isJsonPrimitive()) throw new IllegalStateException("Respuesta de semana no válida.");
        JsonPrimitive p = dato.getAsJsonPrimitive();
        if (p.isBoolean() && !p.getAsBoolean()) return "";
        if (p.isNumber() && p.getAsBigDecimal().signum() == 0) return "";
        if (p.isBoolean()) throw new IllegalStateException("ID de semana no válido.");
        return dato.getAsString().strip();
    }

    private static void exigirId(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("No se ha seleccionado la finca o el registro.");
    }

    private static String texto(JsonObject obj, String campo) {
        JsonElement valor = obj.get(campo);
        if (valor == null || valor.isJsonNull()) throw new IllegalStateException("Falta el campo " + campo + " en la respuesta.");
        return valor.getAsString();
    }

    private static BigDecimal numero(JsonObject obj, String campo) {
        JsonElement valor = obj.get(campo);
        if (valor == null) throw new IllegalStateException("Falta el campo " + campo + " en la respuesta.");
        if (valor.isJsonNull()) return BigDecimal.ZERO;
        return valor.getAsBigDecimal();
    }

    private static JsonArray arreglo(HttpResponse<String> respuesta) throws Exception {
        JsonElement data = dato(respuesta);
        if (!data.isJsonArray()) throw new IllegalStateException("El servidor no devolvió la lista solicitada.");
        return data.getAsJsonArray();
    }

    private static JsonElement dato(HttpResponse<String> respuesta) throws Exception {
        JsonObject json = respuestaJson(respuesta);
        if (!json.has("data")) throw new IllegalStateException("La respuesta no contiene el campo data.");
        return json.get("data");
    }

    private static String mensaje(HttpResponse<String> respuesta) throws Exception {
        JsonObject json = respuestaJson(respuesta);
        return mensajeDe(json, "Operación realizada correctamente.");
    }

    private static JsonObject respuestaJson(HttpResponse<String> respuesta) throws Exception {
        int estado = respuesta.statusCode();
        JsonObject json = null;
        try {
            JsonElement elemento = JsonParser.parseString(respuesta.body());
            if (elemento.isJsonObject()) json = elemento.getAsJsonObject();
        } catch (RuntimeException ignorado) { /* No mostrar HTML ni trazas del servidor. */ }
        if (estado < 200 || estado >= 300)
            throw new IllegalStateException(mensajeDe(json, "El servidor respondió con HTTP " + estado + "."));
        if (json == null && respuesta.statusCode() == 204) return new JsonObject();
        if (json == null) throw new IllegalStateException("El servidor no devolvió una respuesta JSON válida.");
        return json;
    }

    private static String mensajeDe(JsonObject json, String defecto) {
        if (json != null) {
            for (String campo : List.of("error", "message")) {
                JsonElement e = json.get(campo);
                if (e != null && e.isJsonPrimitive() && !e.getAsString().isBlank()) return e.getAsString();
            }
        }
        return defecto;
    }
}
