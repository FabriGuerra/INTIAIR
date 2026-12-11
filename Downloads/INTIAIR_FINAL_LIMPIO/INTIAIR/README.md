# INTI AIR — Sistema de Reservas y Operaciones

Proyecto Maven WAR para Apache Tomcat 9, Java 11 o superior y MySQL 8.0.

## Instalación y ejecución

1. Abrir la carpeta INTIAIR (contiene pom.xml) en NetBeans.
2. Configurar Tomcat 9 y MySQL. Para una instalación nueva, crear el esquema `intiair_final` y dar permisos sobre él al usuario de la aplicación desde una cuenta administradora de MySQL.
3. En una instalación nueva, ejecutar `sql/INTIAIR.sql` completo en MySQL Workbench con el modo `INSTALAR`. Si la base ya funciona, no volver a ejecutar el script. No seleccionar `REINICIAR`: ese modo borra reservas, vuelos y pasajeros de intiair_final. `MIGRAR` actualiza ciertas columnas y funciones de cuentas, no sustituye una migración integral desde versiones antiguas.
4. Copiar `intiair.properties.ejemplo` como `intiair.properties` en la carpeta `conf` de Tomcat, solo si todavía no existe. Introducir las credenciales reales de MySQL en ese archivo externo; no incluirlas en el proyecto. La URL debe apuntar a `intiair_final`.
5. Si se utiliza la recuperación por correo, configurar `INTIAIR_SMTP_USER` y `INTIAIR_SMTP_PASSWORD` en el mismo archivo externo con credenciales autorizadas de correo (Gmail requiere contraseña de aplicación). No compartir esas claves. Para mantener una instalación que ya enviaba correos, configurar los valores equivalentes antes de probarla. El acceso Google es opcional y requiere `INTIAIR_GOOGLE_CLIENT_ID`.
6. Clean and Build; después Run. Abrir http://localhost:8080/INTIAIR/.

Cuenta administrativa inicial de demostración: `admin@intiair.com`. Cambiar las credenciales predeterminadas antes de un despliegue público. Las compras son simuladas, no se realizan cobros bancarios reales.

## Componentes

- Java EE (Servlets, JSP, JSTL, EL), MVC, DAO, DTO, JDBC.
- JSF 2.3 (Mojarra), Bootstrap, Facelets y Resource Bundles.
- REST con Jersey y JSON mediante Jackson.
- API de consulta: `/INTIAIR/api/v1/vuelos` y `/INTIAIR/api/v1/ciudades`.

Se conservan los recursos de interfaz, las dependencias declaradas en Maven y las bibliotecas de generación de QR y códigos de barras con sus avisos de licencia.
