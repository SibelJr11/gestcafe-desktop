
package vista;

import com.google.gson.JsonObject;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.ImageIcon;
import navegacion.Navegacion;
import navegacion.Ruta;
import sesion.Sesion;



public class TarjetaFinca extends javax.swing.JPanel {
    
     private final Image fondo;
     private final String idFinca;
     private final String nombreFinca;
  
    public TarjetaFinca(JsonObject finca) {
        initComponents();
        this.idFinca = finca.get("id_finca").getAsString();
        this.nombreFinca = finca.get("nombre").getAsString();
        
         setOpaque(false);

        fondo = new ImageIcon(
                getClass().getResource("/images/fondo.jpg")
        ).getImage();

        
        mostrarDatos(finca);
    }
    
   @Override
   protected void paintComponent(Graphics g) {

    super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

       g2.setRenderingHint(
               RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON);

       g2.setClip(new RoundRectangle2D.Float(
            0, 0, getWidth(), getHeight(), 30, 30));

       g2.drawImage(fondo, 0, 0,
            getWidth(), getHeight(), this);

       g2.dispose();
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

        setBackground(new java.awt.Color(255, 255, 255));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setForeground(new java.awt.Color(224, 210, 184));
        setPreferredSize(new java.awt.Dimension(280, 180));
        addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                formMouseClicked(evt);
            }
        });

        lblNombre.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 24, Short.MAX_VALUE)
                .addComponent(lblAdministrador)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblUbicacion)
                .addGap(18, 18, 18)
                .addComponent(lblHectareas)
                .addGap(23, 23, 23))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void formMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_formMouseClicked
       Sesion.setIdFinca(idFinca);
       Sesion.setNombreFinca(nombreFinca);
       Navegacion.irA(Ruta.INICIO);     
                
    }//GEN-LAST:event_formMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblAdministrador;
    private javax.swing.JLabel lblHectareas;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblUbicacion;
    // End of variables declaration//GEN-END:variables
}
