package org.project.proyectopundovideoaudio.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.project.proyectopundovideoaudio.model.Equipos;
import org.project.proyectopundovideoaudio.repository.EquiposRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class ModificarController {

    private static final List<String> ESTADOS_PERMITIDOS = List.of("Disponible", "Vendido");

    @FXML private Button btnVolver;
    @FXML private TextField txtCodigo;
    @FXML private Button btnBuscar;
    @FXML private Button btnLimpiar;
    @FXML private Label lblTipo;
    @FXML private Label lblMarcaModelo;
    @FXML private Label lblProveedor;
    @FXML private Label lblPrecioVenta;
    @FXML private Label lblEstadoActual;
    @FXML private ComboBox<String> cmbNuevoEstado;
    @FXML private Button btnGuardar;
    @FXML private Label lblMensaje;

    private EquiposRepository equiposRepository;
    private String rutaVistaVolver = "/org/project/proyectopundovideoaudio/video/main-view.fxml";
    private Equipos equipoCargado;

    @FXML
    public void initialize() {
        cmbNuevoEstado.setItems(FXCollections.observableArrayList(ESTADOS_PERMITIDOS));
        limpiarDetalleEquipo();
    }

    public void setEquiposRepository(EquiposRepository equiposRepository) {
        this.equiposRepository = Objects.requireNonNull(equiposRepository, "El repositorio no puede ser nulo");
    }

    public void setRutaVistaVolver(String rutaVistaVolver) {
        if (rutaVistaVolver != null && !rutaVistaVolver.isBlank()) {
            this.rutaVistaVolver = rutaVistaVolver;
        }
    }

    @FXML
    private void onBuscar() {
        limpiarMensaje();
        if (!validarRepositorio()) {
            return;
        }

        try {
            Optional<Equipos> resultado = equiposRepository.buscarPorCodigo(txtCodigo.getText());
            if (resultado.isEmpty()) {
                limpiarDetalleEquipo();
                mostrarError("No se encontro un equipo con el codigo indicado");
                return;
            }

            cargarEquipo(resultado.get());

        }catch (IllegalArgumentException | SQLException e) {
            limpiarDetalleEquipo();
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {

        limpiarMensaje();
        if (!validarRepositorio()) {
            return;
        }

        if (equipoCargado == null) {
            mostrarError("Primero busca y carga un equipo valido");
            return;
        }

        String nuevoEstado = cmbNuevoEstado.getValue();
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            mostrarError("Selecciona un nuevo estado (Disponible o vendido)");
            return;
        }

        try {
            boolean actualizado = equiposRepository.actualizarEstado(equipoCargado.getCodigo(), nuevoEstado);
            if (!actualizado) {
                mostrarError("No fue posible actualizar el estado del equipo");
                return;
            }

            Optional<Equipos> refrecado = equiposRepository.buscarPorCodigo(equipoCargado.getCodigo());
            refrecado.ifPresent(this::cargarEquipo);
            mostrarExito("Estado actualizado a " + nuevoEstado);
        }catch (IllegalArgumentException | SQLException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        txtCodigo.clear();
        limpiarDetalleEquipo();
        limpiarMensaje();
        txtCodigo.requestFocus();
    }

    @FXML
    private void onVolver() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaVistaVolver));
            Parent root = loader.load();

            Object controller = loader.getController();
            if (controller != null && equiposRepository != null) {
                try {
                    controller.getClass()
                            .getMethod("setEquiposRepository", EquiposRepository.class)
                            .invoke(controller, equiposRepository);
                }catch (NoSuchMethodException ignored) {
                }catch (ReflectiveOperationException e) {
                    mostrarError("Error al pasar el repositorio a la vista anterior: " + e.getMessage());
                    return;
                }
            }

            Stage stage = (Stage) btnVolver.getScene().getWindow();
            stage.setScene(new Scene(root));

        }catch (IOException e) {
            mostrarError("No se pudo abrir la vista anterior: " + e.getMessage());
        }
    }

    private void cargarEquipo(Equipos equipos) {
        this.equipoCargado = equipos;
        lblTipo.setText(valorSeguro(equipos.getTipo()));

        String marca = valorSeguro(equipos.getMarca());
        String modelo = valorSeguro(equipos.getModelo());
        String marcaModelo = (marca + " " + modelo).trim();
        lblMarcaModelo.setText(marcaModelo.isEmpty() ? "-" : marcaModelo);

        String codigoProv = equipos.getCodigoProveedor();
        String nombreProv = equipos.getProveedor();
        String textoProveedor;
        if (codigoProv != null && !codigoProv.isBlank() && nombreProv != null && !nombreProv.isBlank()) {
            textoProveedor = codigoProv.trim() + " -" + nombreProv.trim();
        } else if (nombreProv != null && !nombreProv.isBlank()) {
            textoProveedor = nombreProv.trim();
        } else if (codigoProv != null && !codigoProv.isBlank()) {
            textoProveedor = codigoProv.trim();
        }else {
            textoProveedor = "-";
        }

        lblProveedor.setText(textoProveedor);
        lblPrecioVenta.setText("$" + equipos.getPrecioVenta());

        String estadoActual = valorSeguro(equipos.getEstado());
        lblEstadoActual.setText(estadoActual);

        if (ESTADOS_PERMITIDOS.contains(estadoActual)) {
            cmbNuevoEstado.setValue(estadoActual);
        }else {
            cmbNuevoEstado.setValue(null);
        }
    }

    private void limpiarDetalleEquipo() {
        this.equipoCargado = null;
        lblTipo.setText("-");
        lblMarcaModelo.setText("-");
        lblProveedor.setText("-");
        lblPrecioVenta.setText("-");
        lblEstadoActual.setText("-");
        cmbNuevoEstado.setValue(null);
    }

    private boolean validarRepositorio() {
        if (equiposRepository == null) {
            mostrarError("No se ha configurado EquiposRepository en este controlador");
            return false;
        }
        return true;
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #b00020; -fx-font-weight: bold;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #1b5e20; -fx-font-weight: bold;");
        lblMensaje.setText(mensaje);
    }

    private void limpiarMensaje() {
        lblMensaje.setStyle("");
        lblMensaje.setText("");
    }

    private String valorSeguro(String valor) {
        return (valor == null || valor.isBlank()) ? "-" : valor.trim();
    }

}
