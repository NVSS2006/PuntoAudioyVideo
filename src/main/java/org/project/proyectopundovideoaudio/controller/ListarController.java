package org.project.proyectopundovideoaudio.controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import org.project.proyectopundovideoaudio.config.ConexionBD;
import org.project.proyectopundovideoaudio.dao.EquiposBDDAO;
import org.project.proyectopundovideoaudio.model.Equipos;
import org.project.proyectopundovideoaudio.repository.EquiposRepository;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ListarController {

    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<String> cbEstado;
    @FXML private Button btnRefrescar;

    @FXML private TableView<EquipoFila> tblEquipos;
    @FXML private TableColumn<EquipoFila, String> colCodigo;
    @FXML private TableColumn<EquipoFila, String> colTipo;
    @FXML private TableColumn<EquipoFila, String> colCodigoProveedor;
    @FXML private TableColumn<EquipoFila, String> colProveedor;
    @FXML private TableColumn<EquipoFila, String> colMarca;
    @FXML private TableColumn<EquipoFila, String> colModelo;
    @FXML private TableColumn<EquipoFila, String> colEstado;
    @FXML private TableColumn<EquipoFila, Number> colPrecioVenta;

    @FXML private Button btnLimpiar;
    @FXML private Button btnVolver;

    private final ObservableList<EquipoFila> datosEquipos = FXCollections.observableArrayList();
    private EquiposRepository equiposRepository;

    @FXML
    public void initialize() {
        try {
            Connection conexion = ConexionBD.obtenerConexion();
            this.equiposRepository = new EquiposRepository(new EquiposBDDAO(conexion));
        }catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion",
                    "No se pudo conectar a la base de datos Oracle:\n" + e.getMessage());
        }

        cbTipo.getItems().addAll("Todos", "Parlante", "Televisor");
        cbTipo.setValue("Todos");

        cbEstado.getItems().addAll("Todos", "Recibido", "Disponible", "Vendido");
        cbEstado.setValue("Todos");

        configurarColumnas();
        tblEquipos.setItems(datosEquipos);
        cargarEquipos(cbTipo.getValue(), cbEstado.getValue());
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipo()));
        colCodigoProveedor.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigoProveedor()));
        colProveedor.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getProveedor()));
        colMarca.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMarca()));
        colModelo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getModelo()));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado()));
        colPrecioVenta.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getPrecioVenta()));
    }

    @FXML
    private void onTipoCambiado(ActionEvent event) {cargarEquipos(cbTipo.getValue(), cbEstado.getValue());}
    @FXML
    private void onEstadoCambiado(ActionEvent event) {cargarEquipos(cbTipo.getValue(), cbEstado.getValue());}
    @FXML
    private void onRefrescarButtonClick(ActionEvent event) {cargarEquipos(cbTipo.getValue(), cbEstado.getValue());}

    @FXML
    private void onLimpiarButtonClick(ActionEvent event) {
        cbTipo.setValue("Todos");
        cbEstado.setValue("Todos");
        cargarEquipos("Todos", "Todos");
    }

    @FXML
    private void onVolverButtonClick(ActionEvent event) {
        String rutaMain = "/org/project/proyectopundovideoaudio/view/main-view.fxml";

        try {
            URL fxmlLocation = getClass().getResource(rutaMain);
            if (fxmlLocation == null) {
                mostrarAlerta(Alert.AlertType.ERROR, "Vista no encontrada",
                        "No se encontro main-view.fxml en:\n" + rutaMain);
                return;
            }

            Parent root = FXMLLoader.load(fxmlLocation);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Menu de punto Audio y Video");
            stage.setScene(new Scene(root));
            stage.show();

        }catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al volver",
                    "No se pudo cargar la vista principal:\n" + e.getMessage());
        }
    }

    private void cargarEquipos(String tipo, String estado) {
        datosEquipos.clear();

        if (equiposRepository == null) {
            return;
        }

        try {
            List<Equipos> equipos = equiposRepository.listarEquipos(tipo, estado);
            for (Equipos eq : equipos) {
                String nombreProveedor = resolverNombreProveedor(eq);
                datosEquipos.add(new EquipoFila(
                        eq.getCodigo(),
                        eq.getTipo(),
                        eq.getCodigoProveedor(),
                        nombreProveedor,
                        eq.getMarca(),
                        eq.getModelo(),
                        eq.getEstado(),
                        eq.getPrecioVenta()
                ));
            }
        }catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Filtro invalido", e.getMessage());
        }catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al consultar equipos",
                    "No se pudieron cargar los equipos desde Oracle:\n" + e.getMessage());
        }
    }

    private String resolverNombreProveedor(Equipos eq) {
        if (eq == null) {
            return "";
        }
        if (eq.getProveedor() != null && !eq.getProveedor().isBlank()) {
            return eq.getProveedor().trim();
        }
        if (eq.getProveedorObj() != null && eq.getProveedorObj().getNombre() != null) {
            return eq.getProveedorObj().getNombre().trim();
        }
        return "";
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static class EquipoFila {
        private final String codigo;
        private final String tipo;
        private final String codigoProveedor;
        private final String proveedor;
        private final String marca;
        private final String modelo;
        private final String estado;
        private final int precioVenta;

        public EquipoFila(String codigo, String tipo, String codigoProveedor, String proveedor, String marca, String modelo, String estado, int precioVenta) {
            this.codigo = codigo;
            this.tipo = tipo;
            this.codigoProveedor = codigoProveedor;
            this.proveedor = proveedor;
            this.marca = marca;
            this.modelo = modelo;
            this.estado = estado;
            this.precioVenta = precioVenta;
        }

        public String getCodigo() {return codigo;}
        public String getTipo() {return tipo;}
        public String getCodigoProveedor() {return codigoProveedor;}
        public String getProveedor() {return proveedor;}
        public String getMarca() {return marca;}
        public String getModelo() {return modelo;}
        public String getEstado() {return estado;}
        public int getPrecioVenta() {return precioVenta;}

    }
}
