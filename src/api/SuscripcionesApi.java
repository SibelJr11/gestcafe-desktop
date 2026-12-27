package api;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class SuscripcionesApi {

    public static HttpResponse<String> registrarSuscripcion(String suscripcion) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(ApiClient.BASE_URL + "api/suscripciones"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(suscripcion))
            .build();

        return ApiClient.CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    
    public static HttpResponse<String> editarSuscripcion(String idSuscripcion, String suscripcion) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(ApiClient.BASE_URL
                + "api/suscripciones/editar/" + idSuscripcion))
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(suscripcion))
            .build();

        return ApiClient.CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }
    

    public static HttpResponse<String> registrarPagoSuscripcion(
            String suscripcion) throws Exception {

         HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(ApiClient.BASE_URL + "api/pagos-suscripcion"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(suscripcion))
            .build();

        return ApiClient.CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    
    public static HttpResponse<String> getHistorialPagosSuscripcion(String idSuscripcion) throws Exception {

          HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(ApiClient.BASE_URL
                + "api/pagos-suscripcion/historial/" + idSuscripcion))
            .GET()
            .build();

        return ApiClient.CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }
}