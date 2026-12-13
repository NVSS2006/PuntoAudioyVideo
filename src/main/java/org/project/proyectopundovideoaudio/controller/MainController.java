package org.project.proyectopundovideoaudio.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import org.project.proyectopundovideoaudio.config.ConexionBD;
import org.project.proyectopundovideoaudio.dao.EquiposBDDAO;
import org.project.proyectopundovideoaudio.repository.EquiposRepository;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;


public class MainController {

    private static final String RUTA_MAIN = "/org/project/proyectopundovideoaudio/view/main-view.fxml";

    @FXML private Button btnAgregar;
    @FXML private Button btnBuscar;
    @FXML private Button btnModificar;
    @FXML private Button btnCancelar;
    @FXML private Button btnListar;
    @FXML private Button btnSalir;

    private EquiposRepository equiposRepository;

    public void setEquiposRepository(EquiposRepository equiposRepository) {
        this.equiposRepository = equiposRepository;
    }

    @FXML
    private void onAgregarButtonClick(ActionEvent event) {
        cambiarEscena(event, "/org/project/proyectopundovideoaudio/view/agregar-view.fxml", "Registrar equipo");
    }

    @FXML
    private void onBuscarButtonClick(ActionEvent event) {
        cambiarEscena(event, "/org/project/proyectopundovideoaudio/view/buscar-view.fxml", "Buscar equipos");
    }

    @FXML
    private void onModificarButtonClick(ActionEvent event) {
        cambiarEscena(event, "/org/project/proyectopundovideoaudio/view/modificar-view.fxml", "modificar estado de equipo");
    }

    @FXML
    private void onCancelarButtonClick(ActionEvent event) {
        cambiarEscena(event, "/org/project/proyectopundovideoaudio/view/cancelar-view.fxml", "Cancelar equipo");
    }

    @FXML
    private void onListarButtonClick(ActionEvent event) {
        cambiarEscena(event, "/org/project/proyectopundovideoaudio/view/listar-view.fxml", "Listar equipos");
    }

    @FXML
    private void onSalirButtonClick(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    private void cambiarEscena(ActionEvent event, String rutaFxml, String titulo) {
        try {
            URL fxmlLocation = getClass().getResource(rutaFxml);
            if (fxmlLocation == null) {
                mostrarAlerta(Alert.AlertType.ERROR, "Vista no encontrada",
                        "No se encontro el archivo FXML en la ruta:\n" + rutaFxml);
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();

            Object controller = loader.getController();
            if (controller instanceof ModificarController modificarController) {
                modificarController.setRutaVistaVolver(RUTA_MAIN);
                EquiposRepository repo = obtenerOCrearRepositorio();
                if (repo == null) {
                    return;
                }
                modificarController.setEquiposRepository(repo);
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle(titulo);
            stage.setScene(new Scene(root));
            stage.show();

        }catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de navegacion",
                    "No se pudo cargar la vista:\n" + e.getMessage());
        }
    }

    private EquiposRepository obtenerOCrearRepositorio() {
        if (this.equiposRepository != null) {
            return this.equiposRepository;
        }

        try {
            this.equiposRepository = new EquiposRepository(new EquiposBDDAO(ConexionBD.obtenerConexion()));
            return this.equiposRepository;
        }catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion",
                    "No se pudo conectar a la base de datos Oracle:\n" + e.getMessage());
            return null;
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

}
