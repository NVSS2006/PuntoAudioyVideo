package org.project.proyectopundovideoaudio.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.project.proyectopundovideoaudio.config.ConexionBD;
import org.project.proyectopundovideoaudio.dao.EquiposBDDAO;
import org.project.proyectopundovideoaudio.model.Equipos;
import org.project.proyectopundovideoaudio.repository.EquiposRepository;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public class CancelarController {

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbMotivo;
    @FXML private TextArea txtDetalle;

    @FXML private Button btnBuscar;
    @FXML private Button btnCancelarEquipo;
    @FXML private Button btnLimpiar;
    @FXML private Button btnVolver;

    private EquiposRepository equiposRepository;
    private String codigoConsultado;

    @FXML
    public void initialize() {
        try {
            Connection conexion = ConexionBD.obtenerConexion();
            this.equiposRepository = new EquiposRepository(new EquiposBDDAO(conexion));
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión",
                    "No se pudo conectar a la base de datos Oracle:\n" + e.getMessage());
        }

        cbMotivo.getItems().addAll(
                "Error de ingreso",
                "Daño previo a la venta",
                "Devolución a proveedor",
                "Otro"
        );
        cbMotivo.setValue("Error de ingreso");
        btnCancelarEquipo.setDisable(true);
    }

    @FXML
    private void onMotivoCambiado(ActionEvent event) {
    }

    @FXML
    private void onBuscarButtonClick(ActionEvent event) {
        if (equiposRepository == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Sin conexión",
                    "El repositorio no está conectado a la base de datos.");
            return;
        }

        String codigo = txtCodigo.getText().trim().toUpperCase();
        if (!validarCodigo(codigo)) {
            codigoConsultado = null;
            btnCancelarEquipo.setDisable(true);
            return;
        }

        try {
            Optional<Equipos> optEquipo = equiposRepository.buscarPorCodigo(codigo);
            if (optEquipo.isEmpty()) {
                codigoConsultado = null;
                btnCancelarEquipo.setDisable(true);
                txtDetalle.setText("No se encontró ningún equipo con el código: " + codigo);
                return;
            }

            Equipos eq = optEquipo.get();
            codigoConsultado = eq.getCodigo();
            btnCancelarEquipo.setDisable(false);

            txtDetalle.setText("Equipo encontrado: " + eq.getCodigo()
                    + "\nTipo: " + eq.getTipo()
                    + "\nMarca / Modelo: " + eq.getMarca() + " " + eq.getModelo()
                    + "\nProveedor: " + eq.getProveedor()
                    + "\nEstado actual: " + eq.getEstado()
                    + "\nPrecio venta: $" + eq.getPrecioVenta() + " CLP"
                    + "\n\nPresiona 'Cancelar Equipo' para eliminarlo permanentemente.");

        } catch (IllegalArgumentException e) {
            codigoConsultado = null;
            btnCancelarEquipo.setDisable(true);
            mostrarAlerta(Alert.AlertType.WARNING, "Código inválido", e.getMessage());
        } catch (SQLException e) {
            codigoConsultado = null;
            btnCancelarEquipo.setDisable(true);
            mostrarAlerta(Alert.AlertType.ERROR, "Error al consultar",
                    "No se pudo buscar el equipo en Oracle:\n" + e.getMessage());
        }
    }

    @FXML
    private void onCancelarEquipoButtonClick(ActionEvent event) {
        if (equiposRepository == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Sin conexión",
                    "El repositorio no está conectado a la base de datos.");
            return;
        }

        String codigo = txtCodigo.getText().trim().toUpperCase();
        if (!validarCodigo(codigo)) {
            return;
        }

        if (codigoConsultado == null || !codigoConsultado.equals(codigo)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Busca primero el equipo",
                    "Presiona 'Buscar Equipo' para verificar " + codigo + " antes de eliminarlo.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Seguro que deseas eliminar permanentemente el equipo " + codigo + " de la base de datos?");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isEmpty() || resultado.get() != ButtonType.OK) {
            return;
        }

        try {
            boolean eliminado = equiposRepository.eliminarPorCodigo(codigo);
            if (eliminado) {
                codigoConsultado = null;
                btnCancelarEquipo.setDisable(true);
                txtDetalle.setText("Equipo " + codigo + " eliminado correctamente de la base de datos.");
                mostrarAlerta(Alert.AlertType.INFORMATION, "Equipo eliminado",
                        "El equipo " + codigo + " fue eliminado de Oracle.");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "No eliminado",
                        "No se encontró el equipo " + codigo + " para eliminar.");
            }
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar",
                    "No se pudo eliminar el equipo en Oracle:\n" + e.getMessage());
        }
    }

    @FXML
    private void onLimpiarButtonClick(ActionEvent event) {
        txtCodigo.clear();
        cbMotivo.setValue("Error de ingreso");
        txtDetalle.clear();
        codigoConsultado = null;
        btnCancelarEquipo.setDisable(true);
    }

    @FXML
    private void onVolverButtonClick(ActionEvent event) {
        String rutaMain = "/org/project/proyectopundovideoaudio/view/main-view.fxml";
        try {
            URL fxmlLocation = getClass().getResource(rutaMain);
            if (fxmlLocation == null) {
                mostrarAlerta(Alert.AlertType.ERROR, "Vista no encontrada",
                        "No se encontró main-view.fxml en:\n" + rutaMain);
                return;
            }

            Parent root = FXMLLoader.load(fxmlLocation);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Menú de Punto Audio y Video");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al volver",
                    "No se pudo cargar la vista principal:\n" + e.getMessage());
        }
    }

    private boolean validarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Código faltante",
                    "Ingresa un código de equipo (ej. EQ-000124).");
            return false;
        }

        if (!codigo.matches("EQ-\\d{6}")) {
            mostrarAlerta(Alert.AlertType.ERROR, "Código inválido",
                    "El código debe tener el formato EQ-000124 (EQ- y 6 dígitos).");
            return false;
        }

        return true;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
