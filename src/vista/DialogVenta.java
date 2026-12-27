package vista;

import com.toedter.calendar.JCalendar;
import com.toedter.calendar.JDateChooser;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import modelo.VentaCafe;
import servicio.ServicioVentas;
import utils.TrabajoSwing;

/** JDialog Form reutilizable para registrar y modificar ventas de café. */
public class DialogVenta extends JDialog {

    private String idFinca;
    private ServicioVentas servicio;
    private VentaCafe ventaOriginal;
    private boolean guardada;
    private boolean guardando;
    private String mensaje;

    public DialogVenta(Frame padre, boolean modal) {
        this((Window) padre);
        setModal(modal);
    }

    public DialogVenta(Window padre) {
        super(padre, Dialog.ModalityType.APPLICATION_MODAL);
        initComponents();
        configurarEstilo();
        getRootPane().setDefaultButton(btnGuardar);
        btnGuardar.addActionListener(e -> guardar());
        pack();
        setLocationRelativeTo(padre);
    }

    private void configurarEstilo() {
        String estiloCampo = "arc: 16; focusWidth: 0; innerFocusWidth: 0; "
                + "borderColor: #d1d5db; focusedBorderColor: #d1d5db";

        txtCantidad.putClientProperty("FlatLaf.style", estiloCampo);
        txtValor.putClientProperty("FlatLaf.style", estiloCampo);
        txtCantidad.putClientProperty("JTextField.placeholderText", "Cantidad");
        txtValor.putClientProperty("JTextField.placeholderText", "Valor");
        cmbTipoCafe.putClientProperty("FlatLaf.style", estiloCampo
                + "; buttonBackground: #f9fafb");

        btnGuardar.putClientProperty("FlatLaf.style",
                "arc: 16; focusWidth: 0; innerFocusWidth: 0; borderWidth: 0; "
                + "default.borderWidth: 0; default.background: #1a4d2e; "
                + "default.foreground: #f4e3c0; default.hoverBackground: #1a4d2e; "
                + "default.pressedBackground: #143c24");
        btnGuardar.setMargin(new Insets(0, 10, 0, 10));
        btnGuardar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        configurarCampoFecha(dcFecha, txtCantidad);
    }

