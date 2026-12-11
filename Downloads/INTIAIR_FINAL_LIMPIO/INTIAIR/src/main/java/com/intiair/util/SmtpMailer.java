package com.intiair.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

public final class SmtpMailer {
    private SmtpMailer() { }

    private static final int TIMEOUT_MS = 15_000;

    private static final class Canal {
        Socket socket; BufferedReader in; OutputStream out;
        void abrir(Socket s) throws IOException {
            socket = s;
            s.setSoTimeout(TIMEOUT_MS);
            in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            out = s.getOutputStream();
        }
        void enviar(String linea) throws IOException { out.write((linea + "\r\n").getBytes(StandardCharsets.UTF_8)); out.flush(); }

        int leer() throws IOException {
            String l;
            while ((l = in.readLine()) != null) {
                if (l.length() < 3) throw new IOException("Respuesta SMTP inválida: " + l);
                if (l.length() == 3 || l.charAt(3) == ' ') {
                    try { return Integer.parseInt(l.substring(0, 3)); }
                    catch (NumberFormatException e) { throw new IOException("Respuesta SMTP inválida: " + l); }
                }
            }
            throw new IOException("El servidor SMTP cerró la conexión.");
        }
        void comando(String cmd, int... esperados) throws IOException {
            enviar(cmd);
            esperar(leer(), cmd.startsWith("AUTH") || cmd.length() > 40 ? "(credenciales)" : cmd, esperados);
        }
        void esperar(int codigo, String contexto, int... esperados) throws IOException {
            for (int e : esperados) if (codigo == e) return;
            throw new IOException("SMTP rechazó " + contexto + " (código " + codigo + ")");
        }
    }

    public static void enviar(String para, String asunto, String texto, String html) throws IOException {
        if (para == null || !para.matches("^[^@\\s<>\"]+@[^@\\s<>\"]+\\.[^@\\s<>\"]{2,}$")) throw new IOException("Destinatario no válido");
        String desde = Config.SMTP_FROM;
        if (desde.isEmpty() || !desde.matches("^[^\\s<>\"]+@[^\\s<>\"]+$")) throw new IOException("Remitente SMTP no configurado");

        Canal c = new Canal();
        Socket plano = new Socket();
        plano.connect(new InetSocketAddress(Config.SMTP_HOST, Config.SMTP_PORT), 10_000);
        try {
            boolean ssl = "ssl".equals(Config.SMTP_SEGURIDAD);
            c.abrir(ssl ? tls(plano) : plano);
            c.esperar(c.leer(), "el saludo", 220);
            c.comando("EHLO intiair.local", 250);
            if ("starttls".equals(Config.SMTP_SEGURIDAD)) {
                c.comando("STARTTLS", 220);
                c.abrir(tls(plano));
                c.comando("EHLO intiair.local", 250);
            }
            if (!Config.SMTP_USER.isEmpty()) {
                c.comando("AUTH LOGIN", 334);
                c.comando(b64(Config.SMTP_USER), 334);
                c.comando(b64(Config.SMTP_PASSWORD), 235);
            }
            c.comando("MAIL FROM:<" + desde + ">", 250);
            c.comando("RCPT TO:<" + para + ">", 250, 251);
            c.comando("DATA", 354);
            c.out.write(mensaje(desde, para, asunto, texto, html).getBytes(StandardCharsets.US_ASCII));
            c.enviar(".");
            c.esperar(c.leer(), "el mensaje", 250);
            try { c.enviar("QUIT"); } catch (IOException ignorado) {   }
        } finally {
            try { c.socket.close(); } catch (IOException | RuntimeException ignorado) {   }
            try { plano.close(); } catch (IOException ignorado) {   }
        }
    }

    private static Socket tls(Socket base) throws IOException {
        SSLSocket s = (SSLSocket) ((SSLSocketFactory) SSLSocketFactory.getDefault())
                .createSocket(base, Config.SMTP_HOST, Config.SMTP_PORT, true);
        SSLParameters p = s.getSSLParameters();
        p.setEndpointIdentificationAlgorithm("HTTPS");        
        s.setSSLParameters(p);
        s.setSoTimeout(TIMEOUT_MS);
        s.startHandshake();
        return s;
    }

    private static String b64(String s) { return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8)); }

    private static String cuerpo64(String s) {
        return Base64.getMimeEncoder(76, new byte[]{'\r', '\n'}).encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }

    static String mensaje(String desde, String para, String asunto, String texto, String html) {
        String limite = "=_intiair_" + UUID.randomUUID().toString().replace("-", "");
        String dominio = desde.substring(desde.indexOf('@') + 1);
        StringBuilder m = new StringBuilder();
        m.append("From: INTI AIR <").append(desde).append(">\r\n");
        m.append("To: <").append(para).append(">\r\n");
        m.append("Subject: =?UTF-8?B?").append(b64(asunto)).append("?=\r\n");
        m.append("Date: ").append(DateTimeFormatter.RFC_1123_DATE_TIME.withLocale(Locale.ENGLISH).format(ZonedDateTime.now())).append("\r\n");
        m.append("Message-ID: <").append(UUID.randomUUID()).append('@').append(dominio).append(">\r\n");
        m.append("MIME-Version: 1.0\r\n");
        m.append("Content-Type: multipart/alternative; boundary=\"").append(limite).append("\"\r\n\r\n");
        m.append("--").append(limite).append("\r\nContent-Type: text/plain; charset=UTF-8\r\nContent-Transfer-Encoding: base64\r\n\r\n")
                .append(cuerpo64(texto)).append("\r\n");
        m.append("--").append(limite).append("\r\nContent-Type: text/html; charset=UTF-8\r\nContent-Transfer-Encoding: base64\r\n\r\n")
                .append(cuerpo64(html)).append("\r\n");
        m.append("--").append(limite).append("--\r\n");
        return m.toString();
    }
}
