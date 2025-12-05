package com.art.elixircaps;

public class CarritoItem {
    private int idCarrito;
    private String nombre;
    private int imagen;    // resource id
    private String precio; // "$15.000" formato string (mejor mantener string)
    private int cantidad;

    public CarritoItem(int idCarrito, String nombre, int imagen, String precio, int cantidad) {
        this.idCarrito = idCarrito;
        this.nombre = nombre;
        this.imagen = imagen;
        this.precio = precio;
        this.cantidad = cantidad;
    }

    public int getIdCarrito() { return idCarrito; }
    public String getNombre() { return nombre; }
    public int getImagen() { return imagen; }
    public String getPrecio() { return precio; }
    public int getCantidad() { return cantidad; }

    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}
