package co.edu.poli.parcial.servicios;

import java.util.ArrayList;
import java.util.List;
import java.io.*;
import co.edu.poli.parcial.modelo.*;

public class ImplementacionCRUD implements OperacionCRUD<Producto> {
    private List<Producto> productos;
    private static final String ARCHIVO_PRODUCTOS = "productos.dat";
    
    public ImplementacionCRUD() {
        this.productos = new ArrayList<>();
        cargarDesdeArchivo();
        
        if (productos.isEmpty()) {
            System.out.println("Sistema iniciado. No hay productos cargados.");
        } else {
            System.out.println("Sistema iniciado. Productos cargados: " + productos.size());
        }
    }
    
    @Override
    public void crear(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }
        
        if (leer(producto.getId()) != null) {
            throw new IllegalArgumentException("Ya existe un producto con el ID: " + producto.getId());
        }
        
        productos.add(producto);
        guardarEnArchivo();
        System.out.println("Producto creado: " + producto.getNombre());
    }
    
    @Override
    public Producto leer(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        
        for (Producto producto : productos) {
            if (producto.getId().equals(id.trim())) {
                return producto;
            }
        }
        return null;
    }
    
    @Override
    public void actualizar(Producto productoActualizado) {
        if (productoActualizado == null) {
            throw new IllegalArgumentException("El producto actualizado no puede ser nulo");
        }
        
        boolean encontrado = false;
        for (int i = 0; i < productos.size(); i++) {
            if (productos.get(i).getId().equals(productoActualizado.getId())) {
                productos.set(i, productoActualizado);
                guardarEnArchivo();
                System.out.println("Producto actualizado: " + productoActualizado.getNombre());
                encontrado = true;
                break;
            }
        }
        
        if (!encontrado) {
            throw new IllegalArgumentException("No se encontró el producto con ID: " + productoActualizado.getId());
        }
    }
    
    @Override
    public void eliminar(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID no puede estar vacío");
        }
        
        Producto productoEliminar = leer(id);
        if (productoEliminar != null) {
            productos.removeIf(producto -> producto.getId().equals(id.trim()));
            guardarEnArchivo();
            System.out.println("Producto eliminado: " + productoEliminar.getNombre());
        } else {
            throw new IllegalArgumentException("No se encontró el producto con ID: " + id);
        }
    }
    
    @Override
    public List<Producto> listarTodos() {
        return new ArrayList<>(productos);
    }
    
    @SuppressWarnings("unchecked")
    private void cargarDesdeArchivo() {
        File archivo = new File(ARCHIVO_PRODUCTOS);
        if (!archivo.exists()) {
            System.out.println("Archivo de datos no encontrado. Se creará uno nuevo al guardar.");
            return;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
            Object data = ois.readObject();
            if (data instanceof List) {
                productos = (List<Producto>) data;
                System.out.println("Datos cargados correctamente: " + productos.size() + " productos");
            }
        } catch (FileNotFoundException e) {
            System.out.println("Archivo no encontrado: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Error de E/S al cargar: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("Error de clase al cargar: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error inesperado al cargar: " + e.getMessage());
        }
    }
    
    private void guardarEnArchivo() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO_PRODUCTOS))) {
            oos.writeObject(productos);
            System.out.println("Datos guardados: " + productos.size() + " productos");
        } catch (IOException e) {
            System.err.println("ERROR CRÍTICO: No se pudieron guardar los datos: " + e.getMessage());
            throw new RuntimeException("Error al guardar datos", e);
        }
    }
}