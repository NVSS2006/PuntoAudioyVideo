package org.project.proyectopundovideoaudio.repository;

import org.project.proyectopundovideoaudio.dao.EquiposDAO;
import org.project.proyectopundovideoaudio.model.Equipos;
import org.project.proyectopundovideoaudio.model.Vendible;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public class EquiposRepository {

    private static final String FORMATO_CODIGO = "^EQ-\\d{6}$";
    private static final String ESTADO_RECIBIDO = "Recibido";
    private static final String ESTADO_DISPONIBLE = "Disponible";
    private static final String ESTADO_VENDIDO = "Vendido";

    private static final int MAX_POR_PROVEEDOR = 100;
    private static final int MAX_PARLANTES_ACTIVOS = 80;
    private static final int MAX_TELEVISORES_ACTIVOS = 40;

    private final EquiposDAO equiposDAO;

    public EquiposRepository(EquiposDAO equiposDAO) {
        this.equiposDAO = Objects.requireNonNull(equiposDAO, "El DAO de equipos no puede ser nulo.");
    }

    public boolean registrarEquipo(Equipos equipo) throws SQLException {
        if (equipo == null) {
            throw new IllegalArgumentException("El equipo a registrar no puede ser nulo.");
        }

        String codigoNormalizado = normalizarCodigo(equipo.getCodigo());
        if (!codigoNormalizado.matches(FORMATO_CODIGO)) {
            throw new IllegalArgumentException("El código debe tener el formato EQ-000000.");
        }

        if (equipo.getCostoCompra() <= 0) {
            throw new IllegalArgumentException("El costo de compra debe ser mayor a cero.");
        }

        if (equiposDAO.buscarPorCodigo(codigoNormalizado).isPresent()) {
            throw new IllegalArgumentException("Ya existe un equipo registrado con el código " + codigoNormalizado + ".");
        }

        List<Equipos> todos = equiposDAO.listar(null, null);

        String codigoProvEquipo = normalizarCodigo(equipo.getCodigoProveedor());
        String nombreProvEquipo = resolverNombreProveedor(equipo);

        if (!codigoProvEquipo.isEmpty() || !nombreProvEquipo.isEmpty()) {
            long totalProveedor = todos.stream()
                    .filter(e -> {
                        boolean mismoCodigo = !codigoProvEquipo.isEmpty()
                                && codigoProvEquipo.equalsIgnoreCase(normalizarCodigo(e.getCodigoProveedor()));
                        boolean mismoNombre = !nombreProvEquipo.isEmpty()
                                && nombreProvEquipo.equalsIgnoreCase(resolverNombreProveedor(e));
                        return mismoCodigo || mismoNombre;
                    })
                    .count();
            if (totalProveedor >= MAX_POR_PROVEEDOR) {
                throw new IllegalArgumentException(
                        "El proveedor ya alcanzó el límite máximo de " + MAX_POR_PROVEEDOR + " unidades registradas."
                );
            }
        }

        validarCapacidadPorTipo(todos, equipo.getTipo(), null);

        equipo.setCodigo(codigoNormalizado);
        equipo.setEstado(ESTADO_RECIBIDO);
        equipo.actualizarPrecioVenta();

        return equiposDAO.insertar(equipo);
    }

    public Optional<Equipos> buscarPorCodigo(String codigo) throws SQLException {
        String codigoNormalizado = normalizarCodigo(codigo);
        if (!codigoNormalizado.matches(FORMATO_CODIGO)) {
            throw new IllegalArgumentException("El código de búsqueda debe tener el formato EQ-000000.");
        }
        return equiposDAO.buscarPorCodigo(codigoNormalizado);
    }

    public List<Equipos> listarEquipos(String tipoFiltro, String estadoFiltro) throws SQLException {
        return equiposDAO.listar(tipoFiltro, estadoFiltro);
    }

    public long obtenerStockDisponiblePorModelo(String modelo) throws SQLException {
        if (modelo == null || modelo.isBlank()) {
            return 0;
        }
        String modeloBuscado = modelo.trim();
        return equiposDAO.listar(null, null).stream()
                .filter(e -> e.getModelo() != null && modeloBuscado.equalsIgnoreCase(e.getModelo().trim()))
                .filter(e -> e instanceof Vendible v && v.estaDisponibleParaVenta())
                .count();
    }

    public boolean eliminarPorCodigo(String codigo) throws SQLException {
        String codigoNormalizado = normalizarCodigo(codigo);
        if (!codigoNormalizado.matches(FORMATO_CODIGO)) {
            throw new IllegalArgumentException("El código debe tener el formato EQ-000000.");
        }
        return equiposDAO.eliminarPorCodigo(codigoNormalizado);
    }

    public boolean actualizarEstado(String codigo, String nuevoEstado) throws SQLException {
        String codigoNormalizado = normalizarCodigo(codigo);
        if (!codigoNormalizado.matches(FORMATO_CODIGO)) {
            throw new IllegalArgumentException("El código debe tener el formato EQ-000000.");
        }
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            throw new IllegalArgumentException("El nuevo estado no puede estar vacío.");
        }

        String estadoDestino = normalizarEstado(nuevoEstado);
        if (!List.of(ESTADO_DISPONIBLE, ESTADO_VENDIDO).contains(estadoDestino)) {
            throw new IllegalArgumentException("Solo se puede cambiar el estado a Disponible o Vendido.");
        }

        Equipos actual = equiposDAO.buscarPorCodigo(codigoNormalizado)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró ningún equipo con el código " + codigoNormalizado + "."
                ));

        String estadoActual = normalizarEstado(actual.getEstado());
        if (ESTADO_VENDIDO.equals(estadoActual) && !ESTADO_VENDIDO.equals(estadoDestino)) {
            throw new IllegalArgumentException("No se puede cambiar el estado de un equipo ya Vendido.");
        }

        if (esEstadoActivo(estadoDestino) && !esEstadoActivo(estadoActual)) {
            List<Equipos> todos = equiposDAO.listar(null, null);
            validarCapacidadPorTipo(todos, actual.getTipo(), codigoNormalizado);
        }

        return equiposDAO.actualizarEstado(codigoNormalizado, estadoDestino, null);
    }

    private void validarCapacidadPorTipo(List<Equipos> todos, String tipo, String codigoExcluir) throws SQLException {
        boolean esParlante = esTipoParlante(tipo);
        boolean esTelevisor = esTipoTelevisor(tipo);
        if (!esParlante && !esTelevisor) {
            return;
        }

        long activosActuales = todos.stream()
                .filter(e -> codigoExcluir == null || !codigoExcluir.equalsIgnoreCase(normalizarCodigo(e.getCodigo())))
                .filter(e -> esEstadoActivo(e.getEstado()))
                .filter(e -> esParlante ? esTipoParlante(e.getTipo()) : esTipoTelevisor(e.getTipo()))
                .count();

        if (esParlante && activosActuales >= MAX_PARLANTES_ACTIVOS) {
            throw new IllegalArgumentException(
                    "Se alcanzó el límite máximo de " + MAX_PARLANTES_ACTIVOS
                            + " parlantes en estado Recibido o Disponible."
            );
        }
        if (esTelevisor && activosActuales >= MAX_TELEVISORES_ACTIVOS) {
            throw new IllegalArgumentException(
                    "Se alcanzó el límite máximo de " + MAX_TELEVISORES_ACTIVOS
                            + " televisores en estado Recibido o Disponible."
            );
        }
    }

    private String resolverNombreProveedor(Equipos equipo) {
        if (equipo == null) {
            return "";
        }
        String directo = normalizarTexto(equipo.getProveedor());
        if (!directo.isEmpty()) {
            return directo;
        }
        if (equipo.getProveedorObj() != null) {
            return normalizarTexto(equipo.getProveedorObj().getNombre());
        }
        return "";
    }

    private boolean esEstadoActivo(String estado) {
        String norm = normalizarEstado(estado);
        return ESTADO_RECIBIDO.equals(norm) || ESTADO_DISPONIBLE.equals(norm);
    }

    private boolean esTipoParlante(String tipo) {
        String t = normalizarTexto(tipo).toLowerCase(Locale.ROOT);
        return "parlante".equals(t) || "parlantes".equals(t);
    }

    private boolean esTipoTelevisor(String tipo) {
        String t = normalizarTexto(tipo).toLowerCase(Locale.ROOT);
        return "televisor".equals(t) || "televisores".equals(t);
    }

    private String normalizarEstado(String estado) {
        if (estado == null) {
            return "";
        }
        return switch (estado.trim().toLowerCase(Locale.ROOT)) {
            case "recibido" -> ESTADO_RECIBIDO;
            case "disponible" -> ESTADO_DISPONIBLE;
            case "vendido" -> ESTADO_VENDIDO;
            default -> estado.trim();
        };
    }

    private String normalizarCodigo(String codigo) {
        return codigo == null ? "" : codigo.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizarTexto(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
