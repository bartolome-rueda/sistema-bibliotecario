package com.proyecto.biblioteca.model;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "ESCRIBEN")
public class Escribe {

    @EmbeddedId
    private EscribeId id;

    public Escribe() {
    }

    public Escribe(Integer coda, Integer codt) {
        this.id = new EscribeId(coda, codt);
    }

    public EscribeId getId() {
        return id;
    }

    public void setId(EscribeId id) {
        this.id = id;
    }
}
