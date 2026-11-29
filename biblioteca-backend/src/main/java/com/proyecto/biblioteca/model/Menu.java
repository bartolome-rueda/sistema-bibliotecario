package com.proyecto.biblioteca.model;

import jakarta.persistence.*;

@Entity
@Table(name = "MENUS")
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CODM")
    private Integer codm;

    @Column(name = "NOMBRE")
    private String nombre;

    @Column(name = "ESTADO")
    private Integer estado;

    public Menu() {
    }

    public Integer getCodm() {
        return codm;
    }

    public void setCodm(Integer codm) {
        this.codm = codm;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }
}