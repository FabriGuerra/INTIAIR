package com.intiair.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class GoogleAuth {
    private GoogleAuth() { }
    private static final Logger LOG = Logger.getLogger(GoogleAuth.class.getName());
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6)).followRedirects(HttpClient.Redirect.NORMAL).build();

    public static final class Perfil {
        public final String sub, correo, nombre, fotoUrl;
        Perfil(String sub, String correo, String nombre, String fotoUrl) {
            this.sub = sub; this.correo = correo; this.nombre = nombre; this.fotoUrl = fotoUrl;
        }
    }

    public static Perfil verificar(String credencial) throws NegocioException {
        if (!Config.googleActivo()) throw new NegocioException("El acceso con Google no está habilitado.");
        if (credencial == null || credencial.isEmpty() || credencial.length() > 4096 || !credencial.matches("[A-Za-z0-9_\\-.]+"))
            throw new NegocioException("No pudimos validar tu cuenta de Google. Inténtalo de nuevo.");
        Map<String, String> d;
        try {
            HttpRequest rq = HttpRequest.newBuilder(URI.create(Config.GOOGLE_TOKENINFO_URL + "?id_token=" + URLEncoder.encode(credencial, "UTF-8")))
                    .timeout(Duration.ofSeconds(8)).GET().build();
            HttpResponse<String> rs = HTTP.send(rq, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (rs.statusCode() != 200) throw new NegocioException("No pudimos validar tu cuenta de Google. Inténtalo de nuevo.");
            d = Json.objetoPlano(rs.body());
        } catch (IOException | IllegalArgumentException e) {
            LOG.log(Level.WARNING, "Fallo al validar el token de Google", e);
            throw new NegocioException("No pudimos comunicarnos con Google. Inténtalo de nuevo en unos minutos.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new NegocioException("No pudimos comunicarnos con Google. Inténtalo de nuevo en unos minutos.");
        }

        String iss = d.getOrDefault("iss", "");
        if (!Config.GOOGLE_CLIENT_ID.equals(d.get("aud")) || !(iss.equals("accounts.google.com") || iss.equals("https://accounts.google.com")))
            throw new NegocioException("La credencial de Google no corresponde a esta aplicación.");
        long exp;
        try { exp = Long.parseLong(d.getOrDefault("exp", "0")); } catch (NumberFormatException e) { exp = 0; }
        if (exp * 1000L < System.currentTimeMillis()) throw new NegocioException("La sesión de Google venció. Inténtalo de nuevo.");

        String correo = d.getOrDefault("email", "").trim().toLowerCase();
        String sub = d.getOrDefault("sub", "").trim();
        if (sub.isEmpty() || sub.length() > 40 || correo.isEmpty() || correo.length() > 100 || !correo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$"))
            throw new NegocioException("Google no entregó un correo válido.");
        if (!"true".equalsIgnoreCase(d.get("email_verified")))
            throw new NegocioException("Tu correo de Google no está verificado.");

        String nombre = d.getOrDefault("name", "").trim();
        if (nombre.isEmpty()) nombre = (d.getOrDefault("given_name", "") + " " + d.getOrDefault("family_name", "")).trim();
        if (nombre.isEmpty()) nombre = correo.substring(0, correo.indexOf('@'));
        nombre = nombre.replaceAll("\\s+", " ");
        if (nombre.length() > 100) nombre = nombre.substring(0, 100);
        return new Perfil(sub, correo, nombre, d.get("picture"));
    }

    static boolean urlFotoPermitida(String url) {
        try {
            URI u = URI.create(url);
            String host = u.getHost();
            return "https".equalsIgnoreCase(u.getScheme()) && host != null
                    && (host.equals("googleusercontent.com") || host.endsWith(".googleusercontent.com"));
        } catch (RuntimeException e) { return false; }
    }

    public static byte[] descargarFoto(String url) {
        if (url == null || !urlFotoPermitida(url)) return null;
        String grande = url.replaceAll("=s\\d+(-c)?$", "=s256-c");
        try {
            HttpRequest rq = HttpRequest.newBuilder(URI.create(grande)).timeout(Duration.ofSeconds(8)).GET().build();
            HttpResponse<InputStream> rs = HTTP.send(rq, HttpResponse.BodyHandlers.ofInputStream());
            if (rs.statusCode() != 200) return null;
            try (InputStream in = rs.body(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buf = new byte[8192];
                int n, total = 0;
                while ((n = in.read(buf)) > 0) {
                    total += n;
                    if (total > FotoUtil.MAX_BYTES) return null;
                    out.write(buf, 0, n);
                }
                return out.toByteArray();
            }
        } catch (IOException | RuntimeException e) {
            LOG.log(Level.INFO, "No se pudo descargar la foto de Google: " + e.getMessage());
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }
}
