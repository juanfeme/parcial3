package co.edu.poli.parcial.servicios;

import java.util.ArrayList;
import java.util.List;
import co.edu.poli.parcial.modelo.Producto;
import co.edu.poli.parcial.modelo.Proveedor;
import co.edu.poli.parcial.modelo.Electronico;
import co.edu.poli.parcial.modelo.Ropa;

public class ImplementacionCRUD implements OperacionCRUD<Producto> {
    private List<Producto> productos;
    
    public ImplementacionCRUD() {
        this.productos = new ArrayList<>();
        cargarDatosEjemplo();
    }
    
    @Override
    public void crear(Producto producto) {
        productos.add(producto);
    }
    
    @Override
    public Producto leer(String id) {
        for (Producto producto : productos) {
            if (producto.getId().equals(id)) {
                return producto;
            }
        }
        return null;
    }
    
    @Override
    public void actualizar(Producto productoActualizado) {
        for (int i = 0; i < productos.size(); i++) {
            if (productos.get(i).getId().equals(productoActualizado.getId())) {
                productos.set(i, productoActualizado);
                break;
            }
        }
    }
    
    @Override
    public void eliminar(String id) {
        productos.removeIf(producto -> producto.getId().equals(id));
    }
    
    @Override
    public List<Producto> listarTodos() {
        return new ArrayList<>(productos);
    }
    
    private void cargarDatosEjemplo() {
        Proveedor prov1 = new Proveedor("P1", "TecnoImport", "1234567", "contacto@tecnoimport.com");
        Proveedor prov2 = new Proveedor("P2", "ModaExpress", "7654321", "info@modaexpress.com");
        
        productos.add(new Electronico("E1", "Laptop Gamer", 2500000, 10, prov1, "ASUS", "ROG Strix", 24));
        productos.add(new Electronico("E2", "Smartphone", 1500000, 15, prov1, "Samsung", "Galaxy S23", 12));
        productos.add(new Ropa("R1", "Camiseta Polo", 85000, 50, prov2, "M", "Azul", "Algodón"));
        productos.add(new Ropa("R2", "Jeans", 120000, 30, prov2, "32", "Negro", "Denim"));
    }
}