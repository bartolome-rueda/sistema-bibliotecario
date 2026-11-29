package com.proyecto.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "DATOS")
public class Dato {
    @Id
    @Column(name = "CI")
    private Integer ci;
    @Column(name = "CODPER", nullable = false)
    private Integer codper;
    public Dato() {
    }
    public Integer getCi() {
        return ci;
    }
    public void setCi(Integer ci) {
        this.ci = ci;
    }
    public Integer getCodper() {
        return codper;
    }
    public void setCodper(Integer codper) {
        this.codper = codper;
    }
}