package com.example.controlbpt;

public class Producto {
    private String nombre_producto;
    private String codigo;
    private int cantidad;
    private int valor;

    public Producto() {}

    public Producto(String nombre_producto, String codigo, int cantidad, int valor) {
        this.nombre_producto = nombre_producto;
        this.codigo = codigo;
        this.cantidad = cantidad;
        this.valor = valor;
    }

    public String getNombre_producto() {
        return nombre_producto;
    }

    public void setNombre_producto(String nombre_producto) {
        this.nombre_producto = nombre_producto;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public int getValor() {
        return valor;
    }

    public void setValor(int valor) {
        this.valor = valor;
    }
}





