package com.example.controlbpt;

public class Usuario {
    private int id;
    private String username;
    private boolean activo;

    public Usuario(int id, String username, boolean activo) {
        this.id = id;
        this.username = username;
        this.activo = activo;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public boolean isActivo() { return activo; }
}
