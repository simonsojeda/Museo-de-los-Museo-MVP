package cl.duoc.museo.usuarios.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "avisos")
public class Aviso {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;
    public String title;
    public String message;
    public long createdAt = System.currentTimeMillis();
}
