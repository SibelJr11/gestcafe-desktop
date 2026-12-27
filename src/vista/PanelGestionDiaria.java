package vista;

import static componentes.EstiloGestion.*;
import componentes.OpcionesEmpleado;
import componentes.TablaGestion;
import java.awt.*;
import java.beans.PropertyChangeListener;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import modelo.EmpleadoTabla;
import modelo.EmpleadosTableModel;
import modelo.EstadoGestion;
import servicio.ServicioGestionDiaria;
import sesion.Sesion;
import utils.Formateador;
import utils.TrabajoSwing;
import vista.gestion.DialogosGestion;

/** Módulo Gestión Diaria. Puede montarse directamente dentro del dashboard. */
public class PanelGestionDiaria extends JPanel {
    private static final int POR_PAGINA = 5;
    private final String idFinca;
    private final ServicioGestionDiaria servicio;
    private final Supplier<BigDecimal> precio;
    private final DialogosGestion dialogos;

    private EstadoGestion estado = new EstadoGestion("", List.of());
    private int pagina = 1;
    private boolean ocupado;
    private boolean datosCargados;
    private boolean vistaInicializada;
    private boolean escuchandoPrecio;
    private final PropertyChangeListener cambioPrecio = e ->
            SwingUtilities.invokeLater(this::actualizarPrecioArroba);

    private final EmpleadosTableModel modeloTabla = new EmpleadosTableModel();
    private final TablaGestion tblEmpleados = new TablaGestion(modeloTabla, this::ejecutarAccionEmpleado);
    private final JScrollPane scrollEmpleados = tblEmpleados.crearScroll();

    private final JButton btnFinalizar = boton("Finalizar", "CheckCircle", 110, 48);
    private final JButton btnAsignar = boton("Asignar", "ClipboardDocumentCheck", 108, 48);
    private final JButton btnEmpleado = boton("Empleado", "UserPlus", 116, 48);
    private final JButton btnCrearSemana = boton("Crear nueva semana", null, 0, 48);
    private final JButton btnAnterior = boton("", "ChevronLeft", 40, 32);
    private final JButton btnSiguiente = boton("", "ChevronRight", 40, 32);
    private final JButton btnReintentar = boton("Reintentar", null, 110, 38);
    private final JButton btnReintentarActualizacion = boton("Reintentar", null, 104, 32);
    private final JTextField txtBuscar = buscador();

    private final JLabel lblCantidadEmpleados = etiqueta("Empleados: 0", Font.PLAIN, 14);
    private final JLabel lblPagina = etiqueta("Página 0 de 0", Font.PLAIN, 14);
    private final JLabel lblTotalKilos = etiqueta("Total kilos recolectados: 0", Font.BOLD, 18);
    private final JLabel lblTotalPagar = etiqueta("Total a pagar: $ 0", Font.BOLD, 18);
    private final JLabel lblEstado = etiqueta("Cargando gestión diaria...", Font.PLAIN, 14);
    private final JLabel lblActualizacion = etiqueta("Actualizando...", Font.PLAIN, 13);
    private final JLabel lblSinResultados = etiqueta("No hay empleados asignados.", Font.PLAIN, 14);

    private final JPanel pnlAcciones = transparente(new FlowLayout(FlowLayout.RIGHT, 5, 0));
    private final JPanel pnlEncabezado = transparente(new BorderLayout(12, 8));
    private final JPanel pnlContenido = transparente(new BorderLayout());
    private final JPanel pnlTabla = transparente(new BorderLayout(0, 12));
    private final JPanel pnlMensaje = transparente(new BorderLayout(8, 0));
    private final JPanel pnlSemana = transparente(new BorderLayout());
    private final JPanel pnlBuscador = transparente(new BorderLayout(12, 0));
    private final JPanel pnlAviso = transparente(new FlowLayout(FlowLayout.RIGHT, 8, 0));

    public PanelGestionDiaria() {
        this(Sesion.getIdFinca(), new ServicioGestionDiaria(),
                () -> BigDecimal.valueOf(Sesion.getPrecioArroba()));
    }

