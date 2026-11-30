package cl.duoc.museo.productos.entity;

import jakarta.persistence.*;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "carritos")
public class Carrito {
    @Id
    public Integer userId;

    @ElementCollection
    @CollectionTable(name = "carrito_lineas", joinColumns = @JoinColumn(name = "user_id"))
    @MapKeyColumn(name = "product_id")
    @Column(name = "quantity")
    public Map<Integer, Integer> lines = new HashMap<>();
}
