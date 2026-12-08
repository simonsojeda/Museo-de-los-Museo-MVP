package cl.duoc.museo.productos.dto;

import cl.duoc.museo.productos.entity.Producto;
import cl.duoc.museo.productos.entity.Solicitud;
import jakarta.validation.constraints.*;
import java.util.UUID;

public final class ProductosDto {
    private ProductosDto() {}

    public record ProductInput(
        @NotBlank @Size(min = 3, max = 120) String title,
        @NotBlank @Pattern(regexp = "Libros|Materiales|Cursos|Merchandising|Publicaciones") String category,
        @NotBlank @Size(max = 1500) String description,
        @NotNull @Min(0) @Max(1000000) Integer price,
        @NotNull @Min(0) @Max(100000) Integer stock,
        @NotNull @DecimalMin("0") @DecimalMax("25") Double weightKg,
        @NotBlank @Pattern(regexp = "book|kit|course|merch") String imageKind,
        @NotNull Boolean active
    ) {}

    public record Product(int id, String title, String category, String description, int price, int stock,
                          double weightKg, String imageKind, boolean active) {
        public static Product from(Producto product) {
            return new Product(product.id, product.title, product.category, product.description,
                product.price, product.stock, product.weightKg, product.imageKind, product.active);
        }
    }

    public record Quantity(@NotNull @Min(0) @Max(50) Integer quantity) {}
    public record CartLine(int userId, int productId, int quantity) {}
    public record Checkout(@NotNull Zone zone, @NotNull Boolean express, @NotNull UUID operationId) {}
    public record Enrollment(@NotNull @Positive Integer productId, @NotNull UUID operationId) {}
    public record Status(@NotBlank @Pattern(regexp = "Pendiente|Confirmado|Enviado|Entregado") String status) {}

    public enum Zone {
        METROPOLITANA("Chile - Metropolitana", 3500, 1200),
        REGIONES("Chile - Regiones", 6500, 1200),
        AMERICA("Internacional - América", 18000, 4400),
        EUROPA("Internacional - Europa", 28000, 4400);

        public final String label;
        public final int base;
        public final int perKg;

        Zone(String label, int base, int perKg) {
            this.label = label;
            this.base = base;
            this.perKg = perKg;
        }
    }

    public record Request(int id, int userId, String title, String category, int amount, String status,
                          long createdAt, long updatedAt) {
        public static Request from(Solicitud request) {
            return new Request(request.id, request.userId, request.title, request.category,
                request.amount, request.status, request.createdAt, request.updatedAt);
        }
    }
}
