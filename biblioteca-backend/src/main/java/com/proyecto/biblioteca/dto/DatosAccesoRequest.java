package com.proyecto.biblioteca.dto;

public class DatosAccesoRequest {
    private String login;
    private String password;

    public DatosAccesoRequest() {}
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}