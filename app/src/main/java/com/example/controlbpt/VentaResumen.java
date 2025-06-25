package com.example.controlbpt;

public class VentaResumen {
    private int id;
    private String fecha;
    private int total;

    public VentaResumen(int id, String fecha, int total) {
        this.id = id;
        this.fecha = fecha;
        this.total = total;
    }

    public int getId() { return id; }
    public String getFecha() { return fecha; }
    public int getTotal() { return total; }
}
