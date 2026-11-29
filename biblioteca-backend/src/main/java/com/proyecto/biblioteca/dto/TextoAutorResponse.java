package com.proyecto.biblioteca.dto;

public class TextoAutorResponse {

    private Integer coda;
    private String nombreAutor;

    public TextoAutorResponse() {
    }

    public TextoAutorResponse(Integer coda, String nombreAutor) {
        this.coda = coda;
        this.nombreAutor = nombreAutor;
    }

    public Integer getCoda() {
        return coda;
    }

    public void setCoda(Integer coda) {
        this.coda = coda;
    }

    public String getNombreAutor() {
        return nombreAutor;
    }

    public void setNombreAutor(String nombreAutor) {
        this.nombreAutor = nombreAutor;
    }
}
