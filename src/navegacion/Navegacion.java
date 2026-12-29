package navegacion;

import java.util.Objects;
import sesion.Sesion;
import vista.VentanaPrincipal;
import vista.PanelLogin;
import vista.PanelRegistroUsuario;
import vista.PanelRegistroFinca;
import vista.PanelFincas;
import vista.PanelInicio;
import vista.PanelGestionDiaria;
import vista.PanelGraficos;
import vista.PanelHistorial;
import vista.PanelMisFincas;
import vista.PanelProduccionCafe;

public final class Navegacion {

    private static VentanaPrincipal ventana;

    private Navegacion() {
    }

    public static void inicializar(VentanaPrincipal ventanaPrincipal) {
        ventana = Objects.requireNonNull(ventanaPrincipal);
    }

    public static void irA(Ruta ruta) {

        if (ventana == null) {
            throw new IllegalStateException(
                    "La navegación no ha sido inicializada.");
        }

        Objects.requireNonNull(ruta);
        if (esModulo(ruta)) {
            if (Sesion.getUsuario() == null) {
                irA(Ruta.LOGIN);
                return;
            }
            if (ruta == Ruta.MIS_FINCAS && !Sesion.esPropietario()) {
                irA(Ruta.INICIO);
                return;
            }
            if (Sesion.getIdFinca() == null || Sesion.getIdFinca().isBlank()) {
                irA(Ruta.FINCAS);
                return;
            }
        }

        switch (ruta) {
            case LOGIN ->
                ventana.mostrarPanel(new PanelLogin(), true);

            case REGISTRO_USUARIO ->
                ventana.mostrarPanel(new PanelRegistroUsuario(), true);

            case REGISTRO_FINCA ->
                ventana.mostrarPanel(new PanelRegistroFinca(), true);

            case FINCAS ->
                ventana.mostrarPanel(new PanelFincas(), false);

            case INICIO ->
                ventana.mostrarModulo(new PanelInicio(), ruta);

            case GESTION_DIARIA ->
                ventana.mostrarModulo(new PanelGestionDiaria(), ruta);
            
            case PRODUCCION_CAFE ->
                ventana.mostrarModulo(new PanelProduccionCafe(), ruta);

            case HISTORIAL_PAGOS ->
                ventana.mostrarModulo(new PanelHistorial(), ruta);
                
            case MIS_FINCAS ->
                ventana.mostrarModulo(new PanelMisFincas(), ruta);
                
            case GRAFICOS ->
                ventana.mostrarModulo(new PanelGraficos(), ruta);
                
        }
    }
    private static boolean esModulo(Ruta ruta) {
        return switch (ruta) {
            case INICIO, GESTION_DIARIA, PRODUCCION_CAFE, HISTORIAL_PAGOS,
                    MIS_FINCAS, GRAFICOS -> true;
            default -> false;
        };
    }
}
