package com.intiair.util;

import java.time.LocalDateTime;
import java.time.ZoneId;

public final class Config {
    private Config() { }

    private static final java.util.Properties ARCHIVO = cargarArchivo();

     private static java.util.Properties cargarArchivo() {
     java.util.Properties p = new java.util.Properties();

     try (java.io.InputStream in = Config.class.getResourceAsStream("/intiair.properties")) {
         if (in != null) {
             try (java.io.Reader r = new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)) {
                 p.load(r);
             }
         }
     } catch (java.io.IOException e) {
         java.util.logging.Logger.getLogger(Config.class.getName()).warning("No se pudo leer intiair.properties del proyecto: " + e.getMessage());
     }

     java.util.List<java.nio.file.Path> candidatos = new java.util.ArrayList<>();
     String explicito = System.getProperty("intiair.config");
     if (explicito != null && !explicito.trim().isEmpty()) candidatos.add(java.nio.file.Paths.get(explicito.trim()));
     String base = System.getProperty("catalina.base");
     if (base != null) candidatos.add(java.nio.file.Paths.get(base, "conf", "intiair.properties"));
     String casa = System.getProperty("user.home");
     if (casa != null) candidatos.add(java.nio.file.Paths.get(casa, "intiair.properties"));
     for (java.nio.file.Path f : candidatos) {
         if (!java.nio.file.Files.isRegularFile(f)) continue;
         try (java.io.Reader r = java.nio.file.Files.newBufferedReader(f, java.nio.charset.StandardCharsets.UTF_8)) {
             p.load(r);
             java.util.logging.Logger.getLogger(Config.class.getName()).info("Configuración cargada desde " + f);
             break;
         } catch (java.io.IOException e) {
             java.util.logging.Logger.getLogger(Config.class.getName()).warning("No se pudo leer " + f + ": " + e.getMessage());
         }
     }
     return p;
 }

    public static String env(String clave, String defecto) {
        String v = System.getenv(clave);
        if (v == null || v.trim().isEmpty()) v = System.getProperty(clave);
        if (v == null || v.trim().isEmpty()) v = ARCHIVO.getProperty(clave);
        return v == null || v.trim().isEmpty() ? defecto : v.trim();
    }
    public static int envInt(String clave, int defecto) {
        try { return Integer.parseInt(env(clave, String.valueOf(defecto))); }
        catch (NumberFormatException e) { return defecto; }
    }

    public static final String DB_URL = env("INTIAIR_DB_URL",
            "jdbc:mysql://localhost:3306/intiair?useSSL=false&allowPublicKeyRetrieval=true"
            + "&useUnicode=true&characterEncoding=UTF-8&serverTimezone=America/Lima");
    public static final String DB_USER = env("INTIAIR_DB_USER", "root");
    public static final String DB_PASSWORD = env("INTIAIR_DB_PASSWORD", "");

    public static final ZoneId ZONA = ZoneId.of(env("INTIAIR_ZONA", "America/Lima"));

    public static final int CHECKIN_APERTURA_HORAS = envInt("INTIAIR_CHECKIN_APERTURA_HORAS", 48);
    public static final int CHECKIN_CIERRE_MIN = envInt("INTIAIR_CHECKIN_CIERRE_MIN", 60);
    public static final int VENTA_CIERRE_MIN = envInt("INTIAIR_VENTA_CIERRE_MIN", 60);
    public static final int EMBARQUE_ANTES_MIN = envInt("INTIAIR_EMBARQUE_MIN", 40);
    public static final int CANCELACION_LIMITE_HORAS = envInt("INTIAIR_CANCELACION_LIMITE_HORAS", 2);
    public static final int MAX_ASIENTOS_POR_COMPRA = 5;

    public static final boolean MOSTRAR_DEMO = !"false".equalsIgnoreCase(env("INTIAIR_MOSTRAR_DEMO", "true"));

    public static final String GOOGLE_CLIENT_ID = env("INTIAIR_GOOGLE_CLIENT_ID", "1022442428070-2v1aqg94q9a7l52jtnh7qcb3n7n95oun.apps.googleusercontent.com");
    public static final String GOOGLE_TOKENINFO_URL = env("INTIAIR_GOOGLE_TOKENINFO_URL", "https://oauth2.googleapis.com/tokeninfo");
    public static boolean googleActivo() { return !GOOGLE_CLIENT_ID.isEmpty(); }

    public static final String SMTP_HOST = env("INTIAIR_SMTP_HOST", "smtp.gmail.com");
    public static final int SMTP_PORT = envInt("INTIAIR_SMTP_PORT", 465);
    public static final String SMTP_SEGURIDAD = env("INTIAIR_SMTP_SEGURIDAD", "ssl").toLowerCase();   
    public static final String SMTP_USER = env("INTIAIR_SMTP_USER", "");
    public static final String SMTP_PASSWORD = env("INTIAIR_SMTP_PASSWORD", "").replace(" ", "");
    public static final String SMTP_FROM = env("INTIAIR_SMTP_FROM", SMTP_USER);
    public static boolean smtpActivo() { return !SMTP_HOST.isEmpty() && !SMTP_FROM.isEmpty(); }

    public static final boolean RECUPERACION_CONSOLA = "true".equalsIgnoreCase(env("INTIAIR_RECUPERACION_CONSOLA", "false"));

    public static final String AEROLINEA = "INTI AIR";
    public static final String CODIGO_AEROLINEA = "IA";

    public static LocalDateTime ahora() { return LocalDateTime.now(ZONA); }
}