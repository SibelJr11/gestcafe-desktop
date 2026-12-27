package api;

import java.net.http.HttpResponse;

public final class VentasApi {

    private VentasApi() {}

    public static HttpResponse<String> registrarVenta(String venta) throws Exception {
        return ApiGestion.post("api/ventas", venta);
    }

    public static HttpResponse<String> traerVentas(String idFinca) throws Exception {
        return ApiGestion.get("api/ventas/" + ApiGestion.codificar(idFinca));
    }

    public static HttpResponse<String> editarVenta(String idVenta, String venta) throws Exception {
        return ApiGestion.put("api/ventas/editar/" + ApiGestion.codificar(idVenta), venta);
    }

    public static HttpResponse<String> getInfoVentasCafeSeco(String idFinca, int year) throws Exception {
        return informacion("cafe-seco", idFinca, year);
    }

    public static HttpResponse<String> getInfoVentasCafeVerde(String idFinca, int year) throws Exception {
        return informacion("cafe-verde", idFinca, year);
    }

    public static HttpResponse<String> getInfoVentasPasilla(String idFinca, int year) throws Exception {
        return informacion("pasilla", idFinca, year);
    }

    private static HttpResponse<String> informacion(String tipo, String idFinca, int year) throws Exception {
        return ApiGestion.get("api/ventas/" + tipo + "/" + ApiGestion.codificar(idFinca) + "/" + year);
    }
}
