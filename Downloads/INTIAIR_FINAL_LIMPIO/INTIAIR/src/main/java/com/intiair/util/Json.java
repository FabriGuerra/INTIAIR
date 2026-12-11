package com.intiair.util;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Json {
    private Json() { }

    public static Map<String, String> objetoPlano(String json) {
        if (json == null) throw new IllegalArgumentException("JSON vacío");
        Map<String, String> m = new LinkedHashMap<>();
        int[] pos = {0};
        saltarEspacios(json, pos);
        esperar(json, pos, '{');
        saltarEspacios(json, pos);
        if (peek(json, pos) == '}') return m;
        while (true) {
            saltarEspacios(json, pos);
            String clave = cadena(json, pos);
            saltarEspacios(json, pos);
            esperar(json, pos, ':');
            saltarEspacios(json, pos);
            char c = peek(json, pos);
            if (c == '"') m.put(clave, cadena(json, pos));
            else if (c == '{' || c == '[') omitirAnidado(json, pos);
            else m.put(clave, token(json, pos));
            saltarEspacios(json, pos);
            char sep = peek(json, pos);
            pos[0]++;
            if (sep == '}') return m;
            if (sep != ',') throw new IllegalArgumentException("JSON mal formado");
        }
    }

    private static char peek(String s, int[] p) {
        if (p[0] >= s.length()) throw new IllegalArgumentException("JSON incompleto");
        return s.charAt(p[0]);
    }
    private static void saltarEspacios(String s, int[] p) { while (p[0] < s.length() && Character.isWhitespace(s.charAt(p[0]))) p[0]++; }
    private static void esperar(String s, int[] p, char c) {
        if (peek(s, p) != c) throw new IllegalArgumentException("Se esperaba '" + c + "'");
        p[0]++;
    }
    private static String token(String s, int[] p) {
        int ini = p[0];
        while (p[0] < s.length() && ",}] \t\r\n".indexOf(s.charAt(p[0])) < 0) p[0]++;
        return s.substring(ini, p[0]);
    }
    private static void omitirAnidado(String s, int[] p) {
        int prof = 0;
        while (p[0] < s.length()) {
            char c = s.charAt(p[0]);
            if (c == '"') { cadena(s, p); continue; }
            if (c == '{' || c == '[') prof++;
            if (c == '}' || c == ']') { prof--; if (prof == 0) { p[0]++; return; } }
            p[0]++;
        }
        throw new IllegalArgumentException("JSON incompleto");
    }
    private static String cadena(String s, int[] p) {
        esperar(s, p, '"');
        StringBuilder sb = new StringBuilder();
        while (true) {
            char c = peek(s, p);
            p[0]++;
            if (c == '"') return sb.toString();
            if (c != '\\') { sb.append(c); continue; }
            char e = peek(s, p);
            p[0]++;
            switch (e) {
                case 'n': sb.append('\n'); break;
                case 't': sb.append('\t'); break;
                case 'r': sb.append('\r'); break;
                case 'b': sb.append('\b'); break;
                case 'f': sb.append('\f'); break;
                case 'u':
                    if (p[0] + 4 > s.length()) throw new IllegalArgumentException("Escape \\u incompleto");
                    sb.append((char) Integer.parseInt(s.substring(p[0], p[0] + 4), 16));
                    p[0] += 4;
                    break;
                default: sb.append(e);      
            }
        }
    }

    public static String escapar(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c)); else sb.append(c);
            }
        }
        return sb.toString();
    }
}
