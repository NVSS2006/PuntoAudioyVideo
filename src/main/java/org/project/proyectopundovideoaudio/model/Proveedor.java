package org.project.proyectopundovideoaudio.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Proveedor {

    private static final String FORMATO_CODIGO = "^PRV\\d{3}$";

    private int idProveedor;
    private String codigo;
    private String rut;
    private String nombre;
    private String telefono;
    private String correo;
    private final List<Equipos> equipos = new ArrayList<>();

    public Proveedor() {
    }

    public Proveedor(int idProveedor, String codigo, String rut, String nombre, String telefono, String correo) {
        this.idProveedor = idProveedor;
        setCodigo(codigo);
        this.rut = rut;
        setNombre(nombre);
        this.telefono = telefono;
        this.correo = correo;
    }

    public void agregarEquipo(Equipos equipo) {
        Equipos valido = Objects.requireNonNull(equipo, "El equipo no puede ser nulo.");
        if (!equipos.contains(valido)) {
            equipos.add(valido);
        }
        if (valido.getProveedorObj() != this) {
            valido.setProveedorObj(this);
        }
    }

    public List<Equipos> getEquipos() {
        return Collections.unmodifiableList(equipos);
    }

    public int getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(int idProveedor) {
        this.idProveedor = idProveedor;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        String normalizado = codigo == null ? "" : codigo.trim().toUpperCase();
        if (!normalizado.matches(FORMATO_CODIGO)) {
            throw new IllegalArgumentException("El código del proveedor debe tener el formato PRV001.");
        }
        this.codigo = normalizado;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre comercial del proveedor es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public String toString() {
        String prefijo = (codigo != null && !codigo.isBlank()) ? codigo + " - " : "";
        return prefijo + (nombre != null ? nombre : "")
                + (rut != null && !rut.isBlank() ? " (" + rut + ")" : "");
    }
}
