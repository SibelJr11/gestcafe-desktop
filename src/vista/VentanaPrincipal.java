
package vista;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.JPanel;
import navegacion.Navegacion;
import navegacion.Ruta;


public class VentanaPrincipal extends javax.swing.JFrame {

    private Dashboard dashboard;
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaPrincipal.class.getName());

    
public VentanaPrincipal() {
    initComponents();
    Navegacion.inicializar(this);
    setIconImage(new javax.swing.ImageIcon(
        getClass().getResource("/images/LOGO_GESTCAFE.jpg")
         ).getImage());

    setTitle("GestCafe");
    lblFondo.setLayout(new java.awt.GridBagLayout());

   PanelLogin panel = new PanelLogin();
   

    lblFondo.add(panel);

    javax.swing.ImageIcon imagen =
        (javax.swing.ImageIcon) lblFondo.getIcon();

    lblFondo.addComponentListener(
        new java.awt.event.ComponentAdapter() {

            @Override
            public void componentResized(
                    java.awt.event.ComponentEvent e) {

                int ancho = lblFondo.getWidth();
                int alto = lblFondo.getHeight();

                if (imagen != null && ancho > 0 && alto > 0) {
                    lblFondo.setIcon(
                        new javax.swing.ImageIcon(
                            imagen.getImage().getScaledInstance(
                                ancho, alto,
                                java.awt.Image.SCALE_SMOOTH
                            )
                        )
                    );
                }
            }
        }
    );

    setExtendedState(MAXIMIZED_BOTH);
}


public void mostrarPanel(JPanel panel, boolean conFondo) {

    dashboard = null;

    if (conFondo) {
        lblFondo.removeAll();
        lblFondo.add(panel);
        setContentPane(lblFondo);
    } else {
        setContentPane(panel);
    }

    revalidate();
    repaint();
}
    public void mostrarModulo(JPanel panel, Ruta ruta) {
        if (dashboard == null) {
            dashboard = new Dashboard();
            dashboard.mostrarModulo(panel, ruta);
            setContentPane(dashboard);
        } else {
            dashboard.mostrarModulo(panel, ruta);
        }
        revalidate();
        repaint();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblFondo = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblFondo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/fondo.jpg"))); // NOI18N
        getContentPane().add(lblFondo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

public static void main(String args[]) {

    FlatLightLaf.setup();

    UIManager.put("defaultFont",
            new Font("Segoe UI", Font.PLAIN, 14));

    // Esquinas redondeadas
    UIManager.put("Button.arc", 16);
    UIManager.put("Component.arc", 16);
    UIManager.put("TextComponent.arc", 16);

    // Bordes
    UIManager.put("Component.focusWidth", 0);
UIManager.put("Component.innerFocusWidth", 0);

UIManager.put("Component.focusedBorderColor",
        new Color(209, 213, 219));

    // Campos de texto
    UIManager.put("TextField.background",
            new Color(249, 250, 251));

    UIManager.put("PasswordField.background",
            new Color(249, 250, 251));

    UIManager.put("TextField.margin",
            new Insets(0, 12, 0, 12));

    UIManager.put("PasswordField.margin",
            new Insets(0, 12, 0, 12));

    UIManager.put("TextField.placeholderForeground",
            new Color(156, 163, 175));

    // Botones
    UIManager.put("Button.background",
            new Color(26, 77, 46));

    UIManager.put("Button.foreground",
            new Color(244, 227, 192));

    UIManager.put("Button.hoverBackground",
            new Color(26, 77, 46));

    UIManager.put("Button.pressedBackground",
            new Color(20, 60, 36));

    java.awt.EventQueue.invokeLater(() -> {
        new VentanaPrincipal().setVisible(true);
    });
}

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblFondo;
    // End of variables declaration//GEN-END:variables
}
