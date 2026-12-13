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
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.project.proyectopundovideoaudio.config.ConexionBD;
import org.project.proyectopundovideoaudio.dao.EquiposBDDAO;
import org.project.proyectopundovideoaudio.model.Equipos;
import org.project.proyectopundovideoaudio.model.Parlantes;
import org.project.proyectopundovideoaudio.model.Televisores;
import org.project.proyectopundovideoaudio.repository.EquiposRepository;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class BuscarController {

    @FXML private TextField txtCodigo;
    @FXML private Button btnBuscarCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<String> cbEstado;
    @FXML private Button btnFiltrar;
    @FXML private TextArea txtResultado;
    @FXML private Button btnLimpiar;
    @FXML private Button btnVolver;

    private EquiposRepository equiposRepository;
    private boolean inicializando = true;

    @FXML
    public void initialize() {
        try {
            Connection conexion = ConexionBD.obtenerConexion();
            this.equiposRepository = new EquiposRepository(new EquiposBDDAO(conexion));
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión",
                    "No se pudo conectar a la base de datos Oracle:\n" + e.getMessage());
        }

        cbTipo.getItems().addAll("Todos", "Parlante", "Televisor");
        cbTipo.setValue("Todos");

        cbEstado.getItems().addAll("Todos", "Recibido", "Disponible", "Vendido");
        cbEstado.setValue("Todos");

        inicializando = false;
    }

    @FXML
    private void onBuscarCodigoButtonClick(ActionEvent event) {
        if (equiposRepository == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Sin conexión",
                    "El repositorio no está conectado a la base de datos.");
            return;
        }

        String codigo = txtCodigo.getText().trim().toUpperCase();
        if (codigo.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Código vacío",
                    "Ingresa un código con formato EQ-000000 para buscar.");
            return;
        }

        try {
            Optional<Equipos> encontrado = equiposRepository.buscarPorCodigo(codigo);
            if (encontrado.isPresent()) {
                txtResultado.setText(formatearDetalleEquipo(encontrado.get()));
            } else {
                txtResultado.setText("No se encontró ningún equipo con el código: " + codigo);
            }
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Código inválido", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al buscar",
                    "No se pudo consultar el equipo en Oracle:\n" + e.getMessage());
        }
    }

    @FXML
    private void onTipoCambiado(ActionEvent event) {
        if (!inicializando) {
            aplicarFiltros();
        }
    }

    @FXML
    private void onEstadoCambiado(ActionEvent event) {
        if (!inicializando) {
            aplicarFiltros();
        }
    }

    @FXML
    private void onFiltrarButtonClick(ActionEvent event) {
        aplicarFiltros();
    }

    private void aplicarFiltros() {
        if (equiposRepository == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Sin conexión",
                    "El repositorio no está conectado a la base de datos.");
            return;
        }

        String tipo = cbTipo.getValue();
        String estado = cbEstado.getValue();

        try {
            List<Equipos> resultados = equiposRepository.listarEquipos(tipo, estado);
            if (resultados.isEmpty()) {
                txtResultado.setText("No hay equipos que coincidan con Tipo: " + tipo + " | Estado: " + estado);
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("Equipos encontrados (").append(resultados.size()).append("):\n\n");
            for (Equipos eq : resultados) {
                sb.append(formatearDetalleEquipo(eq)).append("\n----------------------------------------\n");
            }
            txtResultado.setText(sb.toString());
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Filtro inválido", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al filtrar",
                    "No se pudieron consultar los equipos en Oracle:\n" + e.getMessage());
        }
    }

    @FXML
    private void onLimpiarButtonClick(ActionEvent event) {
        inicializando = true;
        txtCodigo.clear();
        cbTipo.setValue("Todos");
        cbEstado.setValue("Todos");
        txtResultado.clear();
        inicializando = false;
    }

    @FXML
    private void onVolverButtonClick(ActionEvent event) {
        String rutaMain = "/org/example/puntoaudiovideoproyecto/view/main-view.fxml";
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

    private String formatearDetalleEquipo(Equipos eq) {
        StringBuilder sb = new StringBuilder();
        sb.append("Código: ").append(eq.getCodigo())
                .append("\nTipo: ").append(eq.getTipo())
                .append("\nMarca: ").append(eq.getMarca())
                .append("\nModelo: ").append(eq.getModelo())
                .append("\nProveedor: ").append(eq.getProveedor())
                .append("\nEstado: ").append(eq.getEstado())
                .append("\nCosto Compra: $").append(eq.getCostoCompra()).append(" CLP")
                .append("\nPrecio Venta: $").append(eq.getPrecioVenta()).append(" CLP");

        if (eq instanceof Parlantes p) {
            sb.append("\nPotencia: ").append(p.getPotencia()).append(" W")
                    .append("\nConexión: ").append(p.getConexion());
        } else if (eq instanceof Televisores t) {
            sb.append("\nPulgadas: ").append(t.getPulgadas()).append("\"")
                    .append("\nResolución: ").append(t.getResolucion());
        }
        return sb.toString();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
