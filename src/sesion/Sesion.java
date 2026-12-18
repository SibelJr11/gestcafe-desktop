package sesion;

import com.google.gson.JsonObject;

public class Sesion {

    private static JsonObject usuario;
    private static String token;

    public static void setAuth(JsonObject usuario, String token) {
        Sesion.usuario = usuario;
        Sesion.token = token;
    }

    public static JsonObject getUsuario() {
        return usuario;
    }

    public static String getToken() {
        return token;
    }

    public static void cerrarSesion() {
        usuario = null;
        token = null;
    }
}
