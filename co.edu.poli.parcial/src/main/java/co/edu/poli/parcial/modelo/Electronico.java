package co.edu.poli.parcial.modelo;

import java.io.Serializable;

public class Electronico extends Producto implements Serializable {
    private static final long serialVersionUID = 2L;
    private String marca;
    private String modelo;
    private int garantiaMeses;
    
    public Electronico(String id, String nombre, double precio, int stock, 
                      Proveedor proveedor, String marca, String modelo, int garantiaMeses) {
        super(id, nombre, precio, stock, proveedor);
        this.marca = marca;
        this.modelo = modelo;
        this.garantiaMeses = garantiaMeses;
    }
    
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    
    public int getGarantiaMeses() { return garantiaMeses; }
    public void setGarantiaMeses(int garantiaMeses) { this.garantiaMeses = garantiaMeses; }
    
    @Override
    public String getTipo() {
        return "Electrónico";
    }
    
    @Override
    public String toString() {
        return super.toString() + String.format(", Marca: %s, Modelo: %s, Garantía: %d meses", marca, modelo, garantiaMeses);
    }
}