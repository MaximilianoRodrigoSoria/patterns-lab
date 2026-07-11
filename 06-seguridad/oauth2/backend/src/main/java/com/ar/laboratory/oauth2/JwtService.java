package com.ar.laboratory.oauth2;

import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Firma y verifica JWT HS256 "a mano" — sin librerías de JWT (ni jjwt ni nimbus) — para dejar el
 * mecanismo a la vista: RFC 7519 (JWT) + RFC 7515 (JWS) simplificado a HMAC-SHA256.
 *
 * <p>Estructura del token: {@code Base64URL(header).Base64URL(payload).Base64URL(firma)}</p>
 * <ul>
 *   <li><b>header</b>: {@code {"alg":"HS256","typ":"JWT"}} — fijo, siempre el mismo algoritmo.</li>
 *   <li><b>payload</b>: {@code {"sub":..., "iat":..., "exp":...}} — subject, emisión y expiración.</li>
 *   <li><b>firma</b>: {@code HMAC-SHA256(header.payload, secreto)} vía {@code javax.crypto.Mac},
 *       codificada en Base64URL sin padding.</li>
 * </ul>
 *
 * <p>El secreto es un valor fijo hardcodeado <b>solo para esta demo</b>; en producción vendría de
 * un secret manager / variable de entorno y nunca se versiona.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class JwtService {

    private static final String HMAC_ALGO = "HmacSHA256";
    private static final String HEADER_JSON = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";

    // Secreto compartido de la demo. NUNCA hardcodear un secreto real: usar env var / vault.
    private static final byte[] SECRET =
            "oauth2-demo-super-secret-key-solo-para-el-laboratorio".getBytes(StandardCharsets.UTF_8);

    private static final Base64.Encoder B64_ENC = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder B64_DEC = Base64.getUrlDecoder();

    private static final Pattern SUB_PATTERN = Pattern.compile("\"sub\":\"(.*?)\"");
    private static final Pattern EXP_PATTERN = Pattern.compile("\"exp\":(\\d+)");

    /**
     * Emite un JWT HS256 para el {@code subject} dado, válido por {@code ttlSeconds}.
     */
    public String issue(String subject, long ttlSeconds) {
        long now = Instant.now().getEpochSecond();
        long exp = now + ttlSeconds;
        String payloadJson = "{\"sub\":\"" + escape(subject) + "\",\"iat\":" + now + ",\"exp\":" + exp + "}";

        String headerB64 = B64_ENC.encodeToString(HEADER_JSON.getBytes(StandardCharsets.UTF_8));
        String payloadB64 = B64_ENC.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
        String signingInput = headerB64 + "." + payloadB64;
        String signatureB64 = sign(signingInput);

        return signingInput + "." + signatureB64;
    }

    /**
     * Verifica firma y expiración del token. Devuelve el {@code sub} si es válido, o
     * {@link Optional#empty()} si la firma no coincide, el token está mal formado o ya expiró.
     */
    public Optional<String> verify(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return Optional.empty();
        }
        String signingInput = parts[0] + "." + parts[1];
        String expectedSignature = sign(signingInput);

        // Comparación en tiempo constante para no filtrar información por timing attacks.
        boolean signatureOk = MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.UTF_8),
                parts[2].getBytes(StandardCharsets.UTF_8));
        if (!signatureOk) {
            return Optional.empty();
        }

        String payloadJson;
        try {
            payloadJson = new String(B64_DEC.decode(parts[1]), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return Optional.empty(); // Base64 inválido -> token corrupto
        }

        Long exp = extractLong(payloadJson, EXP_PATTERN);
        if (exp == null || Instant.now().getEpochSecond() > exp) {
            return Optional.empty(); // expirado (o sin exp, que tratamos como inválido)
        }

        String subject = extractString(payloadJson, SUB_PATTERN);
        return Optional.ofNullable(subject);
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGO);
            mac.init(new SecretKeySpec(SECRET, HMAC_ALGO));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return B64_ENC.encodeToString(raw);
        } catch (Exception e) {
            throw new IllegalStateException("no se pudo firmar el token JWT", e);
        }
    }

    // Parsing minimalista: alcanza porque el payload lo generamos nosotros mismos, con un
    // formato fijo y controlado (no es un parser JSON de propósito general).
    private String extractString(String json, Pattern pattern) {
        Matcher matcher = pattern.matcher(json);
        return matcher.find() ? matcher.group(1) : null;
    }

    private Long extractLong(String json, Pattern pattern) {
        Matcher matcher = pattern.matcher(json);
        return matcher.find() ? Long.parseLong(matcher.group(1)) : null;
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
