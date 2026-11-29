package com.proyecto.biblioteca.model;

import jakarta.persistence.*;

@Entity
@Table(name = "ROlME")
public class RolMenu {

    @EmbeddedId
    private RolMenuId id;

    public RolMenu() {
    }

    public RolMenuId getId() {
        return id;
    }

    public void setId(RolMenuId id) {
        this.id = id;
    }
}