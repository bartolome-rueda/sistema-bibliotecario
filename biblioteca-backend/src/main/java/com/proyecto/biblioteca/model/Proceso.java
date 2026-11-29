package com.proyecto.biblioteca.model;

import jakarta.persistence.*;

@Entity
@Table(name = "PROCESOS")
public class Proceso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CODP")
    private Integer codp;

    @Column(name = "NOMBRE")
    private String nombre;

    @Column(name = "ENLACE")
    private String enlace;

    @Column(name = "ESTADO")
    private Integer estado;

    public Proceso() {
    }

    public Integer getCodp() {
        return codp;
    }

    public void setCodp(Integer codp) {
        this.codp = codp;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEnlace() {
        return enlace;
    }

    public void setEnlace(String enlace) {
        this.enlace = enlace;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }
}