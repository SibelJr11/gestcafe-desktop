package vista;

import componentes.EstiloFincas;
import componentes.TarjetaMiFinca;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.*;
import modelo.Finca;
import navegacion.Navegacion;
import navegacion.Ruta;
import servicio.ServicioMisFincas;
import sesion.Sesion;
import utils.TrabajoSwing;

public class PanelMisFincas extends JPanel {

    private final ServicioMisFincas servicio;
    private final String propietario;
    private boolean iniciado;
    private boolean cargando;

    public PanelMisFincas() {
        this(propietarioActual(), new ServicioMisFincas());
    }

    PanelMisFincas(String propietario, ServicioMisFincas servicio) {
        this.propietario = propietario;
        this.servicio = servicio;
        initComponents();
        configurarVista();
    }

    private static String propietarioActual() {
        JsonObject usuario = Sesion.getUsuario();
        if (usuario == null) return null;
        JsonElement rol = usuario.get("rol");
        JsonElement id = usuario.get("no_identificacion");
        return rol != null && rol.isJsonPrimitive() && "PROPIETARIO".equals(rol.getAsString())
                && id != null && id.isJsonPrimitive() ? id.getAsString() : null;
    }

    private void configurarVista() {
        EstiloFincas.boton(btnNueva);
        EstiloFincas.boton(btnReintentar);
        scrollFincas.setBorder(null);
        scrollFincas.getViewport().setBackground(getBackground());
        scrollFincas.getVerticalScrollBar().setUnitIncrement(20);
        scrollFincas.getViewport().addChangeListener(e -> ajustarColumnas());
        btnNueva.addActionListener(e -> abrirFormulario(null));
        btnReintentar.addActionListener(e -> cargarFincas());
        mostrarEstado("", false);
        btnNueva.setEnabled(propietario != null);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (!iniciado) {
            iniciado = true;
            cargarFincas();
        }
    }

    private void ajustarColumnas() {
        int ancho = scrollFincas.getViewport().getExtentSize().width;
        if (ancho <= 0) return;
        int columnas = Math.max(1, Math.min(3, (ancho + 16) / 364));
        GridLayout layout = (GridLayout) pnlTarjetas.getLayout();
        if (layout.getColumns() != columnas) {
            layout.setColumns(columnas);
            pnlTarjetas.revalidate();
        }
    }

    private void cargarFincas() {
        if (cargando) return;
        if (propietario == null || propietario.isBlank()) {
            mostrarEstado("Este módulo es exclusivo de propietarios.", false);
            btnNueva.setEnabled(false);
            return;
        }

        cambiarEstado(true);
        mostrarEstado("Cargando fincas...", false);
        TrabajoSwing.ejecutar(() -> servicio.cargar(propietario), resultado -> {
            mostrarFincas(resultado);
            cambiarEstado(false);
            mostrarEstado(resultado.isEmpty() ? "No tienes fincas registradas." : "", false);
        }, error -> {
            cambiarEstado(false);
            mostrarEstado(TrabajoSwing.mensaje(error), true);
        });
    }

    private void mostrarFincas(List<Finca> fincas) {
        pnlTarjetas.removeAll();

        for (Finca finca : fincas) {
            TarjetaMiFinca tarjeta = new TarjetaMiFinca(finca,
                    () -> abrirFinca(finca),
                    () -> abrirFormulario(finca),
                    () -> eliminarFinca(finca),
                    () -> asignarAdministrador(finca));
            pnlTarjetas.add(tarjeta);
            if (finca.id().equals(Sesion.getIdFinca())) {
                Sesion.setNombreFinca(finca.nombre());
            }
        }

        pnlTarjetas.setVisible(!fincas.isEmpty());
        ajustarColumnas();
        pnlTarjetas.revalidate();
        pnlTarjetas.repaint();
        pnlLista.revalidate();
    }

    private void abrirFinca(Finca finca) {
        if (cargando) return;
        Sesion.setIdFinca(finca.id());
        Sesion.setNombreFinca(finca.nombre());
        Navegacion.irA(Ruta.INICIO);
    }

    private void abrirFormulario(Finca finca) {
        if (cargando || propietario == null) return;
        DialogFinca dialogo = new DialogFinca(SwingUtilities.getWindowAncestor(this));
        String mensaje = dialogo.abrir(propietario, servicio, finca);
        dialogo.dispose();
        if (mensaje != null) operacionExitosa(mensaje);
    }

    private void asignarAdministrador(Finca finca) {
        if (cargando || propietario == null) return;
        DialogAsignarAdmin dialogo = new DialogAsignarAdmin(SwingUtilities.getWindowAncestor(this));
        String mensaje = dialogo.abrir(servicio, finca);
        dialogo.dispose();
        if (mensaje != null) operacionExitosa(mensaje);
    }

