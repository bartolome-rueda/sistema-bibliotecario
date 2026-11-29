package com.proyecto.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "ROLES")
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CODR")
    private Integer codr;

    @Column(name = "NOMBRE", length = 60, nullable = false)
    private String nombre;

    @Column(name = "ESTADO", nullable = false)
    private Integer estado;

    public Rol() {
    }

    public Integer getCodr() {
        return codr;
    }

    public void setCodr(Integer codr) {
        this.codr = codr;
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