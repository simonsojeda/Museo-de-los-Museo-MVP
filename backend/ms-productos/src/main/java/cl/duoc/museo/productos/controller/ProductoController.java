package cl.duoc.museo.productos.controller;

import cl.duoc.museo.productos.dto.ProductosDto.*;
import cl.duoc.museo.productos.service.ProductoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductoController {
    private final ProductoService products;

    public ProductoController(ProductoService products) {
        this.products = products;
    }

    @GetMapping
    List<Product> list() {
        return products.list(false);
    }

    @GetMapping("/{id}")
    Product product(@PathVariable int id) {
        return products.published(id);
    }

    @GetMapping("/manage")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    List<Product> manage() {
        return products.list(true);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    Product create(@Valid @RequestBody ProductInput input) {
        return products.save(null, input);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    Product update(@PathVariable int id, @Valid @RequestBody ProductInput input) {
        return products.save(id, input);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    void remove(@PathVariable int id) {
        products.remove(id);
    }
}
