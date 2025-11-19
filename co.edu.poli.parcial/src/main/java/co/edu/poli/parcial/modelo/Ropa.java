package co.edu.poli.parcial.modelo;

import java.io.Serializable;

public class Ropa extends Producto implements Serializable {
    private static final long serialVersionUID = 3L;
    private String talla;
    private String color;
    private String material;
    
    public Ropa(String id, String nombre, double precio, int stock, 
               Proveedor proveedor, String talla, String color, String material) {
        super(id, nombre, precio, stock, proveedor);
        this.talla = talla;
        this.color = color;
        this.material = material;
    }
    
    public String getTalla() { return talla; }
    public void setTalla(String talla) { this.talla = talla; }
    
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    
    @Override
    public String getTipo() {
        return "Ropa";
    }
    
    @Override
    public String toString() {
        return super.toString() + String.format(", Talla: %s, Color: %s, Material: %s", talla, color, material);
    }
}