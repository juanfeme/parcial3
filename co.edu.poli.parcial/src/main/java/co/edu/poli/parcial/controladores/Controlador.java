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
        // Configurar combo box
        comboTipoProducto.getItems().addAll("Electrónico", "Ropa");
        
        // Configurar tabla
        configurarColumnasTabla();
        
        tablaProductos.setItems(listaProductos);
        actualizarTabla();
        
        // Listener para cuando seleccionen un producto en la tabla
        tablaProductos.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> mostrarDetallesProducto(newValue)
        );
    }
    
    private void configurarColumnasTabla() {
        // Columna ID
        colId.setCellValueFactory(cellData -> {
            Producto producto = cellData.getValue();
            return new SimpleStringProperty(producto.getId());
        });
        
        // Columna Nombre
        colNombre.setCellValueFactory(cellData -> {
            Producto producto = cellData.getValue();
            return new SimpleStringProperty(producto.getNombre());
        });
        
        // Columna Tipo
        colTipo.setCellValueFactory(cellData -> {
            Producto producto = cellData.getValue();
            return new SimpleStringProperty(producto.getTipo());
        });
        
        // Columna Precio
        colPrecio.setCellValueFactory(cellData -> {
            Producto producto = cellData.getValue();
            return new SimpleStringProperty(String.format("$%,.2f", producto.getPrecio()));
        });
        
        // Columna Stock
        colStock.setCellValueFactory(cellData -> {
            Producto producto = cellData.getValue();
            return new SimpleStringProperty(String.valueOf(producto.getStock()));
        });
        
        // Columna Proveedor
        colProveedor.setCellValueFactory(cellData -> {
            Producto producto = cellData.getValue();
            Proveedor prov = producto.getProveedor();
            String nombreProveedor = (prov != null) ? prov.getNombre() : "Sin proveedor";
            return new SimpleStringProperty(nombreProveedor);
        });
    }
    
    private void mostrarDetallesProducto(Producto producto) {
        if (producto != null) {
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
            } else if (producto instanceof Ropa) {
                Ropa ropa = (Ropa) producto;
                comboTipoProducto.setValue("Ropa");
                txtTalla.setText(ropa.getTalla());
                txtColor.setText(ropa.getColor());
                txtMaterial.setText(ropa.getMaterial());
            }
        }
    }
    
    @FXML
    private void handleCrearProducto() {
        try {
            if (!validarCampos()) {
                mostrarAlerta("Error", "Por favor complete todos los campos requeridos", Alert.AlertType.ERROR);
                return;
            }
            
            Proveedor proveedor = new Proveedor(
                txtProvId.getText(),
                txtProvNombre.getText(),
                txtProvTelefono.getText(),
                txtProvEmail.getText()
            );
            
            Producto producto;
            String tipo = comboTipoProducto.getValue();
            
            if ("Electrónico".equals(tipo)) {
                producto = new Electronico(
                    txtId.getText(), 
                    txtNombre.getText(),
                    Double.parseDouble(txtPrecio.getText()),
                    Integer.parseInt(txtStock.getText()),
                    proveedor, 
                    txtMarca.getText(), 
                    txtModelo.getText(),
                    Integer.parseInt(txtGarantia.getText())
                );
            } else {
                producto = new Ropa(
                    txtId.getText(), 
                    txtNombre.getText(),
                    Double.parseDouble(txtPrecio.getText()),
                    Integer.parseInt(txtStock.getText()),
                    proveedor, 
                    txtTalla.getText(), 
                    txtColor.getText(),
                    txtMaterial.getText()
                );
            }
            
            crudService.crear(producto);
            actualizarTabla();
            limpiarCampos();
            mostrarAlerta("Éxito", "Producto creado correctamente", Alert.AlertType.INFORMATION);
            
        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Formato numérico inválido: " + e.getMessage(), Alert.AlertType.ERROR);
        } catch (Exception e) {
            mostrarAlerta("Error", "Error al crear producto: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void handleActualizarProducto() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            try {
                // Actualizar los datos del producto seleccionado
                seleccionado.setNombre(txtNombre.getText());
                seleccionado.setPrecio(Double.parseDouble(txtPrecio.getText()));
                seleccionado.setStock(Integer.parseInt(txtStock.getText()));
                
                Proveedor proveedor = new Proveedor(
                    txtProvId.getText(),
                    txtProvNombre.getText(),
                    txtProvTelefono.getText(),
                    txtProvEmail.getText()
                );
                seleccionado.setProveedor(proveedor);
                
                // Actualizar campos específicos según el tipo
                if (seleccionado instanceof Electronico) {
                    Electronico electronico = (Electronico) seleccionado;
                    electronico.setMarca(txtMarca.getText());
                    electronico.setModelo(txtModelo.getText());
                    electronico.setGarantiaMeses(Integer.parseInt(txtGarantia.getText()));
                } else if (seleccionado instanceof Ropa) {
                    Ropa ropa = (Ropa) seleccionado;
                    ropa.setTalla(txtTalla.getText());
                    ropa.setColor(txtColor.getText());
                    ropa.setMaterial(txtMaterial.getText());
                }
                
                crudService.actualizar(seleccionado);
                actualizarTabla();
                mostrarAlerta("Éxito", "Producto actualizado correctamente", Alert.AlertType.INFORMATION);
                
            } catch (Exception e) {
                mostrarAlerta("Error", "Error al actualizar: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        } else {
            mostrarAlerta("Error", "Seleccione un producto para actualizar", Alert.AlertType.WARNING);
        }
    }
    
    @FXML
    private void handleEliminarProducto() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar eliminación");
            confirmacion.setHeaderText("¿Está seguro de eliminar el producto?");
            confirmacion.setContentText("Producto: " + seleccionado.getNombre());
            
            if (confirmacion.showAndWait().get() == ButtonType.OK) {
                crudService.eliminar(seleccionado.getId());
                actualizarTabla();
                limpiarCampos();
                mostrarAlerta("Éxito", "Producto eliminado correctamente", Alert.AlertType.INFORMATION);
            }
        } else {
            mostrarAlerta("Error", "Seleccione un producto para eliminar", Alert.AlertType.WARNING);
        }
    }
    
    @FXML
    private void handleLimpiarCampos() {
        limpiarCampos();
        tablaProductos.getSelectionModel().clearSelection();
    }
    
    private boolean validarCampos() {
        return !txtId.getText().isEmpty() && 
               !txtNombre.getText().isEmpty() &&
               !txtPrecio.getText().isEmpty() &&
               !txtStock.getText().isEmpty() &&
               comboTipoProducto.getValue() != null;
    }
    
    private void actualizarTabla() {
        listaProductos.setAll(crudService.listarTodos());
    }
    
    private void limpiarCampos() {
        txtId.clear(); 
        txtNombre.clear(); 
        txtPrecio.clear(); 
        txtStock.clear();
        txtMarca.clear(); 
        txtModelo.clear(); 
        txtGarantia.clear();
        txtTalla.clear(); 
        txtColor.clear(); 
        txtMaterial.clear();
        txtProvId.clear(); 
        txtProvNombre.clear(); 
        txtProvTelefono.clear(); 
        txtProvEmail.clear();
        comboTipoProducto.setValue(null);
    }
    
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}