package com.proyecto.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@Table(name = "ROLUSU")
@IdClass(RolUsuarioId.class)
public class RolUsuario {

    @Id
    @Column(name = "CODR")
    private Integer codr;

    @Id
    @Column(name = "LOGIN", length = 15)
    private String login;

    public RolUsuario() {
    }

    public Integer getCodr() {
        return codr;
    }

    public void setCodr(Integer codr) {
        this.codr = codr;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }
}