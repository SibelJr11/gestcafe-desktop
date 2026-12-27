package vista.gestion;

import componentes.CampoFecha;
import static componentes.EstiloGestion.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import modelo.EmpleadoDisponible;
import modelo.EmpleadoTabla;
import modelo.RegistroHistorial;
import servicio.ServicioGestionDiaria;
import utils.Formateador;
import utils.TrabajoSwing;

/** Modales equivalentes a los formularios web. Se construyen una vez por apertura. */
public final class DialogosGestion {
    private final Component padre;
    private final ServicioGestionDiaria servicio;

    public DialogosGestion(Component padre, ServicioGestionDiaria servicio) {
        this.padre = padre;
        this.servicio = servicio;
    }

    public boolean nuevaSemana(String idFinca) {
        Modal modal = new Modal("Nueva semana de trabajo");
        CampoFecha inicio = new CampoFecha();
        CampoFecha fin = new CampoFecha();
        modal.agregar(etiqueta("Fecha de inicio", Font.PLAIN, 14), 8);
        modal.agregar(inicio, 5);
        modal.agregar(etiqueta("Fecha fin", Font.PLAIN, 14), 12);
        modal.agregar(fin, 5);
        modal.accion("Guardar", () -> {
            LocalDate desde, hasta;
            try {
                desde = LocalDate.parse(inicio.getText().strip());
                hasta = LocalDate.parse(fin.getText().strip());
            } catch (java.time.format.DateTimeParseException e) {
                modal.error("Ingresa ambas fechas con formato AAAA-MM-DD.");
                return;
            }
            if (hasta.isBefore(desde)) {
                modal.error("La fecha final no puede ser anterior a la inicial.");
                return;
            }
            modal.guardar(() -> servicio.nuevaSemana(idFinca, desde, hasta));
        });
        return modal.mostrar();
    }

    public boolean registrarEmpleado() {
        Modal modal = new Modal("Registrar nuevo empleado");
        JTextField nombre = campo("Nombre");
        ((javax.swing.text.AbstractDocument) nombre.getDocument()).setDocumentFilter(
                new javax.swing.text.DocumentFilter() {
                    @Override public void insertString(FilterBypass fb, int offset,
                            String texto, javax.swing.text.AttributeSet attrs) throws javax.swing.text.BadLocationException {
                        super.insertString(fb, offset, texto == null ? null : texto.toUpperCase(Locale.ROOT), attrs);
                    }
                    @Override public void replace(FilterBypass fb, int offset, int longitud,
                            String texto, javax.swing.text.AttributeSet attrs) throws javax.swing.text.BadLocationException {
                        super.replace(fb, offset, longitud, texto == null ? null : texto.toUpperCase(Locale.ROOT), attrs);
                    }
                });
        modal.campo("Nombre del empleado", nombre);
        modal.accion("Guardar", () -> {
            String valor = nombre.getText().strip().toUpperCase(Locale.ROOT);
            if (valor.isBlank() || !valor.matches("[a-zA-ZñÑáéíóúÁÉÍÓÚüÜ ]+")) {
                modal.error("El nombre es obligatorio. Solo se permiten letras y espacios.");
                return;
            }
            modal.guardar(() -> servicio.registrarEmpleado(valor));
        });
        return modal.mostrar();
    }

    public boolean asignarEmpleado(String idSemana, Set<String> asignados) {
        Modal modal = new Modal("Asignar empleado a semana");
        JTextField entrada = campo("Buscar empleado...");
        modal.campo("Selecciona un empleado", entrada);
        DefaultListModel<EmpleadoDisponible> modelo = new DefaultListModel<>();
        JList<EmpleadoDisponible> lista = new JList<>(modelo);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFont(fuente(Font.PLAIN, 14));
        lista.setSelectionBackground(new Color(220, 252, 231));
        lista.setSelectionForeground(VERDE);
        lista.setFixedCellHeight(30);
        JScrollPane scroll = new JScrollPane(lista);
        scroll.setPreferredSize(new Dimension(328, 115));
        scroll.setBorder(BorderFactory.createLineBorder(BORDE));
        modal.agregar(scroll, 6);
        JLabel estado = etiqueta("Escribe un nombre para buscar.", Font.PLAIN, 12);
        modal.agregar(estado, 5);
        final int[] version = {0};
        Timer timer = new Timer(300, null);
        timer.setRepeats(false);
        timer.addActionListener(e -> {
            String termino = entrada.getText().strip();
            int actual = version[0];
            if (termino.isBlank()) {
                estado.setText("Escribe un nombre para buscar.");
                return;
            }
            estado.setText("Buscando...");
            TrabajoSwing.ejecutar(() -> servicio.buscarEmpleados(termino), encontrados -> {
                if (!modal.isDisplayable() || actual != version[0]) return;
                modelo.clear();
                encontrados.forEach(modelo::addElement);
                estado.setText(encontrados.isEmpty() ? "No se encontraron empleados." : "Selecciona un resultado.");
            }, error -> {
                if (modal.isDisplayable() && actual == version[0])
                    estado.setText(TrabajoSwing.mensaje(error));
            });
        });
        entrada.getDocument().addDocumentListener(alCambiar(() -> {
            version[0]++;
            modelo.clear();
            timer.restart();
        }));
        modal.accion("Asignar", () -> {
            EmpleadoDisponible empleado = lista.getSelectedValue();
            if (empleado == null) {
                modal.error("Selecciona un empleado de la lista.");
                return;
            }
            if (asignados.contains(empleado.idEmpleado())) {
                modal.error("El empleado ya se encuentra asignado a esta semana.");
                return;
            }
            timer.stop();
            version[0]++;
            modal.guardar(() -> servicio.asignarEmpleado(idSemana, empleado.idEmpleado()));
        });
        boolean intento = modal.mostrar();
        timer.stop();
        version[0]++;
        return intento;
    }

