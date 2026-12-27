package modelo;

/** Datos de una finca para la tarjeta y sus formularios. */
public record Finca(String id, String nombre, String ubicacion, String cultivo,
        String hectareas, String idAdministrador, String administrador) {
}
