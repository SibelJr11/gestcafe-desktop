package api;

import java.net.http.HttpResponse;

public final class PagosApi {
    private PagosApi() {}
    public static HttpResponse<String> registrarPago(String pago) throws Exception {
        return ApiGestion.post("api/pagos", pago);
    }
    public static HttpResponse<String> buscarTodosPagos(String idFinca, int pagina) throws Exception {
        return ApiGestion.get("api/pagos/" + ApiGestion.codificar(idFinca) + "?pagina=" + pagina);
    }
}
