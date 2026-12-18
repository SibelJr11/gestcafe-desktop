package api;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class FincasApi {

    public static HttpResponse<String> getFincasPorIdPropietario(
            String idPropietario) throws Exception {

        return consultarFincas("api/fincas/" + idPropietario);
    }

    public static HttpResponse<String> getFincasPorIdAdministrador(
            String idAdministrador) throws Exception {

        return consultarFincas("api/fincas/admin/" + idAdministrador);
    }

    private static HttpResponse<String> consultarFincas(
            String ruta) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(ApiClient.BASE_URL + ruta))
            .header("Content-Type", "application/json")
            .GET()
            .build();

        return ApiClient.CLIENT.send(
            request, HttpResponse.BodyHandlers.ofString());
    }
}