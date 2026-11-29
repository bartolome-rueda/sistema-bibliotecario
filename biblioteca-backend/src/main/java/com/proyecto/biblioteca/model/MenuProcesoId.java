package com.proyecto.biblioteca.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
public class MenuProcesoId implements Serializable {

	private static final long serialVersionUID = 1L;
	private Integer codm;
    private Integer codp;

    public MenuProcesoId() {
    }

    public MenuProcesoId(Integer codm, Integer codp) {
        this.codm = codm;
        this.codp = codp;
    }

    public Integer getCodm() {
        return codm;
    }

    public void setCodm(Integer codm) {
        this.codm = codm;
    }

    public Integer getCodp() {
        return codp;
    }

    public void setCodp(Integer codp) {
        this.codp = codp;
    }
}