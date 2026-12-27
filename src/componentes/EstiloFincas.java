package componentes;

import java.awt.Cursor;
import java.awt.Insets;
import java.util.Locale;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.JButton;
import javax.swing.JTextField;

/** Ajustes locales de FlatLaf; no modifica el tema global de GestCafe. */
public final class EstiloFincas {
    private EstiloFincas() {}

    public static void campo(JTextField campo, String placeholder) {
        campo.putClientProperty("FlatLaf.style", "arc: 16; focusWidth: 0; innerFocusWidth: 0; "
                + "borderColor: #d1d5db; focusedBorderColor: #d1d5db");
        campo.putClientProperty("JTextField.placeholderText", placeholder);
    }

    public static void mayusculas(JTextField campo) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String texto, AttributeSet attrs)
                    throws BadLocationException {
                super.insertString(fb, offset, texto == null ? null : texto.toUpperCase(Locale.ROOT), attrs);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String texto, AttributeSet attrs)
                    throws BadLocationException {
                super.replace(fb, offset, length, texto == null ? null : texto.toUpperCase(Locale.ROOT), attrs);
            }
        });
    }

    public static void boton(JButton boton) {
        boton.putClientProperty("FlatLaf.style", "arc: 16; focusWidth: 0; innerFocusWidth: 0; "
                + "borderWidth: 0; default.borderWidth: 0; default.background: #1a4d2e; "
                + "default.foreground: #f4e3c0; default.hoverBackground: #1a4d2e; "
                + "default.pressedBackground: #143c24");
        boton.setMargin(new Insets(0, 4, 0, 4));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void flecha(JButton boton) {
        boton.putClientProperty("FlatLaf.style", "arc: 32; borderWidth: 0; focusWidth: 0; "
                + "innerFocusWidth: 0; hoverBackground: #dcfce7; pressedBackground: #bbf7d0");
        boton.setMargin(new Insets(0, 0, 0, 0));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.getAccessibleContext().setAccessibleName("Gestionar finca");
    }
}
