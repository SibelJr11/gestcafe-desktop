package api;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ApiFincas {

    // Registrar finca
    public static HttpResponse<String> registrarFinca(String finca)
            throws Exception {

        return enviarDatos("api/fincas", finca, "POST");
    }

    // Consultar fincas por propietario
    public static HttpResponse<String> getFincasPorIdPropietario(
            String idPropietario) throws Exception {

        return consultarFincas("api/fincas/" + idPropietario);
    }

    // Consultar fincas por administrador
    public static HttpResponse<String> getFincasPorIdAdministrador(
            String idAdministrador) throws Exception {

        return consultarFincas("api/fincas/admin/" + idAdministrador);
    }

    // Consultar pagos y kilos de una finca por año
    public static HttpResponse<String> getPagos_KilosByIdFincaYAño(
            String idFinca, String año) throws Exception {

        return consultarFincas(
                "api/fincas/" + idFinca + "/pagos_kilos/" + año);
    }

    // Consultar pagos y kilos de las fincas del propietario
    public static HttpResponse<String> getPagos_KilosByIdPropietarioYAño(
            String idPropietario, String año) throws Exception {

        return consultarFincas(
                "api/fincas/" + idPropietario + "/info_fincas/" + año);
    }

    // Asignar administrador
    public static HttpResponse<String> asignarAdmin(
            String idFinca, String asignacion) throws Exception {

        return enviarDatos(
                "api/fincas/asignar-admin/" + idFinca,
                asignacion, "PUT");
    }

    // Editar finca
    public static HttpResponse<String> editarFinca(
            String idFinca, String finca) throws Exception {

        return enviarDatos(
                "api/fincas/editar/" + idFinca, finca, "PUT");
    }

    // Eliminar finca
    public static HttpResponse<String> eliminarFinca(
            String idFinca) throws Exception {

        return eliminarDatos("api/fincas/eliminar/" + idFinca);
    }
    

    // ==========================================
    // METODOS AUXILIARES
    // ==========================================

    // Peticiones GET
    private static HttpResponse<String> consultarFincas(String ruta) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ApiClient.BASE_URL + ruta))
                .GET()
                .build();

        return ApiClient.CLIENT.send(
                request, HttpResponse.BodyHandlers.ofString());
    }

    // Peticiones POST y PUT
    private static HttpResponse<String> enviarDatos(String ruta, String datos, String metodo) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ApiClient.BASE_URL + ruta))
                .header("Content-Type", "application/json")
                .method(metodo, HttpRequest.BodyPublishers.ofString(datos))
                .build();

        return ApiClient.CLIENT.send(
                request, HttpResponse.BodyHandlers.ofString());
    }

    // Peticiones DELETE
    private static HttpResponse<String> eliminarDatos(String ruta) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ApiClient.BASE_URL + ruta))
                .DELETE()
                .build();

        return ApiClient.CLIENT.send(
                request, HttpResponse.BodyHandlers.ofString());
    }
}