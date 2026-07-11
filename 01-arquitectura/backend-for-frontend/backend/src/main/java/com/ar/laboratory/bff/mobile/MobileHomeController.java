package com.ar.laboratory.bff.mobile;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * BFF de la app móvil. Con una sola llamada arma la pantalla "home": saluda al usuario,
 * resume sus pedidos y sugiere productos, agregando datos de tres servicios y devolviendo
 * SOLO lo que la pantalla necesita (a medida del cliente móvil).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class MobileHomeController {

    private final RestClient client;
    private final String base;

    public MobileHomeController(RestClient client,
                                @Value("${bff.self-base-url:http://localhost:8080}") String base) {
        this.client = client;
        this.base = base;
    }

    /** Respuesta a medida de la pantalla home móvil (compacta). */
    public record MobileHome(String greeting, int ordersCount, Map<String, Object> lastOrder, List<String> topPicks) {
    }

    @GetMapping("/bff/mobile/home")
    public MobileHome home(@RequestParam String userId) {
        Map<String, Object> user = getMap(base + "/internal/users/" + userId);
        List<Map<String, Object>> orders = getList(base + "/internal/orders?userId=" + userId);
        List<Map<String, Object>> recs = getList(base + "/internal/recommendations?userId=" + userId);

        String greeting = "Hola, " + user.getOrDefault("name", "usuario") + "!";
        Map<String, Object> last = orders.isEmpty() ? Map.of() : orders.get(0);
        List<String> topPicks = recs.stream().map(r -> String.valueOf(r.get("name"))).limit(3).toList();

        return new MobileHome(greeting, orders.size(), last, topPicks);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getMap(String uri) {
        Map<String, Object> body = client.get().uri(uri).retrieve().body(Map.class);
        return body != null ? body : Map.of();
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> getList(String uri) {
        List<Map<String, Object>> body = client.get().uri(uri).retrieve().body(List.class);
        return body != null ? body : List.of();
    }
}
