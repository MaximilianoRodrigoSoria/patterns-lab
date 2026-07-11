package com.ar.laboratory.webhooks;

import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

/**
 * Firma y verificación HMAC-SHA256. El emisor firma el cuerpo con un secreto compartido y manda
 * la firma en un header; el receptor recomputa la firma y la compara para probar autenticidad e
 * integridad (que el payload viene de quien dice y no fue alterado).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class HmacSigner {

    public String sign(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return "sha256=" + HexFormat.of().formatHex(raw);
        } catch (Exception e) {
            throw new IllegalStateException("no se pudo firmar", e);
        }
    }

    /** Comparación en tiempo constante (evita timing attacks). */
    public boolean verify(String payload, String secret, String provided) {
        String expected = sign(payload, secret);
        return constantTimeEquals(expected, provided);
    }

    private boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null || a.length() != b.length()) {
            return false;
        }
        int diff = 0;
        for (int i = 0; i < a.length(); i++) {
            diff |= a.charAt(i) ^ b.charAt(i);
        }
        return diff == 0;
    }
}
