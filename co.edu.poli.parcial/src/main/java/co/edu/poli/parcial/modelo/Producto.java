package co.edu.poli.parcial.modelo;

import java.io.Serializable;

public abstract class Producto implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String id;
    protected String nombre;
    protected double precio;
    protected int stock;
    protected Proveedor proveedor;
    
    public Producto(String id, String nombre, double precio, int stock, Proveedor proveedor) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
        this.proveedor = proveedor;
    }
    
    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
    
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    
    public Proveedor getProveedor() { return proveedor; }
    public void setProveedor(Proveedor proveedor) { this.proveedor = proveedor; }
    
    public abstract String getTipo();
    
    @Override
    public String toString() {
        return String.format("ID: %s, Nombre: %s, Precio: $%.2f, Stock: %d", 
                           id, nombre, precio, stock);
    }
}