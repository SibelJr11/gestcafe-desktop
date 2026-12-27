package api;

import java.net.http.HttpResponse;

public final class SemanasApi {
    private SemanasApi() {}
    public static HttpResponse<String> registrarNuevaSemana(String semana) throws Exception {
        return ApiGestion.post("api/semanas", semana);
    }
    public static HttpResponse<String> traerUltimoIdSemana(String idFinca) throws Exception {
        return ApiGestion.get("api/semanas/" + ApiGestion.codificar(idFinca));
    }
    public static HttpResponse<String> finalizarSemana(String idSemana) throws Exception {
        return ApiGestion.put("api/semanas/" + ApiGestion.codificar(idSemana));
    }
}
