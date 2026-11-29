package com.proyecto.biblioteca.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class TipoTexId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer codt;
    private Integer codtipo;

    public TipoTexId() {
    }

    public TipoTexId(Integer codt, Integer codtipo) {
        this.codt = codt;
        this.codtipo = codtipo;
    }

    public Integer getCodt() {
        return codt;
    }

    public void setCodt(Integer codt) {
        this.codt = codt;
    }

    public Integer getCodtipo() {
        return codtipo;
    }

    public void setCodtipo(Integer codtipo) {
        this.codtipo = codtipo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TipoTexId)) return false;
        TipoTexId that = (TipoTexId) o;
        return Objects.equals(codt, that.codt)
                && Objects.equals(codtipo, that.codtipo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codt, codtipo);
    }
}
