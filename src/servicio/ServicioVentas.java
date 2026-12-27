package servicio;

import api.VentasApi;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.math.BigDecimal;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.VentaCafe;

public class ServicioVentas {

    public static final List<String> TIPOS = List.of("CAFÉ VERDE", "CAFÉ SECO", "PASILLA");

    public List<VentaCafe> cargar(String idFinca) throws Exception {
        exigirFinca(idFinca);
        JsonObject json = leerRespuesta(VentasApi.traerVentas(idFinca));
        JsonElement datos = json.get("data");
        if (datos == null || !datos.isJsonArray()) {
            throw new IllegalStateException("No se recibió una lista de ventas.");
        }

        List<VentaCafe> ventas = new ArrayList<>();
        for (JsonElement elemento : datos.getAsJsonArray()) {
            JsonObject venta = elemento.getAsJsonObject();
            JsonElement id = venta.get("id_venta");
            ventas.add(new VentaCafe(
                    id != null && id.isJsonPrimitive() ? id.getAsString() : null,
                    leerFecha(campo(venta, "fecha").getAsString()),
                    campo(venta, "cantidad").getAsBigDecimal(),
                    campo(venta, "valor").getAsBigDecimal(),
                    campo(venta, "tipo_cafe").getAsString()));
        }
        return List.copyOf(ventas);
    }

    public String guardar(String idFinca, VentaCafe venta) throws Exception {
        exigirFinca(idFinca);
        validar(venta);
        JsonObject datos = new JsonObject();
        datos.addProperty("fecha", venta.fecha().toString());
        datos.addProperty("cantidad", venta.cantidad());
        datos.addProperty("valor", venta.valor());
        datos.addProperty("tipo_cafe", venta.tipoCafe());
        datos.addProperty("id_finca", idFinca);

        HttpResponse<String> respuesta = venta.tieneId()
                ? VentasApi.editarVenta(venta.idVenta(), datos.toString())
                : VentasApi.registrarVenta(datos.toString());
        JsonObject json = leerRespuesta(respuesta);
        return mensaje(json, "Venta guardada correctamente.");
    }

    public void validar(VentaCafe venta) {
        if (venta.fecha() == null) throw new IllegalArgumentException("Selecciona la fecha de venta.");
        if (venta.cantidad() == null || venta.cantidad().compareTo(BigDecimal.ONE) < 0)
            throw new IllegalArgumentException("La cantidad debe ser mayor o igual a 1.");
        if (venta.valor() == null || venta.valor().compareTo(BigDecimal.ONE) < 0)
            throw new IllegalArgumentException("El valor debe ser mayor o igual a 1.");
        if (venta.tipoCafe() == null || !TIPOS.contains(venta.tipoCafe()))
            throw new IllegalArgumentException("Selecciona el tipo de café.");
    }

    private LocalDate leerFecha(String fecha) {
        // Es una fecha de venta, no un instante: conserva el día enviado por el API.
        return LocalDate.parse(fecha.length() > 10 ? fecha.substring(0, 10) : fecha);
    }

    private void exigirFinca(String idFinca) {
        if (idFinca == null || idFinca.isBlank()) {
            throw new IllegalArgumentException("Selecciona una finca para consultar las ventas.");
        }
    }

    private JsonElement campo(JsonObject json, String nombre) {
        JsonElement valor = json.get(nombre);
        if (valor == null || !valor.isJsonPrimitive()) {
            throw new IllegalStateException("Campo inválido en la respuesta: " + nombre);
        }
        return valor;
    }

    private JsonObject leerRespuesta(HttpResponse<String> respuesta) {
        JsonObject json = null;
        try {
            JsonElement elemento = JsonParser.parseString(respuesta.body());
            if (elemento.isJsonObject()) json = elemento.getAsJsonObject();
        } catch (RuntimeException ignorado) {}

        if (respuesta.statusCode() < 200 || respuesta.statusCode() >= 300) {
            throw new IllegalStateException(mensaje(json, "El servidor respondió con HTTP "
                    + respuesta.statusCode() + "."));
        }
        if (json == null && respuesta.statusCode() == 204) return new JsonObject();
        if (json == null) throw new IllegalStateException("Respuesta JSON no válida.");
        return json;
    }

    private String mensaje(JsonObject json, String defecto) {
        if (json != null) {
            for (String clave : List.of("error", "message")) {
                JsonElement valor = json.get(clave);
                if (valor != null && valor.isJsonPrimitive() && !valor.getAsString().isBlank())
                    return valor.getAsString();
            }
        }
        return defecto;
    }
}
