package com.proyecto.biblioteca.dto;

public class LoginResponse {

    private String mensaje;
    private String user;
    private String login;
    private Integer cedula;
    private Integer codper;
    private String fecha;
    private String token;

    public LoginResponse() {
    }
    public LoginResponse(
            String mensaje,
            String user,
            String login,
            Integer cedula,
            Integer codper,
            String fecha,
            String token) {

        this.mensaje = mensaje;
        this.user = user;
        this.login = login;
        this.cedula = cedula;
        this.codper = codper;
        this.fecha = fecha;
        this.token = token;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public Integer getCedula() {
        return cedula;
    }

    public void setCedula(Integer cedula) {
        this.cedula = cedula;
    }

    public Integer getCodper() {
        return codper;
    }

    public void setCodper(Integer codper) {
        this.codper = codper;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}