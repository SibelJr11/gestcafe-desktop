package api;

import java.net.http.HttpResponse;

public final class JornalesApi {
    private JornalesApi() {}
    public static HttpResponse<String> registrarKilos(String jornal) throws Exception {
        return ApiGestion.post("api/jornales", jornal);
    }
    public static HttpResponse<String> getHistorialKilosByEmpleado(String idAsignacion) throws Exception {
        return ApiGestion.get("api/jornales/historial-kilos/" + ApiGestion.codificar(idAsignacion));
    }
}
