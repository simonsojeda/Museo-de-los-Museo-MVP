package cl.duoc.museo.productos.controller;

import cl.duoc.museo.productos.dto.ProductosDto.*;
import cl.duoc.museo.productos.service.CompraService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
public class CompraController {
    private final CompraService purchases;

    public CompraController(CompraService purchases) {
        this.purchases = purchases;
    }

    @GetMapping("/cart")
    @PreAuthorize("hasRole('CLIENTE')")
    List<CartLine> cart(@AuthenticationPrincipal Jwt user) {
        return purchases.cart(id(user));
    }

    @PutMapping("/cart/{productId}")
    @PreAuthorize("hasRole('CLIENTE')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void quantity(@AuthenticationPrincipal Jwt user, @PathVariable int productId, @Valid @RequestBody Quantity input) {
        purchases.setQuantity(id(user), productId, input.quantity());
    }

    @PostMapping("/requests/checkout")
    @PreAuthorize("hasRole('CLIENTE')")
    @ResponseStatus(HttpStatus.CREATED)
    Request checkout(@AuthenticationPrincipal Jwt user, @Valid @RequestBody Checkout input) {
        return purchases.checkout(id(user), input);
    }

    @PostMapping("/requests/enrollments")
    @PreAuthorize("hasRole('CLIENTE')")
    @ResponseStatus(HttpStatus.CREATED)
    Request enroll(@AuthenticationPrincipal Jwt user, @Valid @RequestBody Enrollment input) {
        return purchases.enroll(id(user), input);
    }

    @GetMapping("/requests")
    List<Request> list(@AuthenticationPrincipal Jwt user) {
        return purchases.requests(id(user), "ADMIN".equals(user.getClaimAsString("role")));
    }

    @PatchMapping("/requests/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    Request status(@PathVariable int id, @Valid @RequestBody Status input) {
        return purchases.status(id, input);
    }

    private int id(Jwt user) {
        return Integer.parseInt(user.getSubject());
    }
}
