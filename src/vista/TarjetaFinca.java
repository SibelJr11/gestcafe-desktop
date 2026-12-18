
package vista;

import com.google.gson.JsonObject;



public class TarjetaFinca extends javax.swing.JPanel {

  
    public TarjetaFinca(JsonObject finca) {
        initComponents();
        mostrarDatos(finca);
    }

   private void mostrarDatos(JsonObject finca) {

    String administrador;

    if (finca.get("id_administrador").isJsonNull()) {
        administrador = finca.get("nombres_prop").getAsString()
                + " " + finca.get("apellidos_prop").getAsString();
    } else {
        administrador = finca.get("nombres_admin").getAsString()
                + " " + finca.get("apellidos_admin").getAsString();
    }

    lblNombre.setText("FINCA " + finca.get("nombre").getAsString());

    lblAdministrador.setText("ADMINISTRADOR: " + administrador);

    lblUbicacion.setText("UBICACIÓN: " + finca.get("ubicacion").getAsString());

    lblHectareas.setText("HECTÁREAS: " + finca.get("hectareas").getAsString());
}
  
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblNombre = new javax.swing.JLabel();
        lblAdministrador = new javax.swing.JLabel();
        lblUbicacion = new javax.swing.JLabel();
        lblHectareas = new javax.swing.JLabel();

        setBackground(new java.awt.Color(32, 62, 50));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setForeground(new java.awt.Color(224, 210, 184));
        setPreferredSize(new java.awt.Dimension(280, 180));

        lblNombre.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblNombre.setForeground(new java.awt.Color(244, 227, 192));
        lblNombre.setText("FINCA EL RUBI");

        lblAdministrador.setForeground(new java.awt.Color(224, 210, 184));
        lblAdministrador.setText("ADMINISTRADOR: Pepito Pérez");

        lblUbicacion.setForeground(new java.awt.Color(224, 210, 184));
        lblUbicacion.setText("UBICACIÓN: Suaza");

        lblHectareas.setForeground(new java.awt.Color(224, 210, 184));
        lblHectareas.setText("HECTÁREAS: 3");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNombre)
                    .addComponent(lblUbicacion)
                    .addComponent(lblHectareas)
                    .addComponent(lblAdministrador))
                .addContainerGap(80, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(lblNombre)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 29, Short.MAX_VALUE)
                .addComponent(lblAdministrador)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblUbicacion)
                .addGap(18, 18, 18)
                .addComponent(lblHectareas)
                .addGap(23, 23, 23))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblAdministrador;
    private javax.swing.JLabel lblHectareas;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblUbicacion;
    // End of variables declaration//GEN-END:variables
}
