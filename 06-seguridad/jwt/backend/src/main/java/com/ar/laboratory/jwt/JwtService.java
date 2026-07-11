package com.ar.laboratory.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Emite y verifica JSON Web Tokens firmados con HMAC-SHA256 (HS256), implementado
 * <strong>a mano</strong> con {@code javax.crypto.Mac} y Base64URL sin padding —
 * deliberadamente sin depender de librerías como jjwt, para que quede a la vista
 * exactamente qué es un JWT: tres partes Base64URL separadas por puntos
 * ({@code header.payload.signature}), donde la firma es un HMAC del
 * {@code header + "." + payload} calculado con una clave secreta compartida.
 *
 * <p>Un JWT NO está cifrado: header y payload son JSON en Base64URL, legibles por
 * cualquiera (ver jwt.io). Lo único que garantiza HS256 es <em>integridad</em>: si
 * alguien cambia un byte del payload sin conocer el secreto, la firma no valida.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class JwtService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final ObjectMapper MAPPER = new ObjectMapper();

    // Header fijo: siempre el mismo algoritmo y tipo, se calcula una sola vez.
    private static final String HEADER_JSON = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
    private static final String HEADER_B64 = base64Url(HEADER_JSON.getBytes(StandardCharsets.UTF_8));

    // Secreto de la demo. En un sistema real: variable de entorno / secret manager,
    // rotado periódicamente y con al menos 256 bits de entropía.
    private static final String SECRET = "patterns-lab-jwt-demo-secret-cambiame-en-produccion";

    /**
     * Emite un JWT HS256 para {@code username}, con el claim {@code role} y una
     * expiración de {@code ttlSeconds} a partir de ahora (puede ser negativo, útil
     * para tests que necesitan un token ya vencido).
     */
    public String issue(String username, String role, long ttlSeconds) {
        Instant now = Instant.now();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", username);
        payload.put("role", role);
        payload.put("iat", now.getEpochSecond());
        payload.put("exp", now.plusSeconds(ttlSeconds).getEpochSecond());

        String payloadB64 = base64Url(writeJson(payload));
        String signingInput = HEADER_B64 + "." + payloadB64;
        String signature = sign(signingInput);
        return signingInput + "." + signature;
    }

    /**
     * Verifica firma y expiración de un JWT. Devuelve los claims si el token es
     * válido, o {@link Optional#empty()} si está mal formado, la firma no coincide
     * (token manipulado) o ya expiró.
     */
    public Optional<Claims> verify(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        String[] parts = token.split("\.");
        if (parts.length != 3) {
            return Optional.empty();
        }

        String signingInput = parts[0] + "." + parts[1];
        String expectedSignature = sign(signingInput);
        if (!constantTimeEquals(expectedSignature, parts[2])) {
            return Optional.empty();
        }

        try {
            byte[] payloadJson = Base64.getUrlDecoder().decode(parts[1]);
            @SuppressWarnings("unchecked")
            Map<String, Object> claims = MAPPER.readValue(payloadJson, Map.class);
            long exp = ((Number) claims.get("exp")).longValue();
            if (Instant.now().getEpochSecond() > exp) {
                return Optional.empty();
            }
            long iat = ((Number) claims.get("iat")).longValue();
            return Optional.of(new Claims((String) claims.get("sub"), (String) claims.get("role"), iat, exp));
        } catch (Exception e) {
            // Payload corrupto / no es el JSON esperado: token inválido.
            return Optional.empty();
        }
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return base64Url(raw);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo firmar el token JWT", e);
        }
    }

    private static String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static byte[] writeJson(Object value) {
        try {
            return MAPPER.writeValueAsBytes(value);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo serializar el payload del JWT", e);
        }
    }

    /**
     * Comparación en tiempo constante: evita que un atacante infiera la firma
     * correcta byte a byte midiendo cuánto tarda un {@code equals} de corto-circuito.
     */
    private static boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }

    /**
     * Claims decodificados y validados de un JWT.
     */
    public record Claims(String sub, String role, long iat, long exp) {
    }
}
