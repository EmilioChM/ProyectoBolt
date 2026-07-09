package com.example.controlbpt;

public class Producto {
    private int id; // nuevo campo
    private String nombre_producto;
    private String codigo;
    private int cantidad;
    private int valor;

    // Constructor vacío
    public Producto() {}

    // Constructor sin id (para crear nuevo producto sin id)
    public Producto(String nombre_producto, String codigo, int cantidad, int valor) {
        this.nombre_producto = nombre_producto;
        this.codigo = codigo;
        this.cantidad = cantidad;
        this.valor = valor;
    }

    // Constructor con id (para productos existentes con id)
    public Producto(int id, String nombre_producto, String codigo, int cantidad, int valor) {
        this.id = id;
        this.nombre_producto = nombre_producto;
        this.codigo = codigo;
        this.cantidad = cantidad;
        this.valor = valor;
    }

    // Getters y setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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






