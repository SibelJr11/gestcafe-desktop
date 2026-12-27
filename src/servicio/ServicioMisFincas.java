package servicio;

import api.ApiFincas;
import api.UsuariosApi;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import modelo.Finca;

public class ServicioMisFincas {

    public List<Finca> cargar(String propietario) throws Exception {
        exigirId(propietario, "No se identificó al propietario.");
        JsonObject json = leerRespuesta(ApiFincas.getFincasPorIdPropietario(propietario));
        JsonElement datos = json.get("data");
        if (datos == null || !datos.isJsonArray()) {
            throw new IllegalStateException("No se recibió la lista de fincas.");
        }

        List<Finca> fincas = new ArrayList<>();
        for (JsonElement elemento : datos.getAsJsonArray()) {
            JsonObject f = elemento.getAsJsonObject();
            String id = texto(f, "id_finca");
            exigirId(id, "Se recibió una finca sin identificación.");
            String idAdmin = texto(f, "id_administrador");
            String sufijo = idAdmin.isEmpty() ? "_prop" : "_admin";
            String administrador = (texto(f, "nombres" + sufijo) + " "
                    + texto(f, "apellidos" + sufijo)).trim();
            fincas.add(new Finca(id, texto(f, "nombre"), texto(f, "ubicacion"),
                    texto(f, "cultivo"), texto(f, "hectareas"), idAdmin, administrador));
        }
        return List.copyOf(fincas);
    }

    public Finca validarFormulario(String id, String nombre, String ubicacion,
            String cultivo, String hectareas) {
        validarTexto(nombre, "nombre");
        validarTexto(ubicacion, "ubicación");
        validarTexto(cultivo, "cultivo");
        if (hectareas == null || !hectareas.trim().matches("[0-9]+")) {
            throw new IllegalArgumentException("Las hectáreas deben contener solo números.");
        }
        Locale locale = Locale.forLanguageTag("es-CO");
        return new Finca(id, nombre.trim().toUpperCase(locale),
                ubicacion.trim().toUpperCase(locale), cultivo.trim().toUpperCase(locale),
                hectareas.trim(), "", "");
    }

    public String guardar(String propietario, Finca finca) throws Exception {
        exigirId(propietario, "No se identificó al propietario.");
        Finca datos = validarFormulario(finca.id(), finca.nombre(), finca.ubicacion(),
                finca.cultivo(), finca.hectareas());
        JsonObject json = new JsonObject();
        json.addProperty("nombre", datos.nombre());
        json.addProperty("ubicacion", datos.ubicacion());
        json.addProperty("cultivo", datos.cultivo());
        json.addProperty("hectareas", datos.hectareas());
        json.addProperty("id_propietario", propietario);

        HttpResponse<String> respuesta = datos.id() == null
                ? ApiFincas.registrarFinca(json.toString())
                : ApiFincas.editarFinca(exigirId(datos.id(), "Finca no válida."), json.toString());
        return mensaje(leerRespuesta(respuesta), datos.id() == null
                ? "Finca registrada correctamente." : "Finca modificada correctamente.");
    }

    public String eliminar(String idFinca) throws Exception {
        exigirId(idFinca, "Finca no válida.");
        return mensaje(leerRespuesta(ApiFincas.eliminarFinca(idFinca)),
                "Finca eliminada correctamente.");
    }

    public String asignarAdministrador(String idFinca, String cedula) throws Exception {
        exigirId(idFinca, "Finca no válida.");
        validarCedula(cedula);
        HttpResponse<String> verificacion = UsuariosApi.verificarUsuario(cedula);
        if (verificacion.statusCode() == 404) {
            throw new IllegalArgumentException("El usuario no existe en el sistema.");
        }
        JsonObject usuario = leerRespuesta(verificacion);
        JsonElement existe = usuario.get("existe");
        if (existe == null || !existe.isJsonPrimitive()) {
            throw new IllegalStateException("No se pudo verificar el usuario.");
        }
        if (!existe.getAsBoolean()) {
            throw new IllegalArgumentException("El usuario no existe en el sistema.");
        }

        JsonObject asignacion = new JsonObject();
        asignacion.addProperty("id_finca", idFinca);
        asignacion.addProperty("id_administrador", cedula);
        return mensaje(leerRespuesta(ApiFincas.asignarAdmin(idFinca, asignacion.toString())),
                "Administrador asignado correctamente.");
    }

    public void validarCedula(String cedula) {
        exigirId(cedula, "La cédula debe contener solo números.");
    }

    private void validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().length() < 2) {
            throw new IllegalArgumentException("El campo " + campo + " debe tener al menos 2 caracteres.");
        }
        if (!valor.trim().matches("[a-zA-ZñÑáéíóúÁÉÍÓÚüÜ\\s]+")) {
            throw new IllegalArgumentException("El campo " + campo + " solo admite letras y espacios.");
        }
    }

    private String exigirId(String id, String mensaje) {
        if (id == null || !id.matches("[0-9]+")) throw new IllegalArgumentException(mensaje);
        return id;
    }

    private String texto(JsonObject json, String clave) {
        JsonElement valor = json.get(clave);
        return valor == null || valor.isJsonNull() || !valor.isJsonPrimitive()
                ? "" : valor.getAsString();
    }

    private JsonObject leerRespuesta(HttpResponse<String> respuesta) {
        JsonObject json = null;
        try {
            JsonElement elemento = JsonParser.parseString(respuesta.body());
            if (elemento.isJsonObject()) json = elemento.getAsJsonObject();
        } catch (RuntimeException ignorado) {}

        if (respuesta.statusCode() < 200 || respuesta.statusCode() >= 300) {
            throw new IllegalStateException(mensaje(json, "Error del servidor (HTTP "
                    + respuesta.statusCode() + ")."));
        }
        if (json == null && respuesta.statusCode() == 204) return new JsonObject();
        if (json == null) throw new IllegalStateException("Respuesta inválida del servidor.");
        return json;
    }

    private String mensaje(JsonObject json, String defecto) {
        if (json != null) {
            for (String clave : List.of("error", "message")) {
                String texto = texto(json, clave);
                if (!texto.isBlank()) return texto;
            }
        }
        return defecto;
    }
}
