package api;

import java.net.http.HttpResponse;

public final class AsignacionesApi {
    private AsignacionesApi() {}
    public static HttpResponse<String> registrarAsignacion(String asignacion) throws Exception {
        return ApiGestion.post("api/asignaciones", asignacion);
    }
    public static HttpResponse<String> recuperarEmpleadosAsignados(String idFinca) throws Exception {
        return ApiGestion.get("api/asignaciones/" + ApiGestion.codificar(idFinca));
    }
}
