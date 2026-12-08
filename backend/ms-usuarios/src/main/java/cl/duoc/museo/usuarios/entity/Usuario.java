package cl.duoc.museo.usuarios.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;
    public String displayName;
    @Column(unique = true)
    public String email;
    public String passwordHash;
    @Enumerated(EnumType.STRING)
    public Role role;
    public int avatar;
    public boolean notifications = true;
    public boolean reduceMotion;
    public String language = "Español";

    public enum Role { CLIENTE, ADMIN, INVESTIGADOR, CURADOR }
}
