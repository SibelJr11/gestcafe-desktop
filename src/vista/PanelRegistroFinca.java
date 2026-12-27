package vista;

import api.ApiFincas;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.net.http.HttpResponse;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import navegacion.Navegacion;
import navegacion.Ruta;
import sesion.Sesion;

public class PanelRegistroFinca extends javax.swing.JPanel {

    public PanelRegistroFinca() {
        initComponents();
        setOpaque(false);
        setBorder(null);
        
        txtNombre.putClientProperty("JTextField.placeholderText", "Nombre");

        txtUbicacion.putClientProperty("JTextField.placeholderText", "Ubicación");

        txtCultivo.putClientProperty("JTextField.placeholderText", "Cultivo");

        txtHectareas.putClientProperty("JTextField.placeholderText", "Tamaño");

        btnRegistrar.setBorderPainted(false);
    }
    
    
    
    
    @Override
    protected void paintComponent(Graphics g) {

       super.paintComponent(g);

       Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
              RenderingHints.KEY_ANTIALIASING,
              RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Color.WHITE);

        g2.fillRoundRect(
            0, 0,
            getWidth(), getHeight(),
            32, 32);

        g2.dispose();
     }

    private VentanaPrincipal ventana() {
        return (VentanaPrincipal) javax.swing.SwingUtilities
                .getWindowAncestor(this);
    }

    // Mostrar mensajes de error
    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Advertencia",
                JOptionPane.WARNING_MESSAGE);
    }

    // Validar campos de texto
    private boolean validarTexto(String valor, String mensaje) {

        if (valor.isEmpty()) {
            mostrarError(mensaje);
            return false;
        }

        if (!valor.matches("[a-zA-ZñÑáéíóúÁÉÍÓÚüÜ\\s]+")) {
            mostrarError("Solo se permiten letras y espacios");
            return false;
        }

        if (valor.length() < 2) {
            mostrarError("Debe tener al menos 2 caracteres *");
            return false;
        }

        return true;
    }

    // Validar formulario
    private boolean validarCampos() {

        if (!validarTexto(txtNombre.getText().trim(),
                "El nombre es obligatorio *")) {
            return false;
        }

        if (!validarTexto(txtUbicacion.getText().trim(),
                "La ubicación es obligatoria *")) {
            return false;
        }

        if (!validarTexto(txtCultivo.getText().trim(),
                "El tipo de cultivo es obligatorio *")) {
            return false;
        }

        String hectareas = txtHectareas.getText().trim();

        if (hectareas.isEmpty()) {
            mostrarError("El número de hectáreas es obligatorio *");
            return false;
        }

        if (!hectareas.matches("[0-9]+")) {
            mostrarError("Debe contener solo números *");
            return false;
        }

        return true;
    }

    // Obtener datos de la finca
    private JsonObject obtenerDatosFinca() {

        JsonObject finca = new JsonObject();

        finca.addProperty("nombre",txtNombre.getText().trim().toUpperCase());

        finca.addProperty("ubicacion",txtUbicacion.getText().trim().toUpperCase());

        finca.addProperty("cultivo",txtCultivo.getText().trim().toUpperCase());

        finca.addProperty("hectareas",txtHectareas.getText().trim());

        finca.addProperty("id_propietario",Sesion.getPropietario());

        return finca;
    }

    // Verificar respuesta del backend
    private boolean respuestaExitosa(HttpResponse<String> response) {

        return response.statusCode() == 200 || response.statusCode() == 201;
    }

    // Limpiar formulario
    private void limpiarCampos() {

        txtNombre.setText("");
        txtUbicacion.setText("");
        txtCultivo.setText("");
        txtHectareas.setText("");
        txtNombre.requestFocusInWindow();
    }

    // Procesar respuesta del registro
    private void procesarRespuesta(HttpResponse<String> response) {

        if (respuestaExitosa(response)) {

            JsonObject resultado = JsonParser
                    .parseString(response.body())
                    .getAsJsonObject();

            String mensaje = resultado.has("message")
                    ? resultado.get("message").getAsString()
                    : "Finca registrada correctamente";

            int opcion = JOptionPane.showConfirmDialog(
                    this,
                    mensaje + "\n¿Deseas agregar otra finca?",
                    "Registro exitoso",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE);

            limpiarCampos();

            if (opcion == JOptionPane.NO_OPTION) {

                Sesion.setPropietario(null);
                Navegacion.irA(Ruta.LOGIN);
            }

        } else {

            mostrarError(response.body());
        }
    }

    // Registrar finca
    private void registrarFinca() {

        if (!validarCampos()) {
            return;
        }

        if (Sesion.getPropietario() == null
                || Sesion.getPropietario().isBlank()) {

            mostrarError("No se encontró el propietario");
            return;
        }

        JsonObject finca = obtenerDatosFinca();

        btnRegistrar.setEnabled(false);

        new SwingWorker<HttpResponse<String>, Void>() {

            @Override
            protected HttpResponse<String> doInBackground()
                    throws Exception {

                return ApiFincas.registrarFinca(finca.toString());
            }

            @Override
            protected void done() {

                try {

                    procesarRespuesta(get());

                } catch (Exception e) {

                    mostrarError("Hubo un error al intentar registrar la finca.");

                } finally {

                    btnRegistrar.setEnabled(true);
                }
            }

        }.execute();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        txtUsuario = new javax.swing.JLabel();
        txtTitulo = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtUbicacion = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtCultivo = new javax.swing.JTextField();
        btnRegistrar = new javax.swing.JButton();
        txtHectareas = new javax.swing.JTextField();

        setBackground(new java.awt.Color(255, 255, 255));
        setPreferredSize(new java.awt.Dimension(512, 520));

        txtUsuario.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtUsuario.setText("Ingrese el nombre de la finca");

        txtTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        txtTitulo.setText("Registrar finca");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("¿Dónde está ubicada la finca?");

        txtNombre.setBackground(new java.awt.Color(249, 250, 251));
        txtNombre.setFont(txtNombre.getFont().deriveFont(txtNombre.getFont().getSize()+4f));
        txtNombre.addActionListener(this::txtNombreActionPerformed);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setText("¿Cuál es el cultivo principal?");

        txtUbicacion.setBackground(new java.awt.Color(249, 250, 251));
        txtUbicacion.setFont(txtUbicacion.getFont().deriveFont(txtUbicacion.getFont().getSize()+4f));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel6.setText("¿Cuántas hectáreas son?");

        txtCultivo.setBackground(new java.awt.Color(249, 250, 251));
        txtCultivo.setFont(txtCultivo.getFont().deriveFont(txtCultivo.getFont().getSize()+4f));

        btnRegistrar.setBackground(new java.awt.Color(26, 77, 46));
        btnRegistrar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnRegistrar.setForeground(new java.awt.Color(244, 227, 192));
        btnRegistrar.setText("Registrar");
        btnRegistrar.addActionListener(this::btnRegistrarActionPerformed);

        txtHectareas.setBackground(new java.awt.Color(249, 250, 251));
        txtHectareas.setFont(txtHectareas.getFont().deriveFont(txtHectareas.getFont().getSize()+4f));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(txtTitulo)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(txtUbicacion, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(txtNombre, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 428, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel2)
                            .addComponent(txtUsuario)
                            .addComponent(jLabel4)
                            .addComponent(jLabel6)
                            .addComponent(txtCultivo, javax.swing.GroupLayout.PREFERRED_SIZE, 427, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtHectareas, javax.swing.GroupLayout.PREFERRED_SIZE, 427, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 427, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(44, 44, 44))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(txtTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(txtUsuario)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtUbicacion, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(txtCultivo, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtHectareas, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(48, 48, 48))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
       registrarFinca();
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void txtNombreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JTextField txtCultivo;
    private javax.swing.JTextField txtHectareas;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JLabel txtTitulo;
    private javax.swing.JTextField txtUbicacion;
    private javax.swing.JLabel txtUsuario;
    // End of variables declaration//GEN-END:variables
}
