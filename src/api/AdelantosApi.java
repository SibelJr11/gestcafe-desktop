package api;

import java.net.http.HttpResponse;

public final class AdelantosApi {
    private AdelantosApi() {}
    public static HttpResponse<String> registrarAdelanto(String adelanto) throws Exception {
        return ApiGestion.post("api/adelantos", adelanto);
    }
    public static HttpResponse<String> getHistorialAdelantosByEmpleado(String idAsignacion) throws Exception {
        return ApiGestion.get("api/adelantos/historial-adelantos/" + ApiGestion.codificar(idAsignacion));
    }
}
