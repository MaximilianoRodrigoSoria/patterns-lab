package com.ar.laboratory.cqrs.api;

import com.ar.laboratory.cqrs.write.Commands;
import com.ar.laboratory.cqrs.write.ProductCommandService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lado COMANDO de la API: solo escribe. Devuelve 202/200 sin la vista; para ver el
 * resultado se consulta el otro lado ({@link ProductQueryController}).
 *
 * <pre>
 *   POST   /api/v1/commands/products                 crea un producto
 *   PATCH  /api/v1/commands/products/{id}/stock      ajusta el stock (delta +/-)
 *   PATCH  /api/v1/commands/products/{id}/price       cambia el precio
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
@RequestMapping("/api/v1/commands/products")
public class ProductCommandController {

    private final ProductCommandService commandService;

    public ProductCommandController(ProductCommandService commandService) {
        this.commandService = commandService;
    }

    @PostMapping
    public ResponseEntity<Dtos.CreatedResponse> create(@RequestBody Dtos.CreateProductRequest req) {
        String id = commandService.handle(new Commands.CreateProduct(req.name(), req.priceCents(), req.stock()));
        return ResponseEntity.accepted().body(new Dtos.CreatedResponse(id));
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<Void> adjustStock(@PathVariable String id, @RequestBody Dtos.AdjustStockRequest req) {
        commandService.handle(new Commands.AdjustStock(id, req.delta()));
        return ResponseEntity.accepted().build();
    }

    @PatchMapping("/{id}/price")
    public ResponseEntity<Void> changePrice(@PathVariable String id, @RequestBody Dtos.ChangePriceRequest req) {
        commandService.handle(new Commands.ChangePrice(id, req.newPriceCents()));
        return ResponseEntity.accepted().build();
    }
}