    // Permite probar la vista sin hacer peticiones al backend.
    PanelGestionDiaria(String idFinca, ServicioGestionDiaria servicio, Supplier<BigDecimal> precio) {
        this.idFinca = idFinca;
        this.servicio = servicio;
        this.precio = precio;
        this.dialogos = new DialogosGestion(this, servicio);
        construirVista();
        configurarEventos();
        mostrarEstado();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (!escuchandoPrecio) {
            Sesion.escucharPrecioArroba(cambioPrecio);
            escuchandoPrecio = true;
        }
        if (!ocupado) recargar();
    }

    @Override
    public void removeNotify() {
        if (escuchandoPrecio) {
            Sesion.dejarDeEscucharPrecioArroba(cambioPrecio);
            escuchandoPrecio = false;
        }
        super.removeNotify();
    }

    private void construirVista() {
        setLayout(new BorderLayout());
        setBackground(FONDO);
        JPanel cuerpo = new CuerpoDesplazable();
        cuerpo.setLayout(new GridBagLayout());
        cuerpo.setBackground(FONDO);
        cuerpo.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel pnlGestion = tarjeta(new BorderLayout(0, 20), 24);
        JLabel titulo = etiqueta("Gestión de empleados", Font.BOLD, 24);
        titulo.setForeground(TITULO);
        pnlEncabezado.add(titulo, BorderLayout.WEST);
        pnlAcciones.add(btnFinalizar);
        pnlAcciones.add(btnAsignar);
        pnlAcciones.add(btnEmpleado);
        pnlEncabezado.add(pnlAcciones, BorderLayout.EAST);
        pnlEncabezado.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) {
                Object destino = pnlEncabezado.getWidth() < 650 ? BorderLayout.SOUTH : BorderLayout.EAST;
                BorderLayout layout = (BorderLayout) pnlEncabezado.getLayout();
                if (!destino.equals(layout.getConstraints(pnlAcciones))) {
                    pnlEncabezado.remove(pnlAcciones);
                    pnlEncabezado.add(pnlAcciones, destino);
                    pnlEncabezado.revalidate();
                }
            }
        });
        pnlGestion.add(pnlEncabezado, BorderLayout.NORTH);
        pnlGestion.add(pnlContenido, BorderLayout.CENTER);

        JPanel buscador = transparente(new FlowLayout(FlowLayout.LEFT, 0, 0));
        txtBuscar.setPreferredSize(new Dimension(288, 34));
        buscador.add(txtBuscar);
        pnlBuscador.add(buscador, BorderLayout.WEST);
        pnlAviso.add(lblActualizacion);
        pnlAviso.add(btnReintentarActualizacion);
        pnlBuscador.add(pnlAviso, BorderLayout.EAST);
        pnlTabla.add(pnlBuscador, BorderLayout.NORTH);
        JPanel centro = transparente(new BorderLayout(0, 6));
        centro.add(scrollEmpleados, BorderLayout.CENTER);
        lblSinResultados.setHorizontalAlignment(SwingConstants.CENTER);
        lblSinResultados.setBorder(new EmptyBorder(14, 0, 14, 0));
        centro.add(lblSinResultados, BorderLayout.SOUTH);
        pnlTabla.add(centro, BorderLayout.CENTER);

        JPanel paginacion = transparente(new BorderLayout(8, 0));
        paginacion.add(lblCantidadEmpleados, BorderLayout.WEST);
        JPanel controles = transparente(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controles.add(lblPagina);
        controles.add(btnAnterior);
        controles.add(btnSiguiente);
        btnAnterior.getAccessibleContext().setAccessibleName("Página anterior");
        btnSiguiente.getAccessibleContext().setAccessibleName("Página siguiente");
        btnAnterior.setToolTipText("Página anterior");
        btnSiguiente.setToolTipText("Página siguiente");
        paginacion.add(controles, BorderLayout.EAST);
        pnlTabla.add(paginacion, BorderLayout.SOUTH);

        pnlSemana.add(btnCrearSemana, BorderLayout.CENTER);
        pnlMensaje.add(lblEstado, BorderLayout.CENTER);
        pnlMensaje.add(btnReintentar, BorderLayout.EAST);

        JPanel pnlTotales = tarjeta(new GridLayout(2, 1, 0, 8), 24);
        pnlTotales.add(lblTotalKilos);
        pnlTotales.add(lblTotalPagar);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH;
        cuerpo.add(pnlGestion, gbc);
        gbc.gridy++;
        gbc.insets = new Insets(16, 0, 0, 0);
        cuerpo.add(pnlTotales, gbc);
        gbc.gridy++;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 0);
        cuerpo.add(Box.createGlue(), gbc);

        JScrollPane scrollGeneral = new JScrollPane(cuerpo,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollGeneral.setBorder(null);
        scrollGeneral.getViewport().setBackground(FONDO);
        scrollGeneral.getVerticalScrollBar().setUnitIncrement(20);
        add(scrollGeneral, BorderLayout.CENTER);
    }

    private void configurarEventos() {
        btnReintentar.addActionListener(e -> recargar());
        btnReintentarActualizacion.addActionListener(e -> recargar());
        btnCrearSemana.addActionListener(e -> {
            if (!ocupado && datosCargados && !estado.semanaActiva()
                    && dialogos.nuevaSemana(idFinca)) recargar();
        });
        btnEmpleado.addActionListener(e -> {
            // Registrar en el catálogo no cambia los empleados asignados a la semana.
            if (puedeEditar()) dialogos.registrarEmpleado();
        });
        btnAsignar.addActionListener(e -> {
            if (!puedeEditar()) return;
            Set<String> asignados = estado.empleados().stream()
                    .map(EmpleadoTabla::getIdEmpleado).collect(Collectors.toSet());
            if (dialogos.asignarEmpleado(estado.idSemana(), asignados)) actualizarEmpleados();
        });
        btnFinalizar.addActionListener(e -> finalizarSemana());
        txtBuscar.getDocument().addDocumentListener(DialogosGestion.alCambiar(() -> {
            pagina = 1;
            mostrarEmpleados();
        }));
        btnAnterior.addActionListener(e -> { if (pagina > 1) { pagina--; mostrarEmpleados(); } });
        btnSiguiente.addActionListener(e -> { pagina++; mostrarEmpleados(); });
    }

    private boolean puedeEditar() {
        return !ocupado && datosCargados && estado.semanaActiva()
                && idFinca != null && idFinca.equals(Sesion.getIdFinca());
    }

    /** Carga inicial o cambio real de semana. La vista existente permanece montada. */
    public final void recargar() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::recargar);
            return;
        }
        if (ocupado) return;
        if (idFinca == null || idFinca.isBlank()) {
            falloCarga("Selecciona una finca antes de continuar.");
            return;
        }
        BigDecimal precioActual = precio.get();
        consultarDatos(() -> servicio.cargar(idFinca, precioActual));
    }

    /** Actualización parcial: una sola consulta, sin volver a pedir la semana. */
    void actualizarEmpleados() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::actualizarEmpleados);
            return;
        }
        if (ocupado) return;
        if (!vistaInicializada || !estado.semanaActiva()) {
            recargar();
            return;
        }
        String idSemana = estado.idSemana();
        BigDecimal precioActual = precio.get();
        consultarDatos(() -> new EstadoGestion(idSemana,
                servicio.cargarEmpleados(idFinca, precioActual)));
    }

    private void consultarDatos(Callable<EstadoGestion> consulta) {
        ocupado = true;
        datosCargados = false;
        lblEstado.setText(vistaInicializada ? "Actualizando datos..." : "Cargando gestión diaria...");
        lblActualizacion.setText("Actualizando...");
        lblActualizacion.setToolTipText(null);
        mostrarEstado();
        TrabajoSwing.ejecutar(consulta, recibido -> {
            ocupado = false;
            aplicarEstado(recibido);
        }, error -> {
            ocupado = false;
            falloCarga(TrabajoSwing.mensaje(error));
        });
    }

    // Actualiza los importes si el navbar cambia Sesion.setPrecioArroba(precio).
    public void actualizarPrecioArroba() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::actualizarPrecioArroba);
            return;
        }
        if (!datosCargados) return;
        BigDecimal precioActual = precio.get();
        estado = new EstadoGestion(estado.idSemana(), estado.empleados().stream()
                .map(e -> e.conPrecio(precioActual)).toList());
        mostrarEmpleados();
        actualizarTotales();
    }

    void aplicarEstado(EstadoGestion recibido) {
        // Reiniciar página y búsqueda únicamente cuando realmente cambia la semana.
        boolean nuevaSemana = vistaInicializada
                && !java.util.Objects.equals(estado.idSemana(), recibido.idSemana());
        estado = recibido;
        vistaInicializada = true;
        datosCargados = true;
        if (nuevaSemana) {
            pagina = 1;
            txtBuscar.setText("");
        }
        actualizarPrecioArroba();
        mostrarEstado();
    }

    private void falloCarga(String mensaje) {
        datosCargados = false;
        // Se conservan los últimos datos visibles, pero se impiden escrituras hasta reintentar.
        String seguro = mensaje.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        lblEstado.setText("<html>" + seguro + "</html>");
        lblActualizacion.setText("No se pudo actualizar");
        lblActualizacion.setToolTipText(mensaje);
        mostrarEstado();
    }

    private void mostrarEstado() {
        boolean activa = vistaInicializada && estado.semanaActiva();
        pnlAcciones.setVisible(activa);

        // Cambiar de contenido solo en la carga inicial o al abrir/cerrar una semana.
        JPanel destino = !vistaInicializada ? pnlMensaje : activa ? pnlTabla : pnlSemana;
        if (destino.getParent() != pnlContenido) {
            pnlContenido.removeAll();
            pnlContenido.add(destino, BorderLayout.CENTER);
        }

        JPanel padreAviso = activa ? pnlBuscador : pnlSemana;
        if (vistaInicializada && pnlAviso.getParent() != padreAviso) {
            if (pnlAviso.getParent() != null) pnlAviso.getParent().remove(pnlAviso);
            padreAviso.add(pnlAviso, activa ? BorderLayout.EAST : BorderLayout.SOUTH);
        }
        boolean reintentar = !ocupado && !datosCargados
                && idFinca != null && !idFinca.isBlank();
        btnReintentar.setVisible(reintentar);
        btnReintentarActualizacion.setVisible(reintentar);
        pnlAviso.setVisible(vistaInicializada && (ocupado || !datosCargados));

        boolean editar = activa && datosCargados && !ocupado;
        if (!editar && tblEmpleados.isEditing()) tblEmpleados.getCellEditor().cancelCellEditing();
        btnFinalizar.setEnabled(editar);
        btnAsignar.setEnabled(editar);
        btnEmpleado.setEnabled(editar);
        tblEmpleados.setEnabled(editar);
        btnCrearSemana.setEnabled(vistaInicializada && !activa && datosCargados && !ocupado);
        // El buscador, las páginas y el desplazamiento de la tabla siguen disponibles.
        tblEmpleados.repaint();
        revalidate();
        repaint();
    }

    private void mostrarEmpleados() {
        if (tblEmpleados.isEditing()) tblEmpleados.getCellEditor().cancelCellEditing();
        String termino = txtBuscar.getText().strip().toLowerCase(Locale.ROOT);
        List<EmpleadoTabla> filtrados = estado.empleados().stream()
                .filter(e -> e.getNombre().toLowerCase(Locale.ROOT).contains(termino)).toList();
        int cantidad = filtrados.size();
        int paginas = (cantidad + POR_PAGINA - 1) / POR_PAGINA;
        pagina = Math.max(1, Math.min(pagina, Math.max(1, paginas)));
        int inicio = Math.min(cantidad, (pagina - 1) * POR_PAGINA);
        int fin = Math.min(cantidad, inicio + POR_PAGINA);
        modeloTabla.setEmpleados(filtrados.subList(inicio, fin));
        lblCantidadEmpleados.setText("Empleados: " + cantidad);
        lblPagina.setText("Página " + (paginas == 0 ? 0 : pagina) + " de " + paginas);
        btnAnterior.setEnabled(pagina > 1);
        btnSiguiente.setEnabled(pagina < paginas);
        lblSinResultados.setVisible(cantidad == 0);
        lblSinResultados.setText(termino.isEmpty() ? "No hay empleados asignados."
                : "No se encontraron empleados.");
        scrollEmpleados.revalidate();
        pnlTabla.revalidate();
        pnlTabla.repaint();
    }

    private void actualizarTotales() {
        long kilos = estado.empleados().stream().mapToLong(EmpleadoTabla::getKilos).sum();
        // Igual a FooterTable.jsx: suma bruta, sin descontar los adelantos.
        BigDecimal total = estado.empleados().stream().map(EmpleadoTabla::getSalario)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        lblTotalKilos.setText("Total kilos recolectados: " + kilos);
        lblTotalPagar.setText("Total a pagar: " + Formateador.convertirAPesosColombianos(total));
        lblTotalPagar.setToolTipText("Total bruto de salarios, igual al resumen de la web.");
    }

    private void finalizarSemana() {
        if (!puedeEditar()) return;
        if (confirmar("Finalizar semana", "¿Deseas finalizar esta semana de trabajo?\n"
                + "El servidor validará si quedan operaciones pendientes.")) {
            String id = estado.idSemana();
            ejecutarOperacion(() -> servicio.finalizarSemana(id), true);
        }
    }

    private void ejecutarAccionEmpleado(OpcionesEmpleado.Accion accion, EmpleadoTabla empleado) {
        if (!puedeEditar()) return;
        switch (accion) {
            case KILOS -> { if (dialogos.agregarKilos(empleado)) actualizarEmpleados(); }
            case ADELANTOS -> { if (dialogos.adelantos(empleado)) actualizarEmpleados(); }
            case HISTORIAL -> { if (empleado.getKilos() > 0) dialogos.historialKilos(empleado); }
            case PAGAR -> realizarPago(empleado);
        }
    }

    private void realizarPago(EmpleadoTabla empleado) {
        if (empleado.getKilos() <= 0) {
            JOptionPane.showMessageDialog(this,
                    "No puedes realizarle el pago porque aún no ha trabajado.",
                    "GestCafe", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BigDecimal precioActual = precio.get();
        EmpleadoTabla calculado = empleado.conPrecio(precioActual);
        String mensaje = calculado.getNombre()
                + "\nKilos: " + calculado.getKilos()
                + "\nSalario bruto: " + Formateador.convertirAPesosColombianos(calculado.getSalario())
                + "\nAdelantos: " + Formateador.convertirAPesosColombianos(calculado.getAdelantos())
                + "\nTotal a pagar: " + Formateador.convertirAPesosColombianos(calculado.getTotalPagar())
                + "\n\n¿Confirmas el registro del pago?";
        if (confirmar("Registrar pago", mensaje)) {
            ejecutarOperacion(() -> servicio.registrarPago(calculado, precioActual), false);
        }
    }

    private boolean confirmar(String titulo, String mensaje) {
        return JOptionPane.showConfirmDialog(this, mensaje, titulo,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private void ejecutarOperacion(Callable<String> tarea, boolean cambiaSemana) {
        if (ocupado) return;
        ocupado = true;
        datosCargados = false;
        lblEstado.setText("Guardando cambios...");
        lblActualizacion.setText("Guardando...");
        mostrarEstado();
        TrabajoSwing.ejecutar(tarea, respuesta -> {
            ocupado = false;
            if (isDisplayable()) {
                actualizarDespuesDeOperacion(cambiaSemana);
                JOptionPane.showMessageDialog(this, respuesta, "GestCafe", JOptionPane.INFORMATION_MESSAGE);
            }
        }, error -> {
            ocupado = false;
            if (isDisplayable()) {
                actualizarDespuesDeOperacion(cambiaSemana);
                JOptionPane.showMessageDialog(this, TrabajoSwing.mensaje(error)
                        + "\nSe volverán a consultar los datos antes de permitir otra operación.",
                        "GestCafe", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void actualizarDespuesDeOperacion(boolean cambiaSemana) {
        if (cambiaSemana) recargar();
        else actualizarEmpleados();
    }

    private static final class CuerpoDesplazable extends JPanel implements Scrollable {
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) { return 20; }
        @Override public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
            return Math.max(20, visible.height - 32);
        }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
