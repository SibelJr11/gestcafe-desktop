package vista;

import componentes.EstiloGestion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.beans.PropertyChangeListener;
import java.time.Year;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import navegacion.Navegacion;
import navegacion.Ruta;
import sesion.Sesion;
import utils.Formateador;

/** Contenedor de los módulos de GestCafe. */
public class Dashboard extends JPanel {

    private static final Color VERDE = EstiloGestion.VERDE;
    private static final Color VERDE_ACTIVO = new Color(22, 65, 40);
    private final Map<Ruta, JButton> opciones;
    private final JPopupMenu menuUsuario = new JPopupMenu();
    private final JMenuItem itemUsuario = new JMenuItem();
    private final PropertyChangeListener cambioFinca = e -> actualizarFinca();
    private final PropertyChangeListener cambioPrecio = e -> actualizarPrecio();
    private boolean actualizandoPrecio;

    public Dashboard() {
        initComponents();
        opciones = Map.of(
                Ruta.INICIO, btnInicio,
                Ruta.GESTION_DIARIA, btnGestion,
                Ruta.PRODUCCION_CAFE, btnProduccion,
                Ruta.HISTORIAL_PAGOS, btnHistorial,
                Ruta.MIS_FINCAS, btnFincas,
                Ruta.GRAFICOS, btnGraficos);
        configurarVista();
        configurarEventos();
        actualizarUsuario();
        actualizarFinca();
        actualizarPrecio();
    }

