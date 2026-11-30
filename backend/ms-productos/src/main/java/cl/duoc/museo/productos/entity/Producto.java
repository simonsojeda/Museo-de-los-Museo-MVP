package cl.duoc.museo.productos.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "productos")
public class Producto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;
    public String title;
    public String category;
    public String description;
    public int price;
    public int stock;
    public double weightKg;
    public String imageKind;
    public boolean active;
    public boolean deleted;
}
