package com.ar.laboratory.webhooks;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Emisor + receptor de webhooks en una sola app.
 *
 * <pre>
 *   POST /emit?event=order.paid   firma el payload y lo POSTea al receptor (/receiver)
 *   POST /receiver                 receptor: verifica la firma HMAC (401 si no coincide)
 *   GET  /received                 lo que el receptor aceptó
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class WebhookController {

    private static final String SIGNATURE_HEADER = "X-Signature";

    private final HmacSigner signer;
    private final RestClient client;
    private final String secret;
    private final String receiverUrl;
    private final List<String> received = new CopyOnWriteArrayList<>();

    public WebhookController(HmacSigner signer, RestClient.Builder builder,
                             @Value("${webhook.secret:s3cr3t}") String secret,
                             @Value("${webhook.receiver-url:http://localhost:8080/receiver}") String receiverUrl) {
        this.signer = signer;
        this.client = builder.build();
        this.secret = secret;
        this.receiverUrl = receiverUrl;
    }

    /** EMISOR: arma el payload, lo firma y lo entrega al receptor. */
    @PostMapping("/emit")
    public Map<String, Object> emit(@RequestParam(defaultValue = "order.paid") String event) {
        String payload = "{\"event\":\"" + event + "\",\"id\":\"EVT-" + System.currentTimeMillis() + "\"}";
        String signature = signer.sign(payload, secret);

        ResponseEntity<String> resp = client.post()
                .uri(receiverUrl)
                .header(SIGNATURE_HEADER, signature)
                .header("Content-Type", "application/json")
                .body(payload)
                .retrieve()
                .toEntity(String.class);

        return Map.of("delivered", resp.getStatusCode().value(), "signature", signature);
    }

    /** RECEPTOR: verifica la firma antes de aceptar el evento. */
    @PostMapping("/receiver")
    public ResponseEntity<Map<String, String>> receive(@RequestBody String payload,
                                                       @RequestHeader(value = SIGNATURE_HEADER, required = false) String signature) {
        if (signature == null || !signer.verify(payload, secret, signature)) {
            return ResponseEntity.status(401).body(Map.of("error", "firma invalida"));
        }
        received.add(payload);
        return ResponseEntity.ok(Map.of("status", "aceptado"));
    }

    @org.springframework.web.bind.annotation.GetMapping("/received")
    public List<String> received() {
        return List.copyOf(received);
    }
}
