package api;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Transporte compartido por las API de gestión diaria. */
final class ApiGestion {
    private ApiGestion() {}

    static HttpResponse<String> get(String ruta) throws Exception {
        return enviar("GET", ruta, null);
    }

    static HttpResponse<String> post(String ruta, String json) throws Exception {
        return enviar("POST", ruta, json);
    }

    static HttpResponse<String> put(String ruta) throws Exception {
        return enviar("PUT", ruta, null);
    }

    static HttpResponse<String> put(String ruta, String json) throws Exception {
        return enviar("PUT", ruta, json);
    }

    static String codificar(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static HttpResponse<String> enviar(String metodo, String ruta, String json)
            throws Exception {
        String base = ApiClient.BASE_URL.replaceAll("/+$", "");
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(base + "/" + ruta))
                .timeout(Duration.ofSeconds(60))
                .header("Accept", "application/json");
        if (json != null) builder.header("Content-Type", "application/json");
        return ApiClient.CLIENT.send(
                builder.method(metodo, json == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                        .build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }
}
