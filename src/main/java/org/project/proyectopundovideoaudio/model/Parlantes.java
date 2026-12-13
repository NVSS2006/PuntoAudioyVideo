package org.project.proyectopundovideoaudio.model;

public class Parlantes extends Equipos implements Vendible {

    private int potencia;
    private String conexion;

    @Override
    public boolean estaDisponibleParaVenta() {
        return "Disponible".equalsIgnoreCase(getEstado());
    }

    public Parlantes() {
        super();
        setTipo("Parlante");
        setEstado("Recibido");
    }

    public Parlantes(String codigo, String proveedor, String marca, String modelo,
                     int costoCompra, int potencia, String conexion) {
        super(codigo, "Parlante", proveedor, marca, modelo, costoCompra);
        this.potencia = potencia;
        this.conexion = conexion;
        actualizarPrecioVenta();
    }

    public Parlantes(String codigo, String tipo, String proveedor, String marca, String modelo,
                     int costoCompra, int potencia, String conexion, String estado, int precioVenta) {
        super(codigo, (tipo == null || tipo.isBlank()) ? "Parlante" : tipo,
                proveedor, marca, modelo, costoCompra, estado, precioVenta);
        this.potencia = potencia;
        this.conexion = conexion;
    }

    @Override
    public int calcularPrecioVenta() {
        return getCostoCompra() + (potencia * 120);
    }

    public int getPotencia() {
        return potencia;
    }

    public void setPotencia(int potencia) {
        this.potencia = potencia;
        actualizarPrecioVenta();
    }

    public String getConexion() {
        return conexion;
    }

    public void setConexion(String conexion) {
        this.conexion = conexion;
    }

    @Override
    public String toString() {
        return getCodigo() + " | " + getTipo() + " | " + getMarca() + " " + getModelo()
                + " (" + potencia + " W, " + conexion + ")"
                + " | Estado: " + getEstado() + " | Precio: $" + getPrecioVenta();
    }
}