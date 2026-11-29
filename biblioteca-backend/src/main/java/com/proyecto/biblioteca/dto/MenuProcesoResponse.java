package com.proyecto.biblioteca.dto;

public class MenuProcesoResponse {

    private Integer codm;
    private String nombreMenu;
    private Integer codp;
    private String nombreProceso;
    private String enlace;

    public MenuProcesoResponse() {
    }

    public MenuProcesoResponse(
            Integer codm,
            String nombreMenu,
            Integer codp,
            String nombreProceso,
            String enlace) {

        this.codm = codm;
        this.nombreMenu = nombreMenu;
        this.codp = codp;
        this.nombreProceso = nombreProceso;
        this.enlace = enlace;
    }

    public Integer getCodm() {
        return codm;
    }

    public void setCodm(Integer codm) {
        this.codm = codm;
    }

    public String getNombreMenu() {
        return nombreMenu;
    }

    public void setNombreMenu(String nombreMenu) {
        this.nombreMenu = nombreMenu;
    }

    public Integer getCodp() {
        return codp;
    }

    public void setCodp(Integer codp) {
        this.codp = codp;
    }

    public String getNombreProceso() {
        return nombreProceso;
    }

    public void setNombreProceso(String nombreProceso) {
        this.nombreProceso = nombreProceso;
    }

    public String getEnlace() {
        return enlace;
    }

    public void setEnlace(String enlace) {
        this.enlace = enlace;
    }
}