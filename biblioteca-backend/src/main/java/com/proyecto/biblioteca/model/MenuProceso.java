package com.proyecto.biblioteca.model;

import jakarta.persistence.*;

@Entity
@Table(name = "MEPRO")
public class MenuProceso {

    @EmbeddedId
    private MenuProcesoId id;

    public MenuProceso() {
    }

    public MenuProcesoId getId() {
        return id;
    }

    public void setId(MenuProcesoId id) {
        this.id = id;
    }
}