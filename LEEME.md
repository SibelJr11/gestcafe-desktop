# Tarjeta de finca — misma fotografía de React

Se descargó el JPEG exacto que FarmsPage.jsx utiliza en su atributo img src:
https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSX1uqGu7SZaAtCy1btlDXK8bAW-6TzhdyV-Q&s

Dimensiones: 297 × 170 píxeles. El archivo original se incluye sin modificar en src/images/fincas/fondo-finca.jpg.

## Instalación

Cierra las pestañas de diseño de NetBeans, copia la carpeta src del ZIP sobre tu carpeta src existente y acepta reemplazar los archivos incluidos. Ejecuta Clean and Build, luego Run Project.

Cambios:
- TarjetaFinca.java usa exclusivamente la fotografía descargada y conserva el recorte proporcional, las esquinas redondeadas, sombra, oscurecimiento, hover y navegación. El recurso se carga una vez para todas las tarjetas. Ya no utiliza home.jpg, HTTP ni imágenes escaladas en caché.
- PanelFincas.java deja de invocar la descarga web. Incluye PanelFincas.form de la última actualización con el footer de dos etiquetas.
- El diseño TarjetaFinca.form no cambia, ni PanelInicio ni Dashboard.

La compilación y el renderizado de la tarjeta se probaron con Swing y dependencias de prueba locales, sin peticiones al backend. Se verificó que el JPEG se cargó y renderizó correctamente en dos tamaños. 
