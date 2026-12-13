package org.project.proyectopundovideoaudio.model;

public class Televisores extends Equipos implements Vendible {

    private int pulgadas;
    private String resolucion;

    @Override
    public boolean estaDisponibleParaVenta() {
        return "Disponible".equalsIgnoreCase(getEstado());
    }

    public Televisores() {
        super();
        setTipo("Televisor");
        setEstado("Recibido");
    }

    public Televisores(String codigo, String proveedor, String marca, String modelo,
                       int costoCompra, int pulgadas, String resolucion) {
        super(codigo, "Televisor", proveedor, marca, modelo, costoCompra);
        this.pulgadas = pulgadas;
        this.resolucion = resolucion;
        actualizarPrecioVenta();
    }

    public Televisores(String codigo, String tipo, String proveedor, String marca, String modelo,
                       int costoCompra, int pulgadas, String resolucion, String estado, int precioVenta) {
        super(codigo, (tipo == null || tipo.isBlank()) ? "Televisor" : tipo,
                proveedor, marca, modelo, costoCompra, estado, precioVenta);
        this.pulgadas = pulgadas;
        this.resolucion = resolucion;
    }

    @Override
    public int calcularPrecioVenta() {
        int recargo = "4K".equalsIgnoreCase(this.resolucion) ? 35_000 : 18_000;
        return getCostoCompra() + recargo;
    }

    public int getPulgadas() {
        return pulgadas;
    }

    public void setPulgadas(int pulgadas) {
        this.pulgadas = pulgadas;
    }

    public String getResolucion() {
        return resolucion;
    }

    public void setResolucion(String resolucion) {
        this.resolucion = resolucion;
        actualizarPrecioVenta();
    }

    @Override
    public String toString() {
        return getCodigo() + " | " + getTipo() + " | " + getMarca() + " " + getModelo()
                + " (" + pulgadas + "\", " + resolucion + ")"
                + " | Estado: " + getEstado() + " | Precio: $" + getPrecioVenta();
    }
}
