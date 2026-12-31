package componentes;

import java.awt.Cursor;
import java.awt.Dimension;
import javax.swing.ImageIcon;
import javax.swing.JPasswordField;
import javax.swing.JToggleButton;

/** Botón de mostrar y ocultar la contraseña para los campos de GestCafe. */
public final class VisibilidadPassword {

    private VisibilidadPassword() {
    }

    public static void instalar(JPasswordField campo) {
        char ecoOriginal = campo.getEchoChar();
        // Solo este campo usa el botón personalizado, sin el ojo nativo.
        campo.putClientProperty("FlatLaf.style", "showRevealButton: false");

        JToggleButton btnVerPassword = new JToggleButton(
                new ImageIcon(VisibilidadPassword.class.getResource("/images/login/ojo.png")));
        btnVerPassword.setSelectedIcon(
                new ImageIcon(VisibilidadPassword.class.getResource("/images/login/ojo-tachado.png")));
        btnVerPassword.setRolloverIcon(
                new ImageIcon(VisibilidadPassword.class.getResource("/images/login/ojo-hover.png")));
        btnVerPassword.setRolloverSelectedIcon(
                new ImageIcon(VisibilidadPassword.class.getResource("/images/login/ojo-tachado-hover.png")));
        btnVerPassword.setPreferredSize(new Dimension(42, 28));
        btnVerPassword.setContentAreaFilled(false);
        btnVerPassword.setBorderPainted(false);
        btnVerPassword.setOpaque(false);
        btnVerPassword.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnVerPassword.setToolTipText("Mostrar contraseña");
        btnVerPassword.getAccessibleContext().setAccessibleName("Mostrar contraseña");

        btnVerPassword.addActionListener(e -> {
            boolean visible = btnVerPassword.isSelected();
            campo.setEchoChar(visible ? (char) 0 : ecoOriginal);
            String accion = visible ? "Ocultar contraseña" : "Mostrar contraseña";
            btnVerPassword.setToolTipText(accion);
            btnVerPassword.getAccessibleContext().setAccessibleName(accion);
            campo.requestFocusInWindow();
        });

        campo.putClientProperty("JTextField.trailingComponent", btnVerPassword);
    }
}