    public boolean agregarKilos(EmpleadoTabla empleado) {
        Modal modal = new Modal("Agregar kilos");
        JTextField kilos = campo("Kilos");
        modal.campo("Cantidad de kilos", kilos);
        modal.accion("Guardar", () -> {
            int cantidad;
            try {
                if (!kilos.getText().strip().matches("[0-9]+")) throw new NumberFormatException();
                cantidad = Integer.parseInt(kilos.getText().strip());
                if (cantidad <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                modal.error("Ingresa una cantidad entera positiva de kilos.");
                return;
            }
            modal.guardar(() -> servicio.agregarKilos(empleado.getIdAsignacion(), cantidad));
        });
        return modal.mostrar();
    }

    public boolean adelantos(EmpleadoTabla empleado) {
        Modal modal = new Modal("Registrar adelanto");
        JTextField monto = campo("Monto");
        modal.agregar(etiqueta("Ingrese el monto del adelanto.", Font.PLAIN, 14), 8);
        JPanel fila = transparente(new BorderLayout(8, 0));
        JButton guardar = boton("Guardar", null, 86, 38);
        fila.add(monto, BorderLayout.CENTER);
        fila.add(guardar, BorderLayout.EAST);
        modal.agregar(fila, 8);
        modal.configurarAccion(guardar, () -> {
            String valor = monto.getText().strip();
            if (!valor.matches("[0-9]+")) {
                modal.error("El monto es obligatorio. Solo se permiten números.");
                return;
            }
            BigDecimal cantidad = new BigDecimal(valor);
            if (cantidad.signum() <= 0) {
                modal.error("El monto debe ser mayor que cero.");
                return;
            }
            modal.guardar(() -> servicio.registrarAdelanto(empleado.getIdAsignacion(), cantidad));
        });
        JLabel titulo = etiqueta("Historial de adelantos", Font.BOLD, 20);
        modal.agregar(titulo, 16);
        cargarHistorial(modal, () -> servicio.historialAdelantos(empleado.getIdAsignacion()), true);
        return modal.mostrar();
    }

    public void historialKilos(EmpleadoTabla empleado) {
        Modal modal = new Modal("Historial de esta semana");
        cargarHistorial(modal, () -> servicio.historialKilos(empleado.getIdAsignacion()), false);
        modal.mostrar();
    }

    private void cargarHistorial(Modal modal, Callable<List<RegistroHistorial>> tarea, boolean dinero) {
        JPanel registros = columna();
        registros.setBackground(Color.WHITE);
        registros.add(etiqueta("Cargando historial...", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(registros);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setPreferredSize(new Dimension(328, 270));
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        modal.agregar(scroll, 8);
        // El diálogo ya está construido. Se inicia la consulta al entrar en el bucle modal.
        SwingUtilities.invokeLater(() -> TrabajoSwing.ejecutar(tarea, lista -> {
            if (!modal.isDisplayable()) return;
            registros.removeAll();
            if (lista.isEmpty()) {
                registros.add(etiqueta(dinero ? "No hay adelantos registrados."
                        : "No hay kilos registrados.", Font.PLAIN, 14));
            } else {
                Map<String, List<RegistroHistorial>> agrupados = new LinkedHashMap<>();
                for (RegistroHistorial r : lista)
                    agrupados.computeIfAbsent(r.fecha(), clave -> new java.util.ArrayList<>()).add(r);
                agrupados.forEach((fecha, items) -> registros.add(grupo(fecha, items, dinero)));
            }
            registros.revalidate();
            registros.repaint();
        }, error -> {
            if (!modal.isDisplayable()) return;
            registros.removeAll();
            JLabel mensaje = etiqueta("No se pudo cargar el historial.", Font.PLAIN, 14);
            mensaje.setToolTipText(TrabajoSwing.mensaje(error));
            registros.add(mensaje);
            registros.revalidate();
            registros.repaint();
        }));
    }

    private JPanel grupo(String fecha, List<RegistroHistorial> items, boolean dinero) {
        JPanel grupo = columna();
        grupo.setOpaque(true);
        grupo.setBackground(CAMPO);
        grupo.setBorder(new EmptyBorder(12, 10, 10, 10));
        grupo.add(etiqueta(fechaLegible(fecha), Font.BOLD, 14));
        grupo.add(Box.createVerticalStrut(8));
        for (RegistroHistorial r : items) {
            JPanel fila = new JPanel(new BorderLayout(5, 0));
            fila.setBackground(new Color(220, 252, 231));
            fila.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(187, 247, 208)),
                    new EmptyBorder(10, 10, 10, 10)));
            fila.add(etiqueta(r.hora(), Font.PLAIN, 13), BorderLayout.WEST);
            JLabel valor = etiqueta(dinero ? Formateador.convertirAPesosColombianos(r.valor())
                    : r.valor().stripTrailingZeros().toPlainString() + " kg", Font.BOLD, 17);
            valor.setForeground(VERDE);
            fila.add(valor, BorderLayout.EAST);
            fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            grupo.add(fila);
            grupo.add(Box.createVerticalStrut(6));
        }
        grupo.setMaximumSize(new Dimension(Integer.MAX_VALUE, grupo.getPreferredSize().height + 2));
        return grupo;
    }

