package sesion;

import com.google.gson.JsonObject;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class Sesion {
   
    private static String propietario;
    private static JsonObject usuario;
    private static String token;
    private static String idFinca;
    private static String nombreFinca;
    private static volatile int precioArroba = 10000;
    private static final PropertyChangeSupport CAMBIOS = new PropertyChangeSupport(Sesion.class);
    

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
        idFinca = null;
        nombreFinca = null;
    }


    public static void setPropietario(String idPropietario) {
        propietario = idPropietario;
    }

    public static String getPropietario() {
      return propietario;
    }
    
    public static void setIdFinca(String id) {
    idFinca = id;
    }

    public static String getIdFinca() {
      return idFinca;
    }
    
    public static void setNombreFinca(String nombre) {
        nombreFinca = nombre;
    }

    public static String getNombreFinca() {
        return nombreFinca;
    }

    public static void setPrecioArroba(int precio) {
       precioArroba = precio;
    }

    public static void escucharPrecioArroba(PropertyChangeListener listener) {
        CAMBIOS.addPropertyChangeListener("precioArroba", listener);
    }

    public static void dejarDeEscucharPrecioArroba(PropertyChangeListener listener) {
        CAMBIOS.removePropertyChangeListener("precioArroba", listener);
    }

    public static double getPrecioArroba() {
     return precioArroba;
    }
}