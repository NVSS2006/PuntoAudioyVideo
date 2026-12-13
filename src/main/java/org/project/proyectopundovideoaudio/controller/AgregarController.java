package org.project.proyectopundovideoaudio.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.Stage;
import org.project.proyectopundovideoaudio.config.ConexionBD;
import org.project.proyectopundovideoaudio.dao.EquiposBDDAO;
import org.project.proyectopundovideoaudio.model.Equipos;
import org.project.proyectopundovideoaudio.model.Parlantes;
import org.project.proyectopundovideoaudio.model.Proveedor;
import org.project.proyectopundovideoaudio.model.Televisores;
import org.project.proyectopundovideoaudio.repository.EquiposRepository;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class AgregarController {

    private static final int MIN_POTENCIA = 1;
    private static final int MAX_POTENCIA = 1000;
    private static final int MIN_PULGADAS = 24;
    private static final int MAX_PULGADAS = 98;

    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<String> cbProveedor;
    @FXML private Label lblCodProveedor;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtCostoCompra;
    @FXML private TextField txtCodigo;

    @FXML private Spinner<Integer> spPotencia;
    @FXML private ComboBox<String> cbConexion;

    @FXML private Spinner<Integer> spPulgadas;
    @FXML private ComboBox<String> cbResolucion;

    @FXML private Button btnVolver;
    @FXML private Button btnLimpiar;
    @FXML private Button btnAgregar;

    private EquiposRepository equiposRepository;
    private final Map<String, Proveedor> mapaProveedores = new LinkedHashMap<>();

    @FXML
    public void initialize() {
        try {
            Connection conexion = ConexionBD.obtenerConexion();
            this.equiposRepository = new EquiposRepository(new EquiposBDDAO(conexion));
        }catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion",
                    "No se pudo conectar a la base de datos Oracle:\n" + e.getMessage());
        }

        // Proveedores de la tabla PROVEEDORES
        registrarProveedorOpcion(1, "PRV001", "76.123.456-7", "AudioSur Distribuidora SpA");
        registrarProveedorOpcion(2, "PRV002", "77.987.654-3", "VisualTech Chile Ltda");
        registrarProveedorOpcion(3, "PRV003", "78.456.123-9", "Sonido 15 Pacifico SpA");

        cbProveedor.getItems().addAll(mapaProveedores.keySet());
        if (!cbProveedor.getItems().isEmpty()) {
            cbProveedor.setValue(cbProveedor.getItems().getFirst());
        }
        actualizarCodigoProveedor();

        cbTipo.getItems().addAll("Parlante", "Televisor");
        cbConexion.getItems().addAll("Cable", "Bluetooth");
        cbResolucion.getItems().addAll("Full hd", "4K");

        cbTipo.setValue("Parlante");
        cbConexion.setValue("Bluetooth");
        cbResolucion.setValue("4K");

        configurarSpinnerNumerico(spPotencia, MIN_POTENCIA, MAX_POTENCIA, MIN_POTENCIA);
        configurarSpinnerNumerico(spPulgadas, MIN_PULGADAS, MAX_PULGADAS, MIN_PULGADAS);

        actualizarControlesPorTipo(cbTipo.getValue());

    }

    private void configurarSpinnerNumerico(Spinner<Integer> spinner, int min, int max, int valorInicial) {
        if (spinner == null) {
            return;
        }

        spinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(min, max, valorInicial));
        spinner.setEditable(true);
        spinner.getEditor().setText(String.valueOf(valorInicial));

        spinner.getEditor().setTextFormatter(new TextFormatter<>(change -> {
            String nuevoTexto = change.getControlNewText();
            return nuevoTexto.matches("-?\\d*") ? change : null;
        }));
    }

    private Integer leerEnteroSpinner(Spinner<Integer> spinner) {
        if (spinner == null) {
            return null;
        }

        String texto = spinner.getEditor() != null ? spinner.getEditor().getText().trim() : "";
        if (!texto.isEmpty()) {
            try {
                return Integer.parseInt(texto);
            }catch (NumberFormatException e) {
                return null;
            }
        }
        return spinner.getValue();
    }

    private void registrarProveedorOpcion(int id, String codigo, String rut, String nombre) {
        Proveedor prov = new Proveedor();
        prov.setIdProveedor(id);
        prov.setCodigo(codigo);
        prov.setRut(rut);
        prov.setNombre(nombre);
        mapaProveedores.put(id + " - " + nombre, prov);
    }

    private void actualizarCodigoProveedor() {
        if (lblCodProveedor == null) {
            return;
        }

        String seleccionado = cbProveedor.getValue();
        Proveedor prov = seleccionado != null ? mapaProveedores.get(seleccionado) : null;
        if (prov != null && prov.getCodigo() != null && !prov.getCodigo().isBlank()) {
            lblCodProveedor.setText(prov.getCodigo());
        }else {
            lblCodProveedor.setText("-");
        }
    }

    @FXML
    private void onTipoCambiado(ActionEvent event) {actualizarControlesPorTipo(cbTipo.getValue());}

    @FXML
    private void onProveedorCambiado(ActionEvent event) {actualizarCodigoProveedor();}

    @FXML
    private void onConexionCambiado(ActionEvent event) {}

    @FXML
    private void onResolucionCambiado(ActionEvent event) {}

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

    @FXML
    private void onLimpiarButtonClick(ActionEvent event) {limpiarFormulario();}

    @FXML
    private void onAgregarButtonClick(ActionEvent event) {
        if (equiposRepository == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Sin conexion",
                    "El repositorio no esta conectado a la base de datos");
            return;
        }

        String tipo = cbTipo.getValue();

        Integer potenciaIngresada = null;
        Integer pulgadasIngresadas = null;

        if ("Parlante".equals(tipo)) {
            potenciaIngresada = leerEnteroSpinner(spPotencia);
            if (potenciaIngresada == null || potenciaIngresada <= 0 || potenciaIngresada > MAX_POTENCIA) {
                mostrarAlerta(Alert.AlertType.ERROR, "Potencia invalida",
                        "Debe ingresar un valor entre " + MIN_POTENCIA + " Y " + MAX_POTENCIA + "para Potencia(w)");
                return;
            }
        } else if ("Televisor".equals(tipo)) {
            pulgadasIngresadas = leerEnteroSpinner(spPulgadas);
            if (pulgadasIngresadas == null || pulgadasIngresadas < MIN_PULGADAS || pulgadasIngresadas > MAX_PULGADAS) {
                mostrarAlerta(Alert.AlertType.ERROR, "Pulgadas invalidas",
                        "Debe ingresar un valor entre " + MIN_PULGADAS + " y " + MAX_PULGADAS + " para pulgadas");
                return;
            }
        }

        String proveedorSeleccionado = cbProveedor.getValue();
        String marca = txtMarca.getText().trim();
        String modelo = txtModelo.getText().trim();
        String costoTexto = txtCostoCompra.getText().trim();
        String codigo = txtCodigo.getText().trim().toUpperCase();

        if (tipo == null || tipo.isBlank()
                || proveedorSeleccionado == null || proveedorSeleccionado.isBlank()
                || marca.isEmpty()
                || modelo.isEmpty()
                || costoTexto.isEmpty()
                || codigo.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos",
                    "Completa todos los campos obligatorios antes de agregar");
            return;
        }

        if (!codigo.matches("EQ-\\d{6}")) {
            mostrarAlerta(Alert.AlertType.ERROR, "Codigo invalido",
                    "El codigo debe tener el formato EQ-000000");
            return;
        }

        int costoCompra;
        try {
            costoCompra = Integer.parseInt(costoTexto);
        }catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Costo invalido",
                    "El costo de compra debe ser un numero entero");
            return;
        }

        if (costoCompra < 1 || costoCompra > 5_000_000) {
            mostrarAlerta(Alert.AlertType.ERROR, "Costo fuera de rango",
                    "El costo de compra debe estar entre $1 y $5.000.000 CLP");
            return;
        }

        Proveedor proveedorObj = mapaProveedores.get(proveedorSeleccionado);
        if (proveedorObj == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Proveedor invalido",
                    "Seleccione un proveedor valido");
            return;
        }

        String estadoInicial = "Recibido";
        Equipos nuevoEquipo;

        if ("Parlante".equals(tipo)) {
            int potencia = potenciaIngresada;
            String conexion = cbConexion.getValue();

            if (conexion == null || conexion.isBlank()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Conexion faltante",
                        "Seleccione la conexion del parlante (Cable o Bluetooth)");
                return;
            }

            spPotencia.getValueFactory().setValue(potencia);
            int precioVenta = costoCompra + (potencia * 120);
            nuevoEquipo = new Parlantes(codigo, tipo, proveedorObj.getNombre(), marca, modelo,
                    costoCompra, potencia, conexion, estadoInicial, precioVenta);
            nuevoEquipo.setProveedorObj(proveedorObj);

        } else if ("Televisor".equals(tipo)) {
            int pulgadas = pulgadasIngresadas;
            String resolucion = cbResolucion.getValue();

            if (resolucion == null || resolucion.isBlank()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Resolucion faltante",
                        "Selecciona la resolucion del televisor (Full HD o 4K)");
                return;
            }

            spPulgadas.getValueFactory().setValue(pulgadas);
            int recargo = "4K".equals(resolucion) ? 35_000 : 18_000;
            int precioVenta = costoCompra + recargo;
            nuevoEquipo = new Televisores(codigo, tipo, proveedorObj.getNombre(), marca, modelo,
                    costoCompra, pulgadas, resolucion, estadoInicial, precioVenta);
            nuevoEquipo.setProveedorObj(proveedorObj);

        }else {
            mostrarAlerta(Alert.AlertType.ERROR, "Tipo invalido",
                    "Selecciona parlante o televisor");
            return;
        }

        try {
            boolean guardado = equiposRepository.registrarEquipo(nuevoEquipo);
            if (guardado) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Equipo registrado",
                        "Equipo guardado correctamente en la base de datos:\n"
                        + "Codigo: " + nuevoEquipo.getCodigo()
                        + "\nProveedor: " + proveedorObj.getNombre()
                        + " (" + proveedorObj.getCodigo() + ")"
                        + "\nPrecio de venta: $" + nuevoEquipo.getPrecioVenta() + " CLP");
                limpiarFormulario();
            }else {
                mostrarAlerta(Alert.AlertType.WARNING, "No guardado",
                        "No fue posible registrar el equipo en la base de datos");
            }
        }catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion", e.getMessage());
        }catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "Error al guardar en Oracle:\n" + e.getMessage());
        }
    }

    private void actualizarControlesPorTipo(String tipo) {
        boolean esParlante = "Parlante".equals(tipo);
        spPotencia.setDisable(!esParlante);
        cbConexion.setDisable(!esParlante);
        spPulgadas.setDisable(esParlante);
        cbResolucion.setDisable(esParlante);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void limpiarFormulario() {
        txtMarca.clear();
        txtModelo.clear();
        txtCostoCompra.clear();
        txtCodigo.clear();

        if (!cbProveedor.getItems().isEmpty()) {
            cbProveedor.setValue(cbProveedor.getItems().getFirst());
        }
        actualizarCodigoProveedor();

        cbTipo.setValue("Parlante");
        cbConexion.setValue("Bluetooth");
        cbResolucion.setValue("4K");

        spPotencia.getValueFactory().setValue(MIN_POTENCIA);
        spPotencia.getEditor().setText(String.valueOf(MIN_POTENCIA));

        spPulgadas.getValueFactory().setValue(MIN_PULGADAS);
        spPulgadas.getEditor().setText(String.valueOf(MIN_PULGADAS));

        actualizarControlesPorTipo("Parlante");

    }
}
