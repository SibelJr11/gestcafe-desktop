package componentes;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.LayoutManager;
import javax.swing.JViewport;

/** Distribuye las tarjetas como la cuadrícula de FarmsPage. */
public final class CuadriculaFincas implements LayoutManager {

    private static final int ANCHO_TARJETA = 297;
    private static final int ALTO_TARJETA = 174; // 170 de imagen + 4 de sombra.
    private static final int SEPARACION = 16;

    @Override
    public void addLayoutComponent(String name, Component comp) {}

    @Override
    public void removeLayoutComponent(Component comp) {}

    private int anchoDisponible(Container contenedor) {
        if (contenedor.getParent() instanceof JViewport viewport
                && viewport.getExtentSize().width > 0) {
            return viewport.getExtentSize().width;
        }
        return contenedor.getWidth() > 0 ? contenedor.getWidth() : 1334;
    }

    private int columnas(int ancho) {
        // Compensa los 16 px de margen a cada lado del panel principal.
        int ventana = ancho + 32;
        if (ventana >= 1024) return 4;
        if (ventana >= 768) return 3;
        if (ventana >= 640) return 2;
        return 1;
    }

    @Override
    public Dimension preferredLayoutSize(Container contenedor) {
        int ancho = anchoDisponible(contenedor);
        int columnas = columnas(ancho);
        int filas = (contenedor.getComponentCount() + columnas - 1) / columnas;
        int alto = filas == 0 ? 0 : filas * ALTO_TARJETA
                + (filas - 1) * (SEPARACION - 4);
        return new Dimension(ancho, alto);
    }

    @Override
    public Dimension minimumLayoutSize(Container contenedor) {
        return new Dimension(0, 0);
    }

    @Override
    public void layoutContainer(Container contenedor) {
        int ancho = contenedor.getWidth();
        int columnas = columnas(ancho);
        double celda = Math.max(0, (ancho - (columnas - 1) * SEPARACION)
                / (double) columnas);
        int anchoTarjeta = Math.min(ANCHO_TARJETA, (int) celda);

        for (int i = 0; i < contenedor.getComponentCount(); i++) {
            int fila = i / columnas;
            int columna = i % columnas;
            int x = (int) Math.round(columna * (celda + SEPARACION)
                    + (celda - anchoTarjeta) / 2);
            int y = fila * (ALTO_TARJETA + SEPARACION - 4);
            contenedor.getComponent(i).setBounds(x, y, anchoTarjeta, ALTO_TARJETA);
        }
    }
}