    private void configurarVista() {
        opciones.values().forEach(boton -> {
            boton.putClientProperty("FlatLaf.style",
                    "arc: 8; borderWidth: 0; hoverBackground: #2E7D32; pressedBackground: #164128");
            boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        });

        DefaultComboBoxModel<Integer> precios = new DefaultComboBoxModel<>();
        for (int precio = 5000; precio <= 20000; precio += 500) {
            precios.addElement(precio);
        }
        cmbPrecio.setModel(precios);
        cmbPrecio.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> lista,
                    Object valor, int indice, boolean seleccionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
                if (valor instanceof Integer precio) {
                    setText(Formateador.convertirAPesosColombianos(precio));
                }
                setHorizontalAlignment(SwingConstants.CENTER);
                return this;
            }
        });
        cmbPrecio.putClientProperty("FlatLaf.style",
                "borderWidth: 0; arrowType: triangle; buttonStyle: none; padding: 0,0,0,0");
        cmbPrecio.setToolTipText("Precio de la arroba");
        cmbPrecio.getAccessibleContext().setAccessibleName("Precio de la arroba");

        btnPerfil.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnPerfil.setBorderPainted(false);
        btnPerfil.setContentAreaFilled(false);
        btnPerfil.setOpaque(false);
        btnPerfil.setToolTipText("Menú de usuario");
        btnPerfil.getAccessibleContext().setAccessibleName("Menú de usuario");

        configurarMenuUsuario();
        pnlNavbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(218, 220, 224)),
                BorderFactory.createEmptyBorder(7, 10, 6, 10)));
        lblCopyright.setText("COPYRIGHT © " + Year.now(
                java.time.ZoneId.of("America/Bogota")) + " GESTCAFÉ");
    }

    private void configurarMenuUsuario() {
        menuUsuario.setBackground(Color.WHITE);
        menuUsuario.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        itemUsuario.setIcon(icono("usuario"));
        itemUsuario.setFont(EstiloGestion.fuente(java.awt.Font.PLAIN, 13));
        itemUsuario.setForeground(EstiloGestion.TITULO);
        menuUsuario.add(itemUsuario);

        JMenuItem salir = new JMenuItem("Cerrar sesión", icono("salir"));
        salir.setFont(itemUsuario.getFont());
        salir.setForeground(EstiloGestion.TITULO);
        salir.addActionListener(e -> cerrarSesion());
        menuUsuario.add(salir);
    }

    private Icon icono(String nombre) {
        return new ImageIcon(getClass().getResource("/images/dashboard/" + nombre + ".png"));
    }

    private void configurarEventos() {
        opciones.forEach((ruta, boton) ->
                boton.addActionListener(e -> Navegacion.irA(ruta)));
        cmbPrecio.addActionListener(this::cambiarPrecio);
        btnPerfil.addActionListener(e -> {
            if (menuUsuario.isVisible()) {
                menuUsuario.setVisible(false);
                return;
            }
            Dimension medida = menuUsuario.getPreferredSize();
            menuUsuario.show(btnPerfil, btnPerfil.getWidth() - Math.max(176, medida.width),
                    btnPerfil.getHeight() + 15);
        });
    }

    private void cambiarPrecio(ActionEvent evento) {
        if (!actualizandoPrecio && cmbPrecio.getSelectedItem() instanceof Integer precio) {
            Sesion.setPrecioArroba(precio);
        }
    }

    private void actualizarPrecio() {
        actualizandoPrecio = true;
        int precio = (int) Sesion.getPrecioArroba();
        DefaultComboBoxModel<Integer> modelo = (DefaultComboBoxModel<Integer>) cmbPrecio.getModel();
        if (modelo.getIndexOf(precio) < 0) modelo.addElement(precio);
        cmbPrecio.setSelectedItem(precio);
        actualizandoPrecio = false;
    }

    private void actualizarUsuario() {
        String nombres = Sesion.getCampoUsuario("nombres").strip();
        String apellidos = Sesion.getCampoUsuario("apellidos").strip();
        String nombreCompleto = (nombres + " " + apellidos).strip();
        btnPerfil.setText(iniciales(nombres));
        itemUsuario.setText(nombreCompleto.isBlank() ? "Usuario" : nombreCompleto);
        itemUsuario.setPreferredSize(new Dimension(
                Math.max(160, itemUsuario.getPreferredSize().width), 30));
        btnFincas.setVisible(Sesion.esPropietario());
    }

    private String iniciales(String nombres) {
        if (nombres.isBlank()) return "U";
        String[] palabras = nombres.split("\\s+");
        String letras = palabras[0].substring(0, 1);
        if (palabras.length > 1) letras += palabras[1].substring(0, 1);
        return letras.toUpperCase(Locale.ROOT);
    }

    private void actualizarFinca() {
        String nombre = Sesion.getNombreFinca();
        lblFinca.setText(nombre == null || nombre.isBlank()
                ? "Selecciona una finca" : "FINCA " + nombre);
    }

    public void mostrarModulo(JPanel panel, Ruta ruta) {
        actualizarUsuario();
        actualizarFinca();
        opciones.forEach((opcion, boton) ->
                boton.setBackground(opcion == ruta ? VERDE_ACTIVO : VERDE));
        pnlContenido.setBorder(ruta == Ruta.INICIO
                ? BorderFactory.createEmptyBorder(16, 16, 16, 16)
                : null);
        pnlContenido.removeAll();
        pnlContenido.add(panel, BorderLayout.CENTER);
        pnlContenido.revalidate();
        pnlContenido.repaint();
    }

    private void cerrarSesion() {
        menuUsuario.setVisible(false);
        Sesion.cerrarSesion();
        Navegacion.irA(Ruta.LOGIN);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        Sesion.escucharNombreFinca(cambioFinca);
        Sesion.escucharPrecioArroba(cambioPrecio);
        actualizarFinca();
        actualizarPrecio();
    }

    @Override
    public void removeNotify() {
        menuUsuario.setVisible(false);
        Sesion.dejarDeEscucharNombreFinca(cambioFinca);
        Sesion.dejarDeEscucharPrecioArroba(cambioPrecio);
        super.removeNotify();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        btnInicio = new javax.swing.JButton();
        btnGestion = new javax.swing.JButton();
        btnProduccion = new javax.swing.JButton();
        btnHistorial = new javax.swing.JButton();
        btnFincas = new javax.swing.JButton();
        btnGraficos = new javax.swing.JButton();
        pnlSidebar = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblFinca = new javax.swing.JLabel();
        cmbPrecio = new javax.swing.JComboBox<>();
        lblPrecio = new javax.swing.JLabel();
        btnPerfil = new javax.swing.JButton();
        pnlUsuario = new javax.swing.JPanel();
        pnlNavbar = new javax.swing.JPanel();
        pnlContenido = new javax.swing.JPanel();
        lblCopyright = new javax.swing.JLabel();
        lblColombia = new javax.swing.JLabel();
        pnlFooter = new javax.swing.JPanel();
        pnlPrincipal = new javax.swing.JPanel();

        setBackground(new java.awt.Color(229, 231, 235));
        btnInicio.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnInicio.setBackground(new java.awt.Color(26, 77, 46));
        btnInicio.setForeground(new java.awt.Color(244, 227, 192));
        btnInicio.setText("Inicio");
        btnInicio.setFocusPainted(false);
        btnInicio.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/dashboard/inicio.png")));
        btnInicio.setIconTextGap(4);
        btnInicio.setHorizontalAlignment(2);
        btnInicio.setIconTextGap(18);
        btnInicio.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 10));
        btnInicio.setBorderPainted(false);
        btnGestion.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnGestion.setBackground(new java.awt.Color(26, 77, 46));
        btnGestion.setForeground(new java.awt.Color(244, 227, 192));
        btnGestion.setText("Gestión diaria");
        btnGestion.setFocusPainted(false);
        btnGestion.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/dashboard/gestion.png")));
        btnGestion.setIconTextGap(4);
        btnGestion.setHorizontalAlignment(2);
        btnGestion.setIconTextGap(18);
        btnGestion.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 10));
        btnGestion.setBorderPainted(false);
        btnProduccion.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnProduccion.setBackground(new java.awt.Color(26, 77, 46));
        btnProduccion.setForeground(new java.awt.Color(244, 227, 192));
        btnProduccion.setText("Producción de café");
        btnProduccion.setFocusPainted(false);
        btnProduccion.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/dashboard/produccion.png")));
        btnProduccion.setIconTextGap(4);
        btnProduccion.setHorizontalAlignment(2);
        btnProduccion.setIconTextGap(18);
        btnProduccion.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 10));
        btnProduccion.setBorderPainted(false);
        btnHistorial.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnHistorial.setBackground(new java.awt.Color(26, 77, 46));
        btnHistorial.setForeground(new java.awt.Color(244, 227, 192));
        btnHistorial.setText("Historial de Pagos");
        btnHistorial.setFocusPainted(false);
        btnHistorial.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/dashboard/pagos.png")));
        btnHistorial.setIconTextGap(4);
        btnHistorial.setHorizontalAlignment(2);
        btnHistorial.setIconTextGap(18);
        btnHistorial.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 10));
        btnHistorial.setBorderPainted(false);
        btnFincas.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnFincas.setBackground(new java.awt.Color(26, 77, 46));
        btnFincas.setForeground(new java.awt.Color(244, 227, 192));
        btnFincas.setText("Mis Fincas");
        btnFincas.setFocusPainted(false);
        btnFincas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/dashboard/fincas.png")));
        btnFincas.setIconTextGap(4);
        btnFincas.setHorizontalAlignment(2);
        btnFincas.setIconTextGap(18);
        btnFincas.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 10));
        btnFincas.setBorderPainted(false);
        btnGraficos.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnGraficos.setBackground(new java.awt.Color(26, 77, 46));
        btnGraficos.setForeground(new java.awt.Color(244, 227, 192));
        btnGraficos.setText("Gráficos / Estadísticas");
        btnGraficos.setFocusPainted(false);
        btnGraficos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/dashboard/graficos.png")));
        btnGraficos.setIconTextGap(4);
        btnGraficos.setHorizontalAlignment(2);
        btnGraficos.setIconTextGap(18);
        btnGraficos.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 10));
        btnGraficos.setBorderPainted(false);
        pnlSidebar.setBackground(new java.awt.Color(26, 77, 46));
        pnlSidebar.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 0, 8));
        pnlSidebar.setPreferredSize(new java.awt.Dimension(240, 720));
        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/dashboard/logo.png")));
        lblLogo.setHorizontalAlignment(0);
        lblFinca.setFont(new java.awt.Font("Segoe UI", 1, 18));
        lblFinca.setForeground(new java.awt.Color(27, 27, 27));
        lblFinca.setText("FINCA NAPOLES");
        lblFinca.setHorizontalAlignment(0);
        lblFinca.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/dashboard/pin.png")));
        lblFinca.setIconTextGap(3);
        cmbPrecio.setFont(new java.awt.Font("Segoe UI", 1, 18));
        cmbPrecio.setBackground(new java.awt.Color(255, 255, 255));
        cmbPrecio.setForeground(new java.awt.Color(27, 27, 27));
        cmbPrecio.setPreferredSize(new java.awt.Dimension(152, 30));
        cmbPrecio.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        lblPrecio.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblPrecio.setForeground(new java.awt.Color(27, 27, 27));
        lblPrecio.setText("Precio arroba");
        lblPrecio.setHorizontalAlignment(0);
        btnPerfil.setFont(new java.awt.Font("Segoe UI", 0, 18));
        btnPerfil.setBackground(new java.awt.Color(255, 255, 255));
        btnPerfil.setForeground(new java.awt.Color(255, 255, 255));
        btnPerfil.setText("P");
        btnPerfil.setFocusPainted(false);
        btnPerfil.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/dashboard/avatar.png")));
        btnPerfil.setIconTextGap(4);
        btnPerfil.setHorizontalTextPosition(0);
        btnPerfil.setVerticalTextPosition(0);
        btnPerfil.setIconTextGap(0);
        btnPerfil.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        btnPerfil.setBorderPainted(false);
        btnPerfil.setContentAreaFilled(false);
        btnPerfil.setOpaque(false);
        pnlUsuario.setBackground(new java.awt.Color(255, 255, 255));
        pnlNavbar.setBackground(new java.awt.Color(255, 255, 255));
        pnlNavbar.setBorder(javax.swing.BorderFactory.createEmptyBorder(7, 10, 7, 10));
        pnlContenido.setBackground(new java.awt.Color(229, 231, 235));
        pnlContenido.setPreferredSize(new java.awt.Dimension(1000, 500));
        lblCopyright.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblCopyright.setForeground(new java.awt.Color(27, 27, 27));
        lblCopyright.setText("COPYRIGHT © 2026 GESTCAFÉ");
        lblCopyright.setHorizontalAlignment(0);
        lblColombia.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblColombia.setForeground(new java.awt.Color(94, 94, 94));
        lblColombia.setText("<html>Hecho con <font color='#e53935'>&#9829;</font> en Colombia</html>");
        lblColombia.setHorizontalAlignment(0);
        pnlFooter.setBackground(new java.awt.Color(229, 231, 235));
        pnlFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 16, 8));
        pnlPrincipal.setBackground(new java.awt.Color(229, 231, 235));
        javax.swing.GroupLayout pnlSidebarLayout = new javax.swing.GroupLayout(pnlSidebar);
        pnlSidebar.setLayout(pnlSidebarLayout);
        pnlSidebarLayout.setHorizontalGroup(
            pnlSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(btnInicio, 224, 224, Short.MAX_VALUE).addComponent(btnGestion, 224, 224, Short.MAX_VALUE).addComponent(btnProduccion, 224, 224, Short.MAX_VALUE).addComponent(btnHistorial, 224, 224, Short.MAX_VALUE).addComponent(btnFincas, 224, 224, Short.MAX_VALUE).addComponent(btnGraficos, 224, 224, Short.MAX_VALUE)
        );
        pnlSidebarLayout.setVerticalGroup(
            pnlSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(pnlSidebarLayout.createSequentialGroup().addComponent(btnInicio, 60, 60, 60).addComponent(btnGestion, 60, 60, 60).addComponent(btnProduccion, 60, 60, 60).addComponent(btnHistorial, 60, 60, 60).addComponent(btnFincas, 60, 60, 60).addComponent(btnGraficos, 60, 60, 60).addGap(0, 0, Short.MAX_VALUE))
        );
        javax.swing.GroupLayout pnlUsuarioLayout = new javax.swing.GroupLayout(pnlUsuario);
        pnlUsuario.setLayout(pnlUsuarioLayout);
        pnlUsuarioLayout.setHorizontalGroup(
            pnlUsuarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(pnlUsuarioLayout.createSequentialGroup().addGroup(pnlUsuarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(cmbPrecio, 152, 152, 152).addComponent(lblPrecio, 152, 152, 152)).addGap(14, 14, 14).addComponent(btnPerfil, 48, 48, 48))
        );
        pnlUsuarioLayout.setVerticalGroup(
            pnlUsuarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(pnlUsuarioLayout.createSequentialGroup().addGap(8, 8, 8).addGroup(pnlUsuarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER).addGroup(pnlUsuarioLayout.createSequentialGroup().addComponent(cmbPrecio, 30, 30, 30).addComponent(lblPrecio, 18, 18, 18)).addComponent(btnPerfil, 48, 48, 48)).addGap(8, 8, 8))
        );
        javax.swing.GroupLayout pnlNavbarLayout = new javax.swing.GroupLayout(pnlNavbar);
        pnlNavbar.setLayout(pnlNavbarLayout);
        pnlNavbarLayout.setHorizontalGroup(
            pnlNavbarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(pnlNavbarLayout.createSequentialGroup().addComponent(lblLogo, 64, 64, 64).addGap(8, 8, Short.MAX_VALUE).addComponent(lblFinca, 0, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(8, 8, Short.MAX_VALUE).addComponent(pnlUsuario, 214, 214, 214))
        );
        pnlNavbarLayout.setVerticalGroup(
            pnlNavbarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(pnlNavbarLayout.createSequentialGroup().addGroup(pnlNavbarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER).addComponent(lblLogo, 64, 64, 64).addComponent(lblFinca, 64, 64, 64).addComponent(pnlUsuario, 64, 64, 64)))
        );
        pnlContenido.setLayout(new java.awt.BorderLayout());
        javax.swing.GroupLayout pnlFooterLayout = new javax.swing.GroupLayout(pnlFooter);
        pnlFooter.setLayout(pnlFooterLayout);
        pnlFooterLayout.setHorizontalGroup(
            pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblCopyright, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addComponent(lblColombia, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlFooterLayout.setVerticalGroup(
            pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(pnlFooterLayout.createSequentialGroup().addComponent(lblCopyright, 18, 18, 18).addComponent(lblColombia, 18, 18, 18))
        );
        javax.swing.GroupLayout pnlPrincipalLayout = new javax.swing.GroupLayout(pnlPrincipal);
        pnlPrincipal.setLayout(pnlPrincipalLayout);
        pnlPrincipalLayout.setHorizontalGroup(
            pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(pnlNavbar, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addComponent(pnlContenido, 0, 1000, Short.MAX_VALUE).addComponent(pnlFooter, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlPrincipalLayout.setVerticalGroup(
            pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(pnlPrincipalLayout.createSequentialGroup().addComponent(pnlNavbar, 78, 78, 78).addComponent(pnlContenido, 0, 500, Short.MAX_VALUE).addComponent(pnlFooter, 60, 60, 60))
        );
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addComponent(pnlSidebar, 240, 240, 240).addComponent(pnlPrincipal, 0, 1126, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(pnlSidebar, 0, 613, Short.MAX_VALUE).addComponent(pnlPrincipal, 0, 613, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnInicio;
    private javax.swing.JButton btnGestion;
    private javax.swing.JButton btnProduccion;
    private javax.swing.JButton btnHistorial;
    private javax.swing.JButton btnFincas;
    private javax.swing.JButton btnGraficos;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblFinca;
    private javax.swing.JComboBox<Integer> cmbPrecio;
    private javax.swing.JLabel lblPrecio;
    private javax.swing.JButton btnPerfil;
    private javax.swing.JPanel pnlUsuario;
    private javax.swing.JPanel pnlNavbar;
    private javax.swing.JPanel pnlContenido;
    private javax.swing.JLabel lblCopyright;
    private javax.swing.JLabel lblColombia;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlPrincipal;
    // End of variables declaration//GEN-END:variables
}
