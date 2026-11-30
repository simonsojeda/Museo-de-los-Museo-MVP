package cl.duoc.museo.catalogo.dto;

import cl.duoc.museo.catalogo.entity.Museo;
import jakarta.validation.constraints.*;

public final class CatalogoDto {
    private CatalogoDto() {}

    public record MuseumInput(
        @NotBlank @Size(min = 3, max = 120) String name,
        @NotBlank @Size(max = 80) String country,
        @NotBlank @Size(max = 80) String city,
        @NotBlank @Size(max = 1500) String description,
        @NotBlank @Size(max = 120) String project,
        @NotNull @DecimalMin("-90") @DecimalMax("90") Double lat,
        @NotNull @DecimalMin("-180") @DecimalMax("180") Double lon,
        @NotBlank @Size(max = 300) @Pattern(regexp = "^https?://[^\\s]+$") String virtualUrl,
        @NotNull Boolean featured
    ) {}

    public record Museum(int id, String name, String country, String city, String description,
                         String project, double lat, double lon, String virtualUrl, boolean featured) {
        public static Museum from(Museo museum) {
            return new Museum(museum.id, museum.name, museum.country, museum.city, museum.description,
                museum.project, museum.lat, museum.lon, museum.virtualUrl, museum.featured);
        }
    }
    public record Favorite(int userId, int museumId) {}
    public record Product(int id, String title, String category, String description, int price, int stock,
                          double weightKg, String imageKind, boolean active) {}
}
