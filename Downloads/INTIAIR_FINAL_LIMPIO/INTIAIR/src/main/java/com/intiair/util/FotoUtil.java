package com.intiair.util;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Iterator;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;

public final class FotoUtil {
    private FotoUtil() { }
    static { System.setProperty("java.awt.headless", "true"); }

    public static final int LADO = 256;
    public static final int MAX_BYTES = 3 * 1024 * 1024;
    private static final long MAX_PIXELES = 40_000_000L;      

    public static byte[] desdeDataUrl(String dataUrl) throws NegocioException {
        if (dataUrl == null || dataUrl.isEmpty()) throw new NegocioException("Elige una foto primero.");
        if (dataUrl.length() > MAX_BYTES * 2) throw new NegocioException("La imagen es demasiado grande (máximo 3 MB).");
        int coma = dataUrl.indexOf(',');
        if (!dataUrl.startsWith("data:image/") || coma < 0 || !dataUrl.substring(0, coma).endsWith(";base64"))
            throw new NegocioException("El archivo no es una imagen válida.");
        try {
            return normalizar(Base64.getMimeDecoder().decode(dataUrl.substring(coma + 1)));
        } catch (IllegalArgumentException e) { throw new NegocioException("El archivo no es una imagen válida."); }
    }

    public static byte[] normalizar(byte[] datos) throws NegocioException {
        if (datos == null || datos.length == 0) throw new NegocioException("Elige una foto primero.");
        if (datos.length > MAX_BYTES) throw new NegocioException("La imagen es demasiado grande (máximo 3 MB).");
        BufferedImage origen;
        try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(datos))) {
            Iterator<ImageReader> it = ImageIO.getImageReaders(in);
            if (!it.hasNext()) throw new NegocioException("El archivo no es una imagen válida. Usa JPG o PNG.");
            ImageReader lector = it.next();
            try {
                lector.setInput(in, true, true);
                long w = lector.getWidth(0), h = lector.getHeight(0);
                if (w < 16 || h < 16) throw new NegocioException("La imagen es demasiado pequeña.");
                if (w * h > MAX_PIXELES) throw new NegocioException("La imagen tiene demasiada resolución.");
                origen = lector.read(0);
            } finally { lector.dispose(); }
        } catch (IOException | RuntimeException e) {
            throw new NegocioException("No se pudo leer la imagen. Prueba con otro archivo JPG o PNG.");
        }
        if (origen == null) throw new NegocioException("No se pudo leer la imagen.");

        int lado = Math.min(origen.getWidth(), origen.getHeight());
        BufferedImage cuadrada = origen.getSubimage((origen.getWidth() - lado) / 2, (origen.getHeight() - lado) / 2, lado, lado);
        int destino = Math.min(lado, LADO);
        BufferedImage actual = aRgb(cuadrada);
        while (actual.getWidth() / 2 >= destino) actual = escalar(actual, actual.getWidth() / 2);   
        if (actual.getWidth() != destino) actual = escalar(actual, destino);
        return jpeg(actual);
    }

    private static BufferedImage aRgb(BufferedImage src) {
        BufferedImage rgb = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgb.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, rgb.getWidth(), rgb.getHeight());
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return rgb;
    }

    private static BufferedImage escalar(BufferedImage src, int lado) {
        BufferedImage out = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, lado, lado, null);
        g.dispose();
        return out;
    }

    private static byte[] jpeg(BufferedImage img) throws NegocioException {
        ImageWriter escritor = ImageIO.getImageWritersByFormatName("jpeg").next();
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream(); ImageOutputStream out = ImageIO.createImageOutputStream(bos)) {
            ImageWriteParam par = escritor.getDefaultWriteParam();
            par.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            par.setCompressionQuality(0.88f);
            escritor.setOutput(out);
            escritor.write(null, new IIOImage(img, null, null), par);
            out.flush();
            return bos.toByteArray();
        } catch (IOException e) { throw new NegocioException("No se pudo procesar la imagen."); }
        finally { escritor.dispose(); }
    }
}