    private static void configurarCampoFecha(JDateChooser fecha, JTextField referencia) {
        configurarCalendario(fecha);
        fecha.setDateFormatString("dd/MM/yyyy");
        fecha.setOpaque(false);
        fecha.setBorder(new BordeFecha(referencia.getBackground()));

        JComponent editor = fecha.getDateEditor().getUiComponent();
        editor.setFont(referencia.getFont());
        editor.setForeground(referencia.getForeground());
        editor.setBackground(referencia.getBackground());
        editor.setOpaque(false);
        editor.putClientProperty("JTextField.placeholderText", "dd/mm/aaaa");
        editor.setBorder(BorderFactory.createEmptyBorder(0, 11, 0, 0));

        // Botón original: conserva la apertura y selección de JCalendar.
        JButton boton = fecha.getCalendarButton();
        boton.setPreferredSize(new Dimension(44, 40));
        boton.setMargin(new Insets(0, 0, 0, 0));
        boton.setBorder(BorderFactory.createEmptyBorder());
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setOpaque(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setToolTipText("Seleccionar fecha");
        boton.getAccessibleContext().setAccessibleName("Seleccionar fecha");
        boton.setIcon(iconoCalendario());
    }

    private static void configurarCalendario(JDateChooser fecha) {
        // JCalendar toma el fondo de Button.background al inicializar los días.
        // Lo neutralizamos durante esa operación y restauramos el tema enseguida.
        Object fondoOriginal = UIManager.get("Button.background");
        JCalendar calendario = fecha.getJCalendar();
        try {
            UIManager.put("Button.background", Color.WHITE);
            fecha.setLocale(Locale.forLanguageTag("es-CO"));
            calendario.setLocale(Locale.forLanguageTag("es-CO"));
            calendario.getDayChooser().setDayBordersVisible(false);
        } finally {
            UIManager.put("Button.background", fondoOriginal);
        }

        // Solo los botones del calendario, nunca los demás botones de GestCafe.
        for (Component componente : calendario.getDayChooser().getDayPanel().getComponents()) {
            if (componente instanceof JButton dia) {
                dia.putClientProperty("FlatLaf.style",
                        "arc: 6; hoverBackground: #e5e7eb; pressedBackground: #d1d5db");
            }
        }
    }

    private static Icon iconoCalendario() {
        BufferedImage imagen = new BufferedImage(14, 14, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagen.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(17, 24, 19));
        g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(1, 3, 11, 10, 2, 2);
        g.drawLine(1, 6, 12, 6);
        g.drawLine(4, 1, 4, 4);
        g.drawLine(9, 1, 9, 4);
        g.dispose();
        return new ImageIcon(imagen);
    }

    // Un solo contorno redondeado para el editor y el botón.
    private static final class BordeFecha extends AbstractBorder {
        private final Color fondo;

        private BordeFecha(Color fondo) {
            this.fondo = fondo;
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(2, 2, 2, 2);
            return insets;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return getBorderInsets(c, new Insets(0, 0, 0, 0));
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int ancho, int alto) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fondo);
            g2.fillRoundRect(x, y, ancho - 1, alto - 1, 16, 16);
            g2.setColor(new Color(209, 213, 219));
            g2.drawRoundRect(x, y, ancho - 1, alto - 1, 16, 16);
            g2.dispose();
        }
    }

    public boolean abrir(String idFinca, ServicioVentas servicio, VentaCafe venta) {
        this.idFinca = idFinca;
        this.servicio = servicio;
        this.ventaOriginal = venta;
        guardada = false;

        mostrarDatos(venta);
        setLocationRelativeTo(getOwner());
        setVisible(true);

        if (guardada) {
            JOptionPane.showMessageDialog(getOwner(), mensaje, "GestCafe", JOptionPane.INFORMATION_MESSAGE);
        }
        return guardada;
    }

    private void mostrarDatos(VentaCafe venta) {
        boolean editar = venta != null;
        lblTitulo.setText(editar ? "Modificar datos de la venta" : "Nueva venta");
        btnGuardar.setText(editar ? "Modificar" : "Guardar");
        dcFecha.setDate(editar ? convertirFecha(venta.fecha()) : null);
        txtCantidad.setText(editar ? venta.cantidad().stripTrailingZeros().toPlainString() : "");
        txtValor.setText(editar ? venta.valor().stripTrailingZeros().toPlainString() : "");
        cmbTipoCafe.setSelectedItem(editar ? venta.tipoCafe() : "Tipo café");
    }

    private VentaCafe leerVenta() {
        Date fecha = dcFecha.getDate();
        if (fecha == null) {
            throw new IllegalArgumentException("Selecciona una fecha de venta válida.");
        }

        VentaCafe venta = new VentaCafe(
                ventaOriginal == null ? null : ventaOriginal.idVenta(),
                convertirFecha(fecha),
                leerNumero(txtCantidad.getText(), "cantidad"),
                leerNumero(txtValor.getText(), "valor"),
                cmbTipoCafe.getSelectedIndex() > 0 ? (String) cmbTipoCafe.getSelectedItem() : null);
        servicio.validar(venta);
        return venta;
    }

    // JDateChooser usa java.util.Date y el backend recibe una fecha ISO.
    static Date convertirFecha(LocalDate fecha) {
        return Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    static LocalDate convertirFecha(Date fecha) {
        return fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private BigDecimal leerNumero(String texto, String campo) {
        try {
            String numero = texto.strip().replace(',', '.');
            if (!numero.matches("[0-9]+(\\.[0-9]+)?")) throw new NumberFormatException();
            return new BigDecimal(numero);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ingresa un número válido en el campo " + campo + ".");
        }
    }

    private void guardar() {
        if (guardando || servicio == null) return;

        VentaCafe venta;
        try {
            venta = leerVenta();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        cambiarEstado(true);
        TrabajoSwing.ejecutar(() -> servicio.guardar(idFinca, venta), resultado -> {
            mensaje = resultado;
            guardada = true;
            cambiarEstado(false);
            dispose();
        }, error -> {
            cambiarEstado(false);
            mostrarError(TrabajoSwing.mensaje(error));
        });
    }

    private void cambiarEstado(boolean ocupado) {
        guardando = ocupado;
        btnGuardar.setEnabled(!ocupado);
        dcFecha.setEnabled(!ocupado);
        txtCantidad.setEnabled(!ocupado);
        txtValor.setEnabled(!ocupado);
        cmbTipoCafe.setEnabled(!ocupado);
        setDefaultCloseOperation(ocupado
                ? WindowConstants.DO_NOTHING_ON_CLOSE : WindowConstants.DISPOSE_ON_CLOSE);
        btnGuardar.setText(ocupado ? "Guardando..." : ventaOriginal == null ? "Guardar" : "Modificar");
    }

    private void mostrarError(String texto) {
        JOptionPane.showMessageDialog(this, texto, "GestCafe", JOptionPane.ERROR_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlFormulario = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblFecha = new javax.swing.JLabel();
        dcFecha = new com.toedter.calendar.JDateChooser();
        lblCantidad = new javax.swing.JLabel();
        txtCantidad = new javax.swing.JTextField();
        lblValor = new javax.swing.JLabel();
        txtValor = new javax.swing.JTextField();
        lblTipo = new javax.swing.JLabel();
        cmbTipoCafe = new javax.swing.JComboBox<>();
        btnGuardar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("GestCafe");
        setResizable(false);

        pnlFormulario.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormulario.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        lblTitulo.setFont(new java.awt.Font("Segoe UI Semibold", 0, 20)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(27, 27, 27));
        lblTitulo.setText("Nueva venta");
        lblFecha.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblFecha.setForeground(new java.awt.Color(63, 63, 63));
        lblFecha.setText("Selecciona la fecha de venta de café.");
        dcFecha.setMinimumSize(new java.awt.Dimension(280, 44));
        dcFecha.setPreferredSize(new java.awt.Dimension(336, 44));
        lblCantidad.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblCantidad.setForeground(new java.awt.Color(63, 63, 63));
        lblCantidad.setText("Ingrese la cantidad de café que vendió.");
        txtCantidad.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtCantidad.setBackground(new java.awt.Color(249, 250, 251));
        txtCantidad.setForeground(new java.awt.Color(27, 27, 27));
        lblValor.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblValor.setForeground(new java.awt.Color(63, 63, 63));
        lblValor.setText("Ingrese el valor del café vendido.");
        txtValor.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtValor.setBackground(new java.awt.Color(249, 250, 251));
        txtValor.setForeground(new java.awt.Color(27, 27, 27));
        lblTipo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTipo.setForeground(new java.awt.Color(63, 63, 63));
        lblTipo.setText("Tipo de café vendido.");
        cmbTipoCafe.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbTipoCafe.setBackground(new java.awt.Color(249, 250, 251));
        cmbTipoCafe.setForeground(new java.awt.Color(27, 27, 27));
        cmbTipoCafe.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Tipo café", "CAFÉ VERDE", "CAFÉ SECO", "PASILLA"}));
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnGuardar.setBackground(new java.awt.Color(26, 77, 46));
        btnGuardar.setForeground(new java.awt.Color(244, 227, 192));
        btnGuardar.setText("Guardar");
        btnGuardar.setFocusPainted(false);

        javax.swing.GroupLayout pnlFormularioLayout = new javax.swing.GroupLayout(pnlFormulario);
        pnlFormulario.setLayout(pnlFormularioLayout);
        pnlFormularioLayout.setHorizontalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTitulo, 0, 336, Short.MAX_VALUE)
            .addComponent(lblFecha, 0, 336, Short.MAX_VALUE)
            .addComponent(dcFecha, 280, 336, Short.MAX_VALUE)
            .addComponent(lblCantidad, 0, 336, Short.MAX_VALUE)
            .addComponent(txtCantidad, 280, 336, Short.MAX_VALUE)
            .addComponent(lblValor, 0, 336, Short.MAX_VALUE)
            .addComponent(txtValor, 280, 336, Short.MAX_VALUE)
            .addComponent(lblTipo, 0, 336, Short.MAX_VALUE)
            .addComponent(cmbTipoCafe, 280, 336, Short.MAX_VALUE)
            .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnGuardar, 94, 94, 94))
        );
        pnlFormularioLayout.setVerticalGroup(
            pnlFormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormularioLayout.createSequentialGroup()
                .addComponent(lblTitulo, 30, 30, 30)
                .addGap(24, 24, 24)
                .addComponent(lblFecha, 18, 18, 18)
                .addGap(8, 8, 8)
                .addComponent(dcFecha, 44, 44, 44)
                .addGap(10, 10, 10)
                .addComponent(lblCantidad, 18, 18, 18)
                .addGap(8, 8, 8)
                .addComponent(txtCantidad, 42, 42, 42)
                .addGap(10, 10, 10)
                .addComponent(lblValor, 18, 18, 18)
                .addGap(8, 8, 8)
                .addComponent(txtValor, 42, 42, 42)
                .addGap(10, 10, 10)
                .addComponent(lblTipo, 18, 18, 18)
                .addGap(8, 8, 8)
                .addComponent(cmbTipoCafe, 48, 48, 48)
                .addGap(24, 24, 24)
                .addComponent(btnGuardar, 48, 48, 48))
        );

        getContentPane().add(pnlFormulario, java.awt.BorderLayout.CENTER);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGuardar;
    private javax.swing.JComboBox<String> cmbTipoCafe;
    private com.toedter.calendar.JDateChooser dcFecha;
    private javax.swing.JLabel lblCantidad;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblValor;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JTextField txtCantidad;
    private javax.swing.JTextField txtValor;
    // End of variables declaration//GEN-END:variables
}
