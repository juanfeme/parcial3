package co.edu.poli.parcial.controladores;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleStringProperty;
import co.edu.poli.parcial.modelo.*;
import co.edu.poli.parcial.servicios.ImplementacionCRUD;
import co.edu.poli.parcial.servicios.OperacionCRUD;

public class Controlador {
    

    @FXML private TextField txtId, txtNombre, txtPrecio, txtStock;
    @FXML private TextField txtMarca, txtModelo, txtGarantia;
    @FXML private TextField txtTalla, txtColor, txtMaterial;
    

    @FXML private TextField txtProvId, txtProvNombre, txtProvTelefono, txtProvEmail;
    

    @FXML private ComboBox<String> comboTipoProducto;
    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, String> colId, colNombre, colTipo;
    @FXML private TableColumn<Producto, String> colPrecio;
    @FXML private TableColumn<Producto, String> colStock;
    @FXML private TableColumn<Producto, String> colProveedor;
    

    private OperacionCRUD<Producto> crudService;
    private ObservableList<Producto> listaProductos;
    
    public Controlador() {
        this.crudService = new ImplementacionCRUD();
        this.listaProductos = FXCollections.observableArrayList();
    }
    
    @FXML
    public void initialize() {
        try {
            comboTipoProducto.getItems().addAll("Electrónico", "Ropa");
            
            configurarColumnasTabla();
            
            actualizarTabla();
            
            tablaProductos.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> mostrarDetallesProducto(newValue)
            );
            
        } catch (Exception e) {
            mostrarAlerta("Error", "Error al inicializar la interfaz: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    private void configurarColumnasTabla() {
        try {
            colId.setCellValueFactory(cellData -> 
                new SimpleStringProperty(cellData.getValue().getId()));
            
            colNombre.setCellValueFactory(cellData -> 
                new SimpleStringProperty(cellData.getValue().getNombre()));
            
            colTipo.setCellValueFactory(cellData -> 
                new SimpleStringProperty(cellData.getValue().getTipo()));
            
            colPrecio.setCellValueFactory(cellData -> 
                new SimpleStringProperty(String.format("$%,.2f", cellData.getValue().getPrecio())));
            
            colStock.setCellValueFactory(cellData -> 
                new SimpleStringProperty(String.valueOf(cellData.getValue().getStock())));
            
            colProveedor.setCellValueFactory(cellData -> {
                Proveedor prov = cellData.getValue().getProveedor();
                return new SimpleStringProperty(prov != null ? prov.getNombre() : "Sin proveedor");
            });
            
            tablaProductos.setItems(listaProductos);
            
        } catch (Exception e) {
            System.err.println("Error al configurar tabla: " + e.getMessage());
        }
    }
    
    private void mostrarDetallesProducto(Producto producto) {
        if (producto != null) {
            try {
                txtId.setText(producto.getId());
                txtNombre.setText(producto.getNombre());
                txtPrecio.setText(String.valueOf(producto.getPrecio()));
                txtStock.setText(String.valueOf(producto.getStock()));
                
                Proveedor prov = producto.getProveedor();
                if (prov != null) {
                    txtProvId.setText(prov.getId());
                    txtProvNombre.setText(prov.getNombre());
                    txtProvTelefono.setText(prov.getTelefono());
                    txtProvEmail.setText(prov.getEmail());
                }
                
                if (producto instanceof Electronico) {
                    Electronico electronico = (Electronico) producto;
                    comboTipoProducto.setValue("Electrónico");
                    txtMarca.setText(electronico.getMarca());
                    txtModelo.setText(electronico.getModelo());
                    txtGarantia.setText(String.valueOf(electronico.getGarantiaMeses()));
                    
                    limpiarCamposRopa();
                } else if (producto instanceof Ropa) {
                    Ropa ropa = (Ropa) producto;
                    comboTipoProducto.setValue("Ropa");
                    txtTalla.setText(ropa.getTalla());
                    txtColor.setText(ropa.getColor());
                    txtMaterial.setText(ropa.getMaterial());
                    
                    limpiarCamposElectronico();
                }
            } catch (Exception e) {
                mostrarAlerta("Error", "Error al mostrar detalles: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }
    
    @FXML
    private void handleCrearProducto() {
        try {
            if (!validarCamposBasicos()) {
                mostrarAlerta("Error", "Complete todos los campos básicos del producto", Alert.AlertType.ERROR);
                return;
            }
            
            if (!validarCamposEspecificos()) {
                return;
            }
            
            if (crudService.leer(txtId.getText().trim()) != null) {
                mostrarAlerta("Error", "Ya existe un producto con el ID: " + txtId.getText(), Alert.AlertType.ERROR);
                return;
            }
            
            Proveedor proveedor = crearProveedor();
            if (proveedor == null) return;
            
            Producto producto = crearProducto(proveedor);
            if (producto == null) return;
            
            crudService.crear(producto);
            actualizarTabla();
            limpiarCampos();
            
            mostrarAlerta("Éxito", "Producto creado y guardado exitosamente", Alert.AlertType.INFORMATION);
            
        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Error en formato numérico: " + e.getMessage(), Alert.AlertType.ERROR);
        } catch (IllegalArgumentException e) {
            mostrarAlerta("Error", e.getMessage(), Alert.AlertType.ERROR);
        } catch (Exception e) {
            mostrarAlerta("Error", "Error inesperado al crear producto: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void handleActualizarProducto() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Advertencia", "Seleccione un producto de la tabla para actualizar", Alert.AlertType.WARNING);
            return;
        }
        
        try {
            if (!validarCamposBasicos()) {
                mostrarAlerta("Error", "Complete todos los campos básicos del producto", Alert.AlertType.ERROR);
                return;
            }
            
            if (!validarCamposEspecificos()) {
                return;
            }
            
            seleccionado.setNombre(txtNombre.getText().trim());
            seleccionado.setPrecio(parseDouble(txtPrecio.getText().trim()));
            seleccionado.setStock(parseInt(txtStock.getText().trim()));
            
            Proveedor proveedor = crearProveedor();
            if (proveedor == null) return;
            seleccionado.setProveedor(proveedor);
            
            if (seleccionado instanceof Electronico) {
                Electronico electronico = (Electronico) seleccionado;
                electronico.setMarca(txtMarca.getText().trim());
                electronico.setModelo(txtModelo.getText().trim());
                electronico.setGarantiaMeses(parseInt(txtGarantia.getText().trim()));
            } else if (seleccionado instanceof Ropa) {
                Ropa ropa = (Ropa) seleccionado;
                ropa.setTalla(txtTalla.getText().trim());
                ropa.setColor(txtColor.getText().trim());
                ropa.setMaterial(txtMaterial.getText().trim());
            }
            
            crudService.actualizar(seleccionado);
            actualizarTabla();
            
            mostrarAlerta("Éxito", "Producto actualizado exitosamente", Alert.AlertType.INFORMATION);
            
        } catch (Exception e) {
            mostrarAlerta("Error", "Error al actualizar producto: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void handleEliminarProducto() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Advertencia", "Seleccione un producto de la tabla para eliminar", Alert.AlertType.WARNING);
            return;
        }
        
        try {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar Eliminación");
            confirmacion.setHeaderText("¿Está seguro de eliminar este producto?");
            confirmacion.setContentText("Producto: " + seleccionado.getNombre() + "\nID: " + seleccionado.getId());
            
            confirmacion.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    crudService.eliminar(seleccionado.getId());
                    actualizarTabla();
                    limpiarCampos();
                    mostrarAlerta("Éxito", "Producto eliminado exitosamente", Alert.AlertType.INFORMATION);
                }
            });
            
        } catch (Exception e) {
            mostrarAlerta("Error", "Error al eliminar producto: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void handleLimpiarCampos() {
        limpiarCampos();
        tablaProductos.getSelectionModel().clearSelection();
    }
    
    private boolean validarCamposBasicos() {
        return !txtId.getText().trim().isEmpty() && 
               !txtNombre.getText().trim().isEmpty() &&
               !txtPrecio.getText().trim().isEmpty() &&
               !txtStock.getText().trim().isEmpty() &&
               comboTipoProducto.getValue() != null;
    }
    
    private boolean validarCamposEspecificos() {
        String tipo = comboTipoProducto.getValue();
        
        if ("Electrónico".equals(tipo)) {
            if (txtMarca.getText().trim().isEmpty() || 
                txtModelo.getText().trim().isEmpty() || 
                txtGarantia.getText().trim().isEmpty()) {
                mostrarAlerta("Error", "Complete todos los campos del electrónico", Alert.AlertType.ERROR);
                return false;
            }
        } else if ("Ropa".equals(tipo)) {
            if (txtTalla.getText().trim().isEmpty() || 
                txtColor.getText().trim().isEmpty() || 
                txtMaterial.getText().trim().isEmpty()) {
                mostrarAlerta("Error", "Complete todos los campos de la ropa", Alert.AlertType.ERROR);
                return false;
            }
        }
        
        return true;
    }
    
    private boolean validarCamposProveedor() {
        return !txtProvId.getText().trim().isEmpty() && 
               !txtProvNombre.getText().trim().isEmpty();
    }
    
    private Proveedor crearProveedor() {
        if (!validarCamposProveedor()) {
            mostrarAlerta("Error", "Complete al menos ID y Nombre del proveedor", Alert.AlertType.ERROR);
            return null;
        }
        
        return new Proveedor(
            txtProvId.getText().trim(),
            txtProvNombre.getText().trim(),
            txtProvTelefono.getText().trim(),
            txtProvEmail.getText().trim()
        );
    }
    
    private Producto crearProducto(Proveedor proveedor) {
        String tipo = comboTipoProducto.getValue();
        String id = txtId.getText().trim();
        String nombre = txtNombre.getText().trim();
        double precio = parseDouble(txtPrecio.getText().trim());
        int stock = parseInt(txtStock.getText().trim());
        
        if ("Electrónico".equals(tipo)) {
            return new Electronico(
                id, nombre, precio, stock, proveedor,
                txtMarca.getText().trim(),
                txtModelo.getText().trim(),
                parseInt(txtGarantia.getText().trim())
            );
        } else {
            return new Ropa(
                id, nombre, precio, stock, proveedor,
                txtTalla.getText().trim(),
                txtColor.getText().trim(),
                txtMaterial.getText().trim()
            );
        }
    }
    
    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Precio debe ser un número válido");
        }
    }
    
    private int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor debe ser un número entero válido");
        }
    }
    
    private void actualizarTabla() {
        try {
            listaProductos.setAll(crudService.listarTodos());
        } catch (Exception e) {
            mostrarAlerta("Error", "Error al actualizar tabla: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    private void limpiarCampos() {
        txtId.clear();
        txtNombre.clear();
        txtPrecio.clear();
        txtStock.clear();
        comboTipoProducto.setValue(null);
        
        limpiarCamposElectronico();
        limpiarCamposRopa();
        
        txtProvId.clear();
        txtProvNombre.clear();
        txtProvTelefono.clear();
        txtProvEmail.clear();
    }
    
    private void limpiarCamposElectronico() {
        txtMarca.clear();
        txtModelo.clear();
        txtGarantia.clear();
    }
    
    private void limpiarCamposRopa() {
        txtTalla.clear();
        txtColor.clear();
        txtMaterial.clear();
    }
    
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}