package api;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class UsuariosApi {

    public static HttpResponse<String> loginUsuario(
            String credenciales) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(ApiClient.BASE_URL + "api/usuarios/login"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(credenciales))
            .build();

        return ApiClient.CLIENT.send(
            request, HttpResponse.BodyHandlers.ofString());
    }
}