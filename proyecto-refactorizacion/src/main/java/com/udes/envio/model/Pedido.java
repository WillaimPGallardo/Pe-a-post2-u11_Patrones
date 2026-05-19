package com.udes.envio.model;

/**
 * Modelo que representa un pedido en el sistema.
 */
public class Pedido {

    private double total;
    private String descripcion;

    public Pedido() {
    }

    public Pedido(double total, String descripcion) {
        this.total = total;
        this.descripcion = descripcion;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
