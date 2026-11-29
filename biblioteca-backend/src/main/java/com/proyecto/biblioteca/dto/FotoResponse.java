package com.proyecto.biblioteca.dto;

public class FotoResponse {
    private String foto;

    public FotoResponse() {
    }
    public FotoResponse(String foto) {
        this.foto = foto;
    }
    public String getFoto() {
        return foto;
    }
    public void setFoto(String foto) {
        this.foto = foto;
    }
}