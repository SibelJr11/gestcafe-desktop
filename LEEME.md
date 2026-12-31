# GestCafe — Visibilidad de contraseña en el registro

1. Cierra los formularios abiertos en NetBeans.
2. Copia la carpeta `src` de este ZIP sobre la carpeta `src` de GestCafe, combinando las carpetas y reemplazando únicamente los archivos incluidos. No borres los demás archivos del proyecto.
3. En NetBeans, ejecuta Clean and Build.

## Cambios
- `PanelRegistroUsuario.java`: instala el ojo para mostrar y ocultar la contraseña, igual al login.
- `componentes/VisibilidadPassword.java`: concentra la lógica de ambos formularios.
- `PanelLogin.java`: utiliza el mismo componente reutilizable, conservando su comportamiento.
- `images/login/`: mismos iconos de ojo y ojo tachado, con sus variantes hover y licencia.

No se modifican los archivos .form ni la lógica de autenticación o registro. Se utiliza la biblioteca FlatLaf que ya tiene el proyecto, sin dependencias adicionales.

Se comprobó la compilación de los formularios con FlatLaf 3.6.2 y dependencias de aplicación simuladas, y el funcionamiento de ambos botones en Swing: contraseña inicialmente oculta, mostrar y volver a ocultar sin cambiar su contenido. No se realizaron solicitudes al backend ni pruebas dentro del IDE.

Si has realizado otros cambios locales a PanelLogin.java desde la última versión, consérvalos y adapta únicamente la llamada de visibilidad a VisibilidadPassword.instalar(txtPassword).
