package componentes;

import static componentes.EstiloGestion.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;

/** Entrada ISO editable, con un calendario emergente sin dependencias adicionales. */
public final class CampoFecha extends JPanel {
    private final JTextField entrada = campo("AAAA-MM-DD");
    private final JPopupMenu calendario = new JPopupMenu();
    private YearMonth mes;

    public CampoFecha() {
        super(new BorderLayout(6, 0));
        setOpaque(false);
        add(entrada, BorderLayout.CENTER);
        JButton abrir = boton("Fecha", null, 64, 38);
        abrir.setToolTipText("Seleccionar fecha del calendario");
        add(abrir, BorderLayout.EAST);
        setPreferredSize(new Dimension(328, 38));
        abrir.addActionListener(e -> {
            try { mes = YearMonth.from(LocalDate.parse(getText())); }
            catch (RuntimeException ex) { mes = YearMonth.now(); }
            dibujar();
            calendario.show(this, 0, getHeight());
        });
    }

    public String getText() { return entrada.getText().strip(); }

    private void dibujar() {
        calendario.removeAll();
        JPanel contenido = new JPanel(new BorderLayout(4, 8));
        contenido.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        contenido.setBackground(Color.WHITE);
        JPanel cabecera = transparente(new BorderLayout(4, 0));
        JLabel titulo = etiqueta(mes.format(DateTimeFormatter.ofPattern("MMMM uuuu",
                Locale.forLanguageTag("es-CO"))), Font.BOLD, 14);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        JButton anterior = boton("", "ChevronLeft", 30, 30);
        JButton siguiente = boton("", "ChevronRight", 30, 30);
        anterior.getAccessibleContext().setAccessibleName("Mes anterior");
        siguiente.getAccessibleContext().setAccessibleName("Mes siguiente");
        anterior.addActionListener(e -> { mes = mes.minusMonths(1); dibujar(); });
        siguiente.addActionListener(e -> { mes = mes.plusMonths(1); dibujar(); });
        cabecera.add(anterior, BorderLayout.WEST);
        cabecera.add(titulo, BorderLayout.CENTER);
        cabecera.add(siguiente, BorderLayout.EAST);
        contenido.add(cabecera, BorderLayout.NORTH);

        JPanel dias = transparente(new GridLayout(7, 7, 3, 3));
        for (String nombre : new String[]{"Lu", "Ma", "Mi", "Ju", "Vi", "Sá", "Do"}) {
            JLabel etiqueta = etiqueta(nombre, Font.BOLD, 12);
            etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
            dias.add(etiqueta);
        }
        int inicial = mes.atDay(1).getDayOfWeek().getValue() - 1;
        for (int i = 0; i < 42; i++) {
            int dia = i - inicial + 1;
            if (dia < 1 || dia > mes.lengthOfMonth()) {
                dias.add(new JLabel(""));
            } else {
                LocalDate fecha = mes.atDay(dia);
                JButton boton = new JButton(Integer.toString(dia));
                boton.setFont(fuente(Font.PLAIN, 13));
                boton.setForeground(TEXTO);
                boton.setBackground(fecha.toString().equals(getText()) ? new Color(220, 252, 231) : CAMPO);
                boton.setPreferredSize(new Dimension(32, 30));
                boton.setMargin(new Insets(0, 0, 0, 0));
                boton.addActionListener(e -> {
                    entrada.setText(fecha.toString());
                    calendario.setVisible(false);
                });
                dias.add(boton);
            }
        }
        contenido.add(dias, BorderLayout.CENTER);
        calendario.add(contenido);
        calendario.pack();
        calendario.revalidate();
        calendario.repaint();
    }
}
