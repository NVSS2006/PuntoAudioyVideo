package org.project.proyectopundovideoaudio.dao;

import org.project.proyectopundovideoaudio.model.Equipos;
import org.project.proyectopundovideoaudio.model.Parlantes;
import org.project.proyectopundovideoaudio.model.Televisores;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EquiposBDDAO implements EquiposDAO {

    private static final String SQL_INSERT = """
            INSERT INTO EQUIPOS (
                CODIGO, ID_PROVEEDOR, TIPO, MARCA, MODELO,
                COSTO_COMPRA, ESTADO, PRECIO_VENTA,
                POTENCIA, CONEXION, PULGADAS, RESOLUCION
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_SELECT_BY_CODIGO = """
            SELECT e.CODIGO, e.TIPO, p.CODIGO AS CODIGO_PROVEEDOR, p.NOMBRE AS PROVEEDOR,
                   e.MARCA, e.MODELO, e.COSTO_COMPRA, e.ESTADO, e.PRECIO_VENTA,
                   e.POTENCIA, e.CONEXION, e.PULGADAS, e.RESOLUCION
            FROM EQUIPOS e
            JOIN PROVEEDORES p ON e.ID_PROVEEDOR = p.ID_PROVEEDOR
            WHERE UPPER(e.CODIGO) = UPPER(?)
            """;

    private static final String SQL_UPDATE_ESTADO = """
            UPDATE EQUIPOS
            SET ESTADO = ?
            WHERE UPPER(CODIGO) = UPPER(?)
            """;

    private static final String SQL_DELETE_BY_CODIGO = """
            DELETE FROM EQUIPOS
            WHERE UPPER(CODIGO) = UPPER(?)
            """;

    private final Connection conexion;

    public EquiposBDDAO(Connection conexion) {
        if (conexion == null) {
            throw new IllegalArgumentException("La conexión a la base de datos no puede ser nula.");
        }
        this.conexion = conexion;
    }

    private int resolverIdProveedor(Equipos equipos) throws SQLException {
        if (equipos.getProveedorObj() != null && equipos.getProveedorObj().getIdProveedor() > 0) {
            return equipos.getProveedorObj().getIdProveedor();
        }

        if (equipos.getCodigoProveedor() != null && !equipos.getCodigoProveedor().isBlank()) {
            String sqlCodigo = "SELECT ID_PROVEEDOR FROM PROVEEDORES WHERE UPPER(CODIGO) = UPPER(?)";
            try (PreparedStatement ps = conexion.prepareStatement(sqlCodigo)) {
                ps.setString(1, equipos.getCodigoProveedor().trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("ID_PROVEEDOR");
                    }
                }
            }
        }

        String nombreProveedor = equipos.getProveedor();
        if (nombreProveedor != null && !nombreProveedor.isBlank()) {
            String sqlNombre = "SELECT ID_PROVEEDOR FROM PROVEEDORES WHERE UPPER(NOMBRE) = UPPER(?)";
            try (PreparedStatement ps = conexion.prepareStatement(sqlNombre)) {
                ps.setString(1, nombreProveedor.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("ID_PROVEEDOR");
                    }
                }
            }
        }

        throw new SQLException("No se pudo determinar un ID_PROVEEDOR válido para el equipo: " + equipos.getCodigo());
    }

    @Override
    public boolean insertar(Equipos equipos) throws SQLException {
        if (equipos == null || equipos.getCodigo() == null || equipos.getCodigo().isBlank()) {
            return false;
        }

        equipos.actualizarPrecioVenta();
        int idProveedor = resolverIdProveedor(equipos);
        String estado = (equipos.getEstado() == null || equipos.getEstado().isBlank())
                ? "Recibido"
                : equipos.getEstado().trim();

        try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
            ps.setString(1, equipos.getCodigo().trim().toUpperCase());
            ps.setInt(2, idProveedor);
            ps.setString(3, equipos.getTipo());
            ps.setString(4, equipos.getMarca());
            ps.setString(5, equipos.getModelo());
            ps.setInt(6, equipos.getCostoCompra());
            ps.setString(7, estado);
            ps.setInt(8, equipos.getPrecioVenta());

            if (equipos instanceof Parlantes parlante) {
                ps.setInt(9, parlante.getPotencia());
                ps.setString(10, parlante.getConexion());
                ps.setNull(11, Types.INTEGER);
                ps.setNull(12, Types.VARCHAR);
            } else if (equipos instanceof Televisores televisor) {
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.VARCHAR);
                ps.setInt(11, televisor.getPulgadas());
                ps.setString(12, televisor.getResolucion());
            } else {
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.INTEGER);
                ps.setNull(12, Types.VARCHAR);
            }

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminarPorCodigo(String codigo) throws SQLException {
        if (codigo == null || codigo.isBlank()) {
            return false;
        }
        try (PreparedStatement ps = conexion.prepareStatement(SQL_DELETE_BY_CODIGO)) {
            ps.setString(1, codigo.trim().toUpperCase());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Equipos> buscarPorCodigo(String codigo) throws SQLException {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        try (PreparedStatement ps = conexion.prepareStatement(SQL_SELECT_BY_CODIGO)) {
            ps.setString(1, codigo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearEquipos(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Equipos> listar(String tipoFiltro, String estadoFiltro) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT e.CODIGO, e.TIPO, p.CODIGO AS CODIGO_PROVEEDOR, p.NOMBRE AS PROVEEDOR,
                       e.MARCA, e.MODELO, e.COSTO_COMPRA, e.ESTADO, e.PRECIO_VENTA,
                       e.POTENCIA, e.CONEXION, e.PULGADAS, e.RESOLUCION
                FROM EQUIPOS e
                JOIN PROVEEDORES p ON e.ID_PROVEEDOR = p.ID_PROVEEDOR
                WHERE 1=1
                """);

        List<String> parametros = new ArrayList<>();

        boolean filtrarTipo = tipoFiltro != null && !tipoFiltro.isBlank() && !"Todos".equalsIgnoreCase(tipoFiltro);
        boolean filtrarEstado = estadoFiltro != null && !estadoFiltro.isBlank() && !"Todos".equalsIgnoreCase(estadoFiltro);

        if (filtrarTipo) {
            sql.append(" AND UPPER(e.TIPO) = UPPER(?)");
            parametros.add(tipoFiltro.trim());
        }
        if (filtrarEstado) {
            sql.append(" AND UPPER(e.ESTADO) = UPPER(?)");
            parametros.add(estadoFiltro.trim());
        }
        sql.append(" ORDER BY e.CODIGO ASC");

        List<Equipos> lista = new ArrayList<>();
        try (PreparedStatement ps = conexion.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setString(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearEquipos(rs));
                }
            }
        }
        return lista;
    }

    @Override
    public boolean actualizarEstado(String codigo, String nuevoEstado, String motivoCancelacion) throws SQLException {
        if (codigo == null || codigo.isBlank() || nuevoEstado == null || nuevoEstado.isBlank()) {
            return false;
        }
        try (PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE_ESTADO)) {
            ps.setString(1, nuevoEstado.trim());
            ps.setString(2, codigo.trim().toUpperCase());
            return ps.executeUpdate() > 0;
        }
    }

    private Equipos mapearEquipos(ResultSet rs) throws SQLException {
        String codigo = rs.getString("CODIGO");
        String tipo = rs.getString("TIPO");
        String codigoProveedor = rs.getString("CODIGO_PROVEEDOR");
        String proveedor = rs.getString("PROVEEDOR");
        String marca = rs.getString("MARCA");
        String modelo = rs.getString("MODELO");
        int costoCompra = rs.getInt("COSTO_COMPRA");
        String estado = rs.getString("ESTADO");
        int precioVenta = rs.getInt("PRECIO_VENTA");

        Equipos equipo;
        if (tipo != null && (tipo.equalsIgnoreCase("Parlantes") || tipo.equalsIgnoreCase("Parlante"))) {
            int potencia = rs.getInt("POTENCIA");
            String conexionTipo = rs.getString("CONEXION");
            equipo = new Parlantes(codigo, tipo, proveedor, marca, modelo,
                    costoCompra, potencia, conexionTipo, estado, precioVenta);
        } else if (tipo != null && (tipo.equalsIgnoreCase("Televisores") || tipo.equalsIgnoreCase("Televisor"))) {
            int pulgadas = rs.getInt("PULGADAS");
            String resolucion = rs.getString("RESOLUCION");
            equipo = new Televisores(codigo, tipo, proveedor, marca, modelo,
                    costoCompra, pulgadas, resolucion, estado, precioVenta);
        } else {
            throw new SQLException("Tipo de equipo desconocido en base de datos: " + tipo);
        }

        equipo.setCodigoProveedor(codigoProveedor);
        return equipo;
    }
}
