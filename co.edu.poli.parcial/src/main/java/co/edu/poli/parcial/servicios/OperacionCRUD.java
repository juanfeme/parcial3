package co.edu.poli.parcial.servicios;

import java.util.List;
import co.edu.poli.parcial.modelo.Producto;

public interface OperacionCRUD<T> {
    void crear(T item);
    T leer(String id);
    void actualizar(T item);
    void eliminar(String id);
    List<T> listarTodos();
}