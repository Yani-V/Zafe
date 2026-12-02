package com.zafe.app;

import com.google.gson.annotations.SerializedName;

/**
 * Producto tal como lo devuelve y recibe la API (mismos nombres que el JSON).
 * Los campos null no se envían en el POST/PUT (Gson los omite), por eso
 * id y fecha_vencimiento pueden quedar vacíos.
 */
public class Producto {

    @SerializedName("id")
    private Integer id;

    @SerializedName("nombre")
    private String nombre;

    @SerializedName("codigo_barras")
    private String codigoBarras;

    @SerializedName("cantidad_stock")
    private int cantidadStock;

    @SerializedName("stock_minimo")
    private int stockMinimo;

    @SerializedName("fecha_ingreso")
    private String fechaIngreso;

    // Formato AAAA-MM-DD. Puede venir null (producto sin vencimiento).
    @SerializedName("fecha_vencimiento")
    private String fechaVencimiento;

    @SerializedName("proveedor")
    private String proveedor;

    @SerializedName("ubicacion")
    private String ubicacion;

    // La API lo manda como texto ("1800.00"); Gson lo convierte a double.
    @SerializedName("precio_unitario")
    private double precioUnitario;

    public Producto() { }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCodigoBarras() { return codigoBarras; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }

    public int getCantidadStock() { return cantidadStock; }
    public void setCantidadStock(int cantidadStock) { this.cantidadStock = cantidadStock; }

    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }

    public String getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(String fechaIngreso) { this.fechaIngreso = fechaIngreso; }

    public String getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(String fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    public String getProveedor() { return proveedor; }
    public void setProveedor(String proveedor) { this.proveedor = proveedor; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }
}