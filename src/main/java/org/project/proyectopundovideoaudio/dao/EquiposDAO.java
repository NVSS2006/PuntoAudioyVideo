package org.project.proyectopundovideoaudio.dao;

import org.project.proyectopundovideoaudio.model.Equipos;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface EquiposDAO {

    boolean insertar(Equipos equipos) throws SQLException;

    Optional<Equipos> buscarPorCodigo(String codigo) throws SQLException;

    List<Equipos> listar(String tipoFiltro, String estadoFiltro) throws SQLException;

    boolean actualizarEstado(String codigo, String nuevoEstado, String motivoCancelacion) throws SQLException;

    boolean eliminarPorCodigo(String codigo) throws SQLException;

}