    private void eliminarFinca(Finca finca) {
        if (cargando || propietario == null) return;

        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Estás seguro de eliminar la finca " + finca.nombre() + "?",
                "Cuidado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (opcion != JOptionPane.YES_OPTION) return;

        cambiarEstado(true);
        mostrarEstado("Eliminando finca...", false);
        TrabajoSwing.ejecutar(() -> servicio.eliminar(finca.id()), mensaje -> {
            if (finca.id().equals(Sesion.getIdFinca())) {
                Sesion.setIdFinca(null);
                Sesion.setNombreFinca(null);
            }
            cambiarEstado(false);
            operacionExitosa(mensaje);
        }, error -> {
            cambiarEstado(false);
            mostrarEstado("", false);
            JOptionPane.showMessageDialog(this, TrabajoSwing.mensaje(error),
                    "GestCafe", JOptionPane.ERROR_MESSAGE);
        });
    }

    private void operacionExitosa(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "GestCafe", JOptionPane.INFORMATION_MESSAGE);
        cargarFincas();
    }

    private void cambiarEstado(boolean ocupado) {
        cargando = ocupado;
        btnNueva.setEnabled(!ocupado && propietario != null);
        btnReintentar.setEnabled(!ocupado);
        for (java.awt.Component componente : pnlTarjetas.getComponents()) {
            if (componente instanceof TarjetaMiFinca tarjeta) tarjeta.habilitarAcciones(!ocupado);
        }
    }

    private void mostrarEstado(String mensaje, boolean reintentar) {
        lblEstado.setText(mensaje);
        lblEstado.setVisible(!mensaje.isBlank());
        btnReintentar.setVisible(reintentar);
        pnlEstado.setVisible(!mensaje.isBlank() || reintentar);
        pnlLista.revalidate();
        pnlLista.repaint();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblTitulo = new javax.swing.JLabel();
        btnNueva = new javax.swing.JButton();
        pnlTarjetas = new javax.swing.JPanel();
        lblEstado = new javax.swing.JLabel();
        btnReintentar = new javax.swing.JButton();
        pnlEstado = new javax.swing.JPanel();
        pnlLista = new javax.swing.JPanel();
        scrollFincas = new javax.swing.JScrollPane();

        setBackground(new java.awt.Color(229, 231, 235));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(32, 24, 24, 24));
        lblTitulo.setFont(new java.awt.Font("Segoe UI Semibold", 0, 24));
        lblTitulo.setForeground(new java.awt.Color(27, 27, 27));
        lblTitulo.setText("Mis fincas");
        btnNueva.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnNueva.setBackground(new java.awt.Color(26, 77, 46));
        btnNueva.setForeground(new java.awt.Color(244, 227, 192));
        btnNueva.setText("Nueva finca");
        btnNueva.setFocusPainted(false);
        btnNueva.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/fincas/nueva.png")));
        btnNueva.setIconTextGap(4);
        pnlTarjetas.setBackground(new java.awt.Color(229, 231, 235));
        lblEstado.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblEstado.setForeground(new java.awt.Color(94, 94, 94));
        lblEstado.setText("Cargando fincas...");
        btnReintentar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnReintentar.setBackground(new java.awt.Color(26, 77, 46));
        btnReintentar.setForeground(new java.awt.Color(244, 227, 192));
        btnReintentar.setText("Reintentar");
        btnReintentar.setFocusPainted(false);
        pnlEstado.setBackground(new java.awt.Color(229, 231, 235));
        pnlLista.setBackground(new java.awt.Color(229, 231, 235));
        scrollFincas.setHorizontalScrollBarPolicy(30);
        scrollFincas.setOpaque(false);
        pnlTarjetas.setLayout(new java.awt.GridLayout(0, 3, 16, 16));
        javax.swing.GroupLayout pnlEstadoLayout = new javax.swing.GroupLayout(pnlEstado);
        pnlEstado.setLayout(pnlEstadoLayout);
        pnlEstadoLayout.setHorizontalGroup(
            pnlEstadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlEstadoLayout.createSequentialGroup()
                .addComponent(lblEstado, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(btnReintentar, 110, 110, 110))
        );
        pnlEstadoLayout.setVerticalGroup(
            pnlEstadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlEstadoLayout.createSequentialGroup()
                .addGroup(pnlEstadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(lblEstado, 36, 36, 36)
                .addComponent(btnReintentar, 36, 36, 36)))
        );
        javax.swing.GroupLayout pnlListaLayout = new javax.swing.GroupLayout(pnlLista);
        pnlLista.setLayout(pnlListaLayout);
        pnlListaLayout.setHorizontalGroup(
            pnlListaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(pnlTarjetas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(pnlEstado, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlListaLayout.setVerticalGroup(
            pnlListaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlListaLayout.createSequentialGroup()
                .addComponent(pnlTarjetas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(pnlEstado, 0, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        scrollFincas.setViewportView(pnlLista);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                .addComponent(lblTitulo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(btnNueva, 135, 135, 135))
                .addComponent(scrollFincas, 0, 1078, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(lblTitulo, 32, 32, 32)
                .addComponent(btnNueva, 48, 48, 48))
                .addGap(24, 24, 24)
                .addComponent(scrollFincas, 0, 350, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JButton btnNueva;
    private javax.swing.JPanel pnlTarjetas;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JButton btnReintentar;
    private javax.swing.JPanel pnlEstado;
    private javax.swing.JPanel pnlLista;
    private javax.swing.JScrollPane scrollFincas;
    // End of variables declaration//GEN-END:variables
}
