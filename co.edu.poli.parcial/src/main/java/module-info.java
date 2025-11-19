module co.edu.poli.parcial {
    requires javafx.controls;
    requires javafx.fxml;
    
    opens co.edu.poli.parcial.controladores to javafx.fxml;
    opens corte3.co.edu.poli.parcial.vista to javafx.fxml;
    
    exports co.edu.poli.parcial.controladores;
    exports corte3.co.edu.poli.parcial.vista;
    exports co.edu.poli.parcial.modelo;
    exports co.edu.poli.parcial.servicios;
}