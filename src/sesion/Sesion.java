package sesion;

import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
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
        propietario = null;
        setNombreFinca(null);
        setPrecioArroba(10000);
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
        String anterior = nombreFinca;
        nombreFinca = nombre;
        CAMBIOS.firePropertyChange("nombreFinca", anterior, nombre);
    }

    public static String getNombreFinca() {
        return nombreFinca;
    }

    public static void setPrecioArroba(int precio) {
       int anterior = precioArroba;
       precioArroba = precio;
       CAMBIOS.firePropertyChange("precioArroba", anterior, precio);
    }

    public static String getCampoUsuario(String campo) {
        JsonElement valor = usuario == null ? null : usuario.get(campo);
        return valor != null && valor.isJsonPrimitive() ? valor.getAsString() : "";
    }

    public static boolean esPropietario() {
        return "PROPIETARIO".equals(getCampoUsuario("rol"));
    }

    public static void escucharNombreFinca(PropertyChangeListener listener) {
        CAMBIOS.addPropertyChangeListener("nombreFinca", listener);
    }

    public static void dejarDeEscucharNombreFinca(PropertyChangeListener listener) {
        CAMBIOS.removePropertyChangeListener("nombreFinca", listener);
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