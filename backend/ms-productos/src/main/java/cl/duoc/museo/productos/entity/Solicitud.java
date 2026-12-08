package cl.duoc.museo.productos.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "solicitudes")
public class Solicitud {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;
    public int userId;
    public String operationId;
    public String title;
    public String category;
    public int amount;
    public String status = "Pendiente";
    public long createdAt = System.currentTimeMillis();
    public long updatedAt = createdAt;

    @ElementCollection
    @CollectionTable(name = "solicitud_lineas", joinColumns = @JoinColumn(name = "request_id"))
    @OrderColumn(name = "line_number")
    public List<Linea> lines = new ArrayList<>();

    @Embeddable
    public record Linea(int productId, String productTitle, int unitPrice, int quantity) {}
}
