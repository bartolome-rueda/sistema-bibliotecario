package com.proyecto.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


@Entity
@Table(name = "EJEMPLARES")
public class Ejemplar {

    @Id
    @Column(name = "CODINV")
    private Integer codinv;

    @Column(name = "DISPONIBLE", nullable = false)
    private Integer disponible;

    @Column(name = "ESTADO", nullable = false)
    private Integer estado;

    @Column(name = "CODT", nullable = false)
    private Integer codt;

    @Column(name = "PER_RESP", length = 15, nullable = false)
    private String perResp;

    @Column(name = "PER_ANULA", length = 15)
    private String perAnula;

    public Ejemplar() {
    }

    public Integer getCodinv() {
        return codinv;
    }

    public void setCodinv(Integer codinv) {
        this.codinv = codinv;
    }

    public Integer getDisponible() {
        return disponible;
    }

    public void setDisponible(Integer disponible) {
        this.disponible = disponible;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }

    public Integer getCodt() {
        return codt;
    }

    public void setCodt(Integer codt) {
        this.codt = codt;
    }

    public String getPerResp() {
        return perResp;
    }

    public void setPerResp(String perResp) {
        this.perResp = perResp;
    }

    public String getPerAnula() {
        return perAnula;
    }

    public void setPerAnula(String perAnula) {
        this.perAnula = perAnula;
    }
}