    private String fechaLegible(String fecha) {
        try {
            return LocalDate.parse(fecha.substring(0, 10)).format(
                    DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' uuuu", Locale.forLanguageTag("es-CO")));
        } catch (RuntimeException e) {
            return fecha;
        }
    }

    public static DocumentListener alCambiar(Runnable accion) {
        return new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { accion.run(); }
            @Override public void removeUpdate(DocumentEvent e) { accion.run(); }
            @Override public void changedUpdate(DocumentEvent e) { accion.run(); }
        };
    }

    private final class Modal extends JDialog {
        private final JPanel contenido = columna();
        private final JLabel mensaje = etiqueta(" ", Font.PLAIN, 12);
        private JButton principal;
        private boolean trabajando;
        private boolean intento;

        Modal(String titulo) {
            super(SwingUtilities.getWindowAncestor(padre), titulo, ModalityType.APPLICATION_MODAL);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            setResizable(false);
            JPanel base = new JPanel(new BorderLayout());
            base.setBackground(Color.WHITE);
            base.setBorder(new EmptyBorder(18, 24, 18, 24));
            JLabel texto = etiqueta(titulo, Font.BOLD, 20);
            texto.setForeground(TITULO);
            base.add(texto, BorderLayout.NORTH);
            contenido.setBorder(new EmptyBorder(16, 0, 0, 0));
            base.add(contenido, BorderLayout.CENTER);
            mensaje.setForeground(new Color(185, 28, 28));
            mensaje.setPreferredSize(new Dimension(328, 32));
            base.add(mensaje, BorderLayout.SOUTH);
            setContentPane(base);
            getRootPane().registerKeyboardAction(e -> { if (!trabajando) dispose(); },
                    KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        }

        void agregar(JComponent componente, int espacio) {
            if (espacio > 0) contenido.add(Box.createVerticalStrut(espacio));
            componente.setAlignmentX(Component.LEFT_ALIGNMENT);
            Dimension pref = componente.getPreferredSize();
            componente.setMaximumSize(new Dimension(Integer.MAX_VALUE, pref.height));
            contenido.add(componente);
        }

        void campo(String label, JTextField campo) {
            JLabel titulo = etiqueta(label, Font.PLAIN, 14);
            titulo.setLabelFor(campo);
            agregar(titulo, 8);
            agregar(campo, 5);
        }

        void accion(String texto, Runnable accion) {
            JPanel fila = transparente(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            JButton boton = boton(texto, null, 96, 44);
            fila.add(boton);
            agregar(fila, 16);
            configurarAccion(boton, accion);
        }

        void configurarAccion(JButton boton, Runnable accion) {
            principal = boton;
            boton.addActionListener(e -> {
                if (!trabajando) {
                    mensaje.setText(" ");
                    accion.run();
                }
            });
            getRootPane().setDefaultButton(boton);
        }

        void error(String texto) {
            mensaje.setText("<html><body style='width:325px'>" + escapar(texto) + "</body></html>");
        }

        private String escapar(String texto) {
            return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }

        void guardar(Callable<String> tarea) {
            trabajando = true;
            intento = true;
            setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
            habilitar(contenido, false);
            principal.setEnabled(false);
            principal.setText("Guardando...");
            TrabajoSwing.ejecutar(tarea, respuesta -> {
                dispose();
                JOptionPane.showMessageDialog(padre, respuesta, "GestCafe", JOptionPane.INFORMATION_MESSAGE);
            }, error -> {
                dispose();
                JOptionPane.showMessageDialog(padre, TrabajoSwing.mensaje(error)
                        + "\nVerifica si la operación se guardó antes de volver a intentar.",
                        "GestCafe", JOptionPane.ERROR_MESSAGE);
            });
        }

        private void habilitar(Container contenedor, boolean activo) {
            for (Component c : contenedor.getComponents()) {
                c.setEnabled(activo);
                if (c instanceof Container hijo) habilitar(hijo, activo);
            }
        }

        boolean mostrar() {
            pack();
            setSize(Math.max(384, getWidth()), getHeight());
            setLocationRelativeTo(padre);
            setVisible(true);
            return intento;
        }
    }
}
