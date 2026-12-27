# GestCafe – Historial de pagos (versión visual)

Actualización de la versión anterior. Requiere que hayas instalado el módulo anterior; conserva tus modelos PagoHistorial y PaginaPagos, Formateador, PagosApi, TrabajoSwing, Sesion y navegación.

## Instalación
1. Guarda una copia de tu proyecto actual y cierra NetBeans antes de reemplazar los archivos.
2. Copia todo el contenido de la carpeta src de este ZIP sobre el src de tu proyecto, respetando los paquetes.
3. Sustituye PanelHistorial.java y PanelHistorial.form juntos.
4. Sustituye componentes/TarjetaPago.java y añade TarjetaPago.form en la misma carpeta.
5. Sustituye ServicioHistorialPagos.java: incluye el ajuste que permite pagos sin id_pago y elimina las impresiones de depuración.
6. Copia images/historial/calendario.png (necesario para el JLabel de la tarjeta).
7. Abre NetBeans, comprueba las pestañas Design de PanelHistorial y TarjetaPago, ejecuta Clean and Build, inicia sesión y selecciona una finca.

No reemplaces otros paquetes, el dashboard ni la navegación de tu compañero.

## Estructura
- PanelHistorial.form: título, contenedor pnlPagos, JScrollPane, mensaje y botón Ver más. La lista dinámica se monta en pnlPagos.
- TarjetaPago.form: seis JLabel editables: calendario, empleado, fecha, observación, valor y Pagado. Tamaños y colores están en sus propiedades del diseñador.
- Código manual: consultas asíncronas, generación de tarjetas con for, paginación, formato de datos y esquinas/sombra. La tarjeta tiene constructor sin parámetros para diseño y otro que recibe PagoHistorial.
- Medidas fijas para escritorio; BoxLayout distribuye tarjetas verticalmente; el scroll aparece cuando hace falta. Las observaciones que no entren muestran su texto completo mediante tooltip y puede aparecer desplazamiento horizontal en ventanas estrechas. No se usan breakpoints móviles.

## Verificación
Archivos Java compilados de forma aislada con Java 21 (sustitutos para Gson y dependencias externas), XML de ambos .form validado y componentes contrastados con las declaraciones Java. Pruebas de renderizado Swing, paginación, duplicados, error/reintento, lista vacía y dos pagos sin identificador correctas con datos simulados. No fue posible abrir el diseñador de NetBeans en este entorno ni ejecutar el backend real; verifica Design en tu NetBeans.
