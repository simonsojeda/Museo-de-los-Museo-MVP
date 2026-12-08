package cl.duoc.museo.catalogo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "museos")
public class Museo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;
    public String name;
    public String country;
    public String city;
    public String description;
    public String project;
    public double lat;
    public double lon;
    public String virtualUrl;
    public boolean featured;
}
