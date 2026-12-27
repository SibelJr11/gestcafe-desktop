package navegacion;

import java.util.Objects;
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
                ventana.mostrarPanel(new PanelInicio(), false);

            case GESTION_DIARIA ->
                ventana.mostrarPanel(new PanelGestionDiaria(), false);
            
            case PRODUCCION_CAFE ->
                ventana.mostrarPanel(new PanelProduccionCafe(), false);

            case HISTORIAL_PAGOS ->
                ventana.mostrarPanel(new PanelHistorial(), false);
                
            case MIS_FINCAS ->
                ventana.mostrarPanel(new PanelMisFincas(), false);
                
            case GRAFICOS ->
                ventana.mostrarPanel(new PanelGraficos(), false);
                
        }
    }
}