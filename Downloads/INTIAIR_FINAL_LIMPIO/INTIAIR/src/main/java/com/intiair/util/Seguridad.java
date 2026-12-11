package com.intiair.util;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Seguridad {
    private Seguridad() { }

    private static final SecureRandom RNG = new SecureRandom();
    private static final int ITERACIONES = 120_000;
    private static final String ALFABETO_PNR = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    public static String hash(String clave) {
        byte[] sal = new byte[16];
        RNG.nextBytes(sal);
        return "pbkdf2$" + ITERACIONES + "$" + Base64.getEncoder().encodeToString(sal)
                + "$" + Base64.getEncoder().encodeToString(derivar(clave, sal, ITERACIONES));
    }

    public static boolean verificar(String clave, String almacenado) {
        if (clave == null || almacenado == null || !almacenado.startsWith("pbkdf2$")) return false;
        String[] p = almacenado.split("\\$");
        if (p.length != 4) return false;
        try {
            int it = Integer.parseInt(p[1]);
            byte[] esperado = Base64.getDecoder().decode(p[3]);
            return MessageDigest.isEqual(esperado, derivar(clave, Base64.getDecoder().decode(p[2]), it));
        } catch (RuntimeException e) { return false; }
    }

    private static byte[] derivar(String clave, byte[] sal, int iteraciones) {
        try {
            PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), sal, iteraciones, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
    }

    public static boolean claveValida(String c) {
        return c != null && c.length() >= 8 && c.length() <= 100
                && c.matches(".*[A-Za-z].*") && c.matches(".*[0-9].*");
    }

    public static String tokenCsrf() {
        byte[] b = new byte[24];
        RNG.nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }

    public static boolean iguales(String a, String b) {
        if (a == null || b == null) return false;
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }

    public static String generarPnr() {
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) sb.append(ALFABETO_PNR.charAt(RNG.nextInt(ALFABETO_PNR.length())));
        return sb.toString();
    }

    public static String generarTicket() {
        StringBuilder sb = new StringBuilder("201");
        for (int i = 0; i < 10; i++) sb.append(RNG.nextInt(10));
        return sb.toString();
    }

    public static boolean luhn(String numero) {
        int suma = 0; boolean alterna = false;
        for (int i = numero.length() - 1; i >= 0; i--) {
            int d = numero.charAt(i) - '0';
            if (d < 0 || d > 9) return false;
            if (alterna) { d *= 2; if (d > 9) d -= 9; }
            suma += d; alterna = !alterna;
        }
        return suma % 10 == 0 && numero.length() > 0;
    }

    public static String marcaTarjeta(String n) {
        if (n.startsWith("4")) return "Visa";
        if (n.matches("^(5[1-5]|2[2-7]).*")) return "Mastercard";
        if (n.matches("^3[47].*")) return "American Express";
        if (n.matches("^(36|38|30[0-5]).*")) return "Diners Club";
        return "Tarjeta";
    }

    public static String codigoNumerico(int digitos) {
        StringBuilder sb = new StringBuilder(digitos);
        for (int i = 0; i < digitos; i++) sb.append(RNG.nextInt(10));
        return sb.toString();
    }

    public static String saltHex(int bytes) {
        byte[] b = new byte[bytes];
        RNG.nextBytes(b);
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format("%02x", x));
        return sb.toString();
    }

    public static String sha256Hex(String texto) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte x : h) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
    }
}
