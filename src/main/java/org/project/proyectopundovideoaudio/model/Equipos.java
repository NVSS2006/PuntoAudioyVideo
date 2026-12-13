package org.project.proyectopundovideoaudio.model;

public abstract class Equipos {

    private String codigo;
    private String tipo;
    private String proveedor;
    private String marca;
    private String modelo;
    private int costoCompra;
    private String estado;
    private int precioVenta;
    private Proveedor proveedorObj;

    public Proveedor getProveedorObj() {
        return proveedorObj;
    }

    private String codigoProveedor;

    public String getCodigoProveedor() {
        return codigoProveedor;
    }

    public void setCodigoProveedor(String codigoProveedor) {
        this.codigoProveedor = codigoProveedor;
    }

    public void setProveedorObj(Proveedor proveedorObj) {
        this.proveedorObj = proveedorObj;
        if (proveedorObj != null) {
            if (proveedorObj.getNombre() != null) {
                this.proveedor = proveedorObj.getNombre();
            }
            if (proveedorObj.getCodigo() != null) {
                this.codigoProveedor = proveedorObj.getCodigo();
            }
        }
    }

    protected Equipos() {
        this.estado = "Recibido";
    }

    protected Equipos(String codigo, String tipo, String proveedor, String marca,
                      String modelo, int costoCompra) {
        this.codigo = codigo;
        this.tipo = tipo;
        this.proveedor = proveedor;
        this.marca = marca;
        this.modelo = modelo;
        this.costoCompra = costoCompra;
        this.estado = "Recibido";
    }

    protected Equipos(String codigo, String tipo, String proveedor, String marca,
                      String modelo, int costoCompra, String estado, int precioVenta) {
        this.codigo = codigo;
        this.tipo = tipo;
        this.proveedor = proveedor;
        this.marca = marca;
        this.modelo = modelo;
        this.costoCompra = costoCompra;
        this.estado = estado;
        this.precioVenta = precioVenta;
    }

    public abstract int calcularPrecioVenta();

    public void actualizarPrecioVenta() {
        this.precioVenta = calcularPrecioVenta();
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getProveedor() {
        return proveedor;
    }

    public void setProveedor(String proveedor) {
        this.proveedor = proveedor;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getCostoCompra() {
        return costoCompra;
    }

    public void setCostoCompra(int costoCompra) {
        this.costoCompra = costoCompra;
        actualizarPrecioVenta();
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(int precioVenta) {
        this.precioVenta = precioVenta;
    }

    @Override
    public String toString() {
        return codigo + " | " + tipo + " | " + marca + " " + modelo
                + " | Estado: " + estado + " | Precio: $" + precioVenta;
    }
}