package com.proyecto.biblioteca.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
public class RolMenuId implements Serializable {

	private static final long serialVersionUID = 1L;
	private Integer codr;
    private Integer codm;

    public RolMenuId() {
    }

    public RolMenuId(Integer codr, Integer codm) {
        this.codr = codr;
        this.codm = codm;
    }

    public Integer getCodr() {
        return codr;
    }

    public void setCodr(Integer codr) {
        this.codr = codr;
    }

    public Integer getCodm() {
        return codm;
    }

    public void setCodm(Integer codm) {
        this.codm = codm;
    }
}