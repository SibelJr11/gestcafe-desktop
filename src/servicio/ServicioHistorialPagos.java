package servicio;

import api.PagosApi;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import modelo.PaginaPagos;
import modelo.PagoHistorial;

public class ServicioHistorialPagos {

    public PaginaPagos cargar(String idFinca, int pagina) throws Exception {
        if (idFinca == null || idFinca.isBlank()) {
            throw new IllegalArgumentException("Selecciona una finca para consultar sus pagos.");
        }
        if (pagina < 1) {
            throw new IllegalArgumentException("Página no válida.");
        }

        return interpretar(PagosApi.buscarTodosPagos(idFinca, pagina));
    }

    private PaginaPagos interpretar(HttpResponse<String> respuesta) {
        JsonObject json = leerRespuesta(respuesta);
        JsonElement datos = json.get("data");
        if (datos == null || !datos.isJsonArray()) {
            throw new IllegalStateException("No se recibió el historial de pagos.");
        }

        List<PagoHistorial> pagos = new ArrayList<>();
        for (JsonElement elemento : datos.getAsJsonArray()) {
            JsonObject pago = elemento.getAsJsonObject();
            pagos.add(new PagoHistorial(
                    identificador(pago),
                    texto(pago, "empleado"),
                    texto(pago, "fecha"),
                    observacion(pago),
                    campo(pago, "valor").getAsBigDecimal()));
        }

        int totalPaginas = campo(json, "totalPaginas").getAsBigDecimal().intValueExact();
        if (totalPaginas < 0) {
            throw new IllegalStateException("Número de páginas no válido.");
        }
        return new PaginaPagos(pagos, totalPaginas);
    }

    private JsonObject leerRespuesta(HttpResponse<String> respuesta) {
        JsonObject json = null;
        try {
            JsonElement elemento = JsonParser.parseString(respuesta.body());
            if (elemento.isJsonObject()) {
                json = elemento.getAsJsonObject();
            }
        } catch (RuntimeException ignorado) {
            // El servidor podría devolver una página HTML en lugar de JSON.
        }

        if (respuesta.statusCode() < 200 || respuesta.statusCode() >= 300) {
            String mensaje = "No se pudieron recuperar los pagos (HTTP "
                    + respuesta.statusCode() + ").";
            if (json != null) {
                for (String clave : List.of("error", "message")) {
                    JsonElement valor = json.get(clave);
                    if (valor != null && valor.isJsonPrimitive()
                            && !valor.getAsString().isBlank()) {
                        mensaje = valor.getAsString();
                        break;
                    }
                }
            }
            throw new IllegalStateException(mensaje);
        }

        if (json == null) {
            throw new IllegalStateException("El servidor no devolvió una respuesta JSON válida.");
        }
        return json;
    }

    private String identificador(JsonObject pago) {
        JsonElement id = pago.get("id_pago");
        return id != null && id.isJsonPrimitive() ? id.getAsString() : null;
    }

    private String observacion(JsonObject pago) {
        JsonElement valor = pago.get("observacion");
        return valor == null || valor.isJsonNull() ? "" : texto(pago, "observacion");
    }

    private JsonElement campo(JsonObject objeto, String nombre) {
        JsonElement valor = objeto.get(nombre);
        if (valor == null || !valor.isJsonPrimitive()) {
            throw new IllegalStateException("Campo inválido en la respuesta: " + nombre);
        }
        return valor;
    }

    private String texto(JsonObject objeto, String nombre) {
        return campo(objeto, nombre).getAsString();
    }
}
