package co.edu.unicauca.hidefit.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

public class Venta {
    private Integer idVenta;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaVenta;
    private String fechaFormateada;
    private BigDecimal valorTotal;
    private String totalCop;
    private String metodoPago;
    private String estado;
    private Integer idCliente;
    private String clienteNombre;
    private Integer idVendedor;
    private String canalAtencion;

    public Integer getIdVenta() { return idVenta; }
    public void setIdVenta(Integer idVenta) { this.idVenta = idVenta; }
    public LocalDate getFechaVenta() { return fechaVenta; }
    public void setFechaVenta(LocalDate fechaVenta) { this.fechaVenta = fechaVenta; }
    public String getFechaFormateada() { return fechaFormateada; }
    public void setFechaFormateada(String fechaFormateada) { this.fechaFormateada = fechaFormateada; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public String getTotalCop() { return totalCop; }
    public void setTotalCop(String totalCop) { this.totalCop = totalCop; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }
    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
    public Integer getIdVendedor() { return idVendedor; }
    public void setIdVendedor(Integer idVendedor) { this.idVendedor = idVendedor; }
    public String getCanalAtencion() { return canalAtencion; }
    public void setCanalAtencion(String canalAtencion) { this.canalAtencion = canalAtencion; }
}
