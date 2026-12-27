package api;

import java.net.http.HttpResponse;

public final class EmpleadosApi {
    private EmpleadosApi() {}
    public static HttpResponse<String> registrarNuevoEmpleado(String empleado) throws Exception {
        return ApiGestion.post("api/empleados", empleado);
    }
    public static HttpResponse<String> getEmpleadosByName(String valor) throws Exception {
        return ApiGestion.get("api/empleados/buscar?search=" + ApiGestion.codificar(valor));
    }
}
