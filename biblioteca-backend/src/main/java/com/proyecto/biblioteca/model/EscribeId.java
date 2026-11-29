package com.proyecto.biblioteca.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class EscribeId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer coda;
    private Integer codt;

    public EscribeId() {
    }

    public EscribeId(Integer coda, Integer codt) {
        this.coda = coda;
        this.codt = codt;
    }

    public Integer getCoda() {
        return coda;
    }

    public void setCoda(Integer coda) {
        this.coda = coda;
    }

    public Integer getCodt() {
        return codt;
    }

    public void setCodt(Integer codt) {
        this.codt = codt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EscribeId)) return false;
        EscribeId that = (EscribeId) o;
        return Objects.equals(coda, that.coda)
                && Objects.equals(codt, that.codt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(coda, codt);
    }
}
