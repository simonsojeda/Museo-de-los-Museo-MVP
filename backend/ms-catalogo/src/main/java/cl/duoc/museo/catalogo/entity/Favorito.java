package cl.duoc.museo.catalogo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "favoritos")
public class Favorito {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;
    public int userId;
    public int museumId;
}
