package vista;

import api.SuscripcionesApi;
import api.UsuariosApi;
import componentes.VisibilidadPassword;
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

public class PanelRegistroUsuario extends javax.swing.JPanel {

    public PanelRegistroUsuario() {
        initComponents();
        
        setOpaque(false);
        setBorder(null);
        
        txtNoIdentificacion.putClientProperty("JTextField.placeholderText", "No. Identificación");
        
        txtNombres.putClientProperty("JTextField.placeholderText", "Nombres");

        txtApellidos.putClientProperty("JTextField.placeholderText", "Apellidos");

        txtCelular.putClientProperty("JTextField.placeholderText", "Celular");

        txtCorreo.putClientProperty("JTextField.placeholderText", "Ingrese su correo electrónico");

        txtPassword.putClientProperty("JTextField.placeholderText", "Contraseña");

        VisibilidadPassword.instalar(txtPassword);

        txtPassword.setText("");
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
    
    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
           this,
           mensaje,
           "Validación",
          JOptionPane.WARNING_MESSAGE
         );
    }
    
    private boolean validarCampos() {

      String identificacion = txtNoIdentificacion.getText().trim();
      String nombres = txtNombres.getText().trim();
      String apellidos = txtApellidos.getText().trim();
      String celular = txtCelular.getText().trim();
      String correo = txtCorreo.getText().trim();
      String password = new String(txtPassword.getPassword());

      String patronLetras = "[a-zA-ZñÑáéíóúÁÉÍÓÚüÜ\\s]+";

      if (cmbRol.getSelectedIndex() == -1) {
        mostrarError("El tipo de rol es obligatorio *");
        return false;
      }

      if (cmbTipoDocumento.getSelectedIndex() == -1) {
         mostrarError("El tipo de documento es obligatorio *");
         return false;
      }

      if (identificacion.isEmpty()) {
         mostrarError("El número de identificación es obligatorio *");
         return false;
       }

      if (!identificacion.matches("[0-9]+")) {
         mostrarError("Debe contener solo números *");
         return false;
      }

      if (nombres.isEmpty()) {
         mostrarError("Los nombres son obligatorios *");
         return false;
      }

      if (!nombres.matches(patronLetras)) {
         mostrarError("Solo se permiten letras y espacios");
         return false;
      }

      if (nombres.length() < 2) {
         mostrarError("Debe tener al menos 2 caracteres *");
         return false;
      }

      if (apellidos.isEmpty()) {
        mostrarError("Los apellidos son obligatorios *");
        return false;
      }

      if (!apellidos.matches(patronLetras)) {
        mostrarError("Solo se permiten letras y espacios");
        return false;
      }

      if (apellidos.length() < 2) {
        mostrarError("Debe tener al menos 2 caracteres *");
        return false;
      }

      if (celular.isEmpty()) {
         mostrarError("El número celular es obligatorio *");
        return false;
     }

     if (!celular.matches("[0-9]+")) {
        mostrarError("Debe contener solo números *");
        return false;
     }

      if (celular.length() < 10) {
        mostrarError("Debe tener al menos 10 dígitos *");
        return false;
      }

     if (celular.length() > 10) {
        mostrarError("Debe tener máximo 10 dígitos *");
        return false;
      }

     if (!correo.isEmpty() &&
            !correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
        mostrarError("Debe ser un correo válido *");
        return false;
      }

      if (password.isEmpty()) {
        mostrarError("La contraseña es obligatoria *");
        return false;
      }

      if (password.length() < 8) {
        mostrarError("La contraseña debe tener al menos 8 caracteres *");
        return false;
      }

    return true;
}


    private VentanaPrincipal ventana() {
        return (VentanaPrincipal) javax.swing.SwingUtilities
                .getWindowAncestor(this);
    }

    // Obtener los datos del formulario
    private JsonObject obtenerDatosUsuario() {

        JsonObject usuario = new JsonObject();

        String rol = cmbRol.getSelectedIndex() == 0
                ? "PROPIETARIO" : "ADMINISTRADOR";

        usuario.addProperty("rol", rol);
        usuario.addProperty("no_identificacion", txtNoIdentificacion.getText().trim());
        usuario.addProperty("tipo_documento", cmbTipoDocumento.getSelectedItem().toString());
        usuario.addProperty("nombres", txtNombres.getText().trim().toUpperCase());
        usuario.addProperty("apellidos", txtApellidos.getText().trim().toUpperCase());
        usuario.addProperty("celular", txtCelular.getText().trim());
        usuario.addProperty("correo", txtCorreo.getText().trim());
        usuario.addProperty("password", new String(txtPassword.getPassword()));

        return usuario;
    }

    // Comprobar si la respuesta fue exitosa
    private boolean respuestaExitosa(HttpResponse<String> response) {

        return response.statusCode() == 200 || response.statusCode() == 201;
    }

    // Registrar la suscripcion del propietario
    private void guardarSuscripcion(String idUsuario) {

        try {
            JsonObject suscripcion = new JsonObject();

            suscripcion.addProperty("id_usuario", idUsuario);

            HttpResponse<String> response =
                    SuscripcionesApi.registrarSuscripcion(
                            suscripcion.toString());

            if (respuestaExitosa(response)) {
                System.out.println("Suscripción registrada correctamente");
            } else {
                System.err.println(response.body());
            }

        } catch (Exception e) {
            System.err.println("Error al registrar suscripción: "
                    + e.getMessage());
        }
    }
    
    
    private boolean usuarioExiste(String idUsuario) throws Exception {

        HttpResponse<String> response = UsuariosApi.verificarUsuario(idUsuario);

        if (!respuestaExitosa(response) && response.statusCode() != 400) {
            throw new Exception("Error al verificar el usuario");
        }

         JsonObject resultado = JsonParser
             .parseString(response.body())
              .getAsJsonObject();

         if (!resultado.has("existe")
             || !resultado.get("existe").isJsonPrimitive()
             || !resultado.get("existe").getAsJsonPrimitive().isBoolean()) {
        throw new Exception("Respuesta de verificación inválida");
         }

         return resultado.get("existe").getAsBoolean();
    }
    
    
    // Realizar las peticiones al backend
    private HttpResponse<String> procesarRegistro(JsonObject usuario) throws Exception {

      String idUsuario = usuario.get("no_identificacion").getAsString();
      String rol = usuario.get("rol").getAsString();

      if (usuarioExiste(idUsuario)) {
         throw new Exception("El usuario ya esta registrado en el sistema *");
       }

       HttpResponse<String> response = UsuariosApi.registrarUsuario(usuario.toString());

       if (respuestaExitosa(response) && rol.equals("PROPIETARIO")) {
        guardarSuscripcion(idUsuario);
       }

       return response;
   }

    // Procesar la respuesta y navegar
    private void procesarRespuesta(HttpResponse<String> response,JsonObject usuario) {

        if (respuestaExitosa(response)) {

            JOptionPane.showMessageDialog(this,"Usuario registrado correctamente");

            if (usuario.get("rol").getAsString().equals("PROPIETARIO")) {
                
               Sesion.setPropietario(usuario.get("no_identificacion").getAsString());
                Navegacion.irA(Ruta.REGISTRO_FINCA);

            } else {
                Navegacion.irA(Ruta.LOGIN);
            }

        } else {
            JOptionPane.showMessageDialog(this, response.body());
        }
    }

    // Ejecutar el proceso de registro
    private void registrarUsuario() {
        
        if (!validarCampos()) {
           return;
        }
        JsonObject usuario = obtenerDatosUsuario();

        btnRegistrar.setEnabled(false);

        new SwingWorker<HttpResponse<String>, Void>() {

            @Override
            protected HttpResponse<String> doInBackground() throws Exception {

                return procesarRegistro(usuario);
            }

            @Override
            protected void done() {

                try {
                    procesarRespuesta(get(), usuario);

                }catch (Exception e) {

                   String mensaje = e.getCause() != null
                       ? e.getCause().getMessage()
                       : e.getMessage();

                   mostrarError(mensaje);
                }
                finally {

                    btnRegistrar.setEnabled(true);
                }
            }

        }.execute();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        txtTitulo = new javax.swing.JLabel();
        cmbRol = new javax.swing.JComboBox<>();
        cmbTipoDocumento = new javax.swing.JComboBox<>();
        txtNoIdentificacion = new javax.swing.JTextField();
        txtNombres = new javax.swing.JTextField();
        txtApellidos = new javax.swing.JTextField();
        txtCelular = new javax.swing.JTextField();
        txtCorreo = new javax.swing.JTextField();
        txtPassword = new javax.swing.JPasswordField();
        btnRegistrar = new javax.swing.JButton();
        txtUsuario = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(255, 255, 255));
        setPreferredSize(new java.awt.Dimension(576, 544));

        txtTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        txtTitulo.setText("Registro de Usuario");

        cmbRol.setBackground(new java.awt.Color(249, 250, 251));
        cmbRol.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbRol.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "CAFICULTOR / PROPIETARIO", "ADMINISTRADOR" }));
        cmbRol.addActionListener(this::cmbRolActionPerformed);

        cmbTipoDocumento.setBackground(new java.awt.Color(249, 250, 251));
        cmbTipoDocumento.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbTipoDocumento.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "CEDULA DE CIUDADANIA", "CEDULA DE EXTRANJERIA", "NIT" }));
        cmbTipoDocumento.addActionListener(this::cmbTipoDocumentoActionPerformed);

        txtNoIdentificacion.setBackground(new java.awt.Color(249, 250, 251));
        txtNoIdentificacion.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N

        txtNombres.setBackground(new java.awt.Color(249, 250, 251));
        txtNombres.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N

        txtApellidos.setBackground(new java.awt.Color(249, 250, 251));
        txtApellidos.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N

        txtCelular.setBackground(new java.awt.Color(249, 250, 251));
        txtCelular.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        txtCelular.addActionListener(this::txtCelularActionPerformed);

        txtCorreo.setBackground(new java.awt.Color(249, 250, 251));
        txtCorreo.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N

        txtPassword.setBackground(new java.awt.Color(249, 250, 251));
        txtPassword.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N

        btnRegistrar.setBackground(new java.awt.Color(26, 77, 46));
        btnRegistrar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnRegistrar.setForeground(new java.awt.Color(244, 227, 192));
        btnRegistrar.setText("Registrar");
        btnRegistrar.addActionListener(this::btnRegistrarActionPerformed);

        txtUsuario.setText("Tipo de usuario");

        jLabel1.setText("Tipo de documento");

        jLabel2.setText("Ingrese su número de identificación");

        jLabel3.setText("Ingrese sus nombres");

        jLabel4.setText("Ingrese sus apellidos");

        jLabel5.setText("Ingrese su número celular");

        jLabel6.setText("Correo electrónico (Opcional)");

        jLabel7.setText("Crea una contraseña segura");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(txtTitulo)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(txtApellidos, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(txtCorreo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGap(12, 12, 12)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel5)
                                        .addComponent(txtCelular, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(txtNoIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel2))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel3)
                                        .addComponent(txtNombres, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(txtUsuario)
                                .addGap(181, 181, 181)
                                .addComponent(jLabel1)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(cmbRol, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addComponent(cmbTipoDocumento, 0, 252, Short.MAX_VALUE))
                            .addComponent(btnRegistrar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(jLabel6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel7)
                                    .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(34, 34, 34))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(txtTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtUsuario)
                    .addComponent(jLabel1))
                .addGap(9, 9, 9)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbRol, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTipoDocumento, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNoIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNombres, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCelular, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtApellidos, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jLabel7))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtPassword)
                    .addComponent(txtCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(45, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void cmbRolActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbRolActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbRolActionPerformed

    private void cmbTipoDocumentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTipoDocumentoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbTipoDocumentoActionPerformed

    private void txtCelularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCelularActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCelularActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
       registrarUsuario();
    }//GEN-LAST:event_btnRegistrarActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JComboBox<String> cmbRol;
    private javax.swing.JComboBox<String> cmbTipoDocumento;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JTextField txtApellidos;
    private javax.swing.JTextField txtCelular;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JTextField txtNoIdentificacion;
    private javax.swing.JTextField txtNombres;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JLabel txtTitulo;
    private javax.swing.JLabel txtUsuario;
    // End of variables declaration//GEN-END:variables
}
