package com.proyecto.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "TIPOTEX")
public class TipoTex {

    @EmbeddedId
    private TipoTexId id;

    /** Nombre del archivo del texto digital, cuando el Tipo lo requiere (SW = 1). */
    @Column(name = "DOCUM", length = 200)
    private String documento;

    public TipoTex() {
    }

    public TipoTexId getId() {
        return id;
    }

    public void setId(TipoTexId id) {
        this.id = id;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }
}
