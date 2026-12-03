package co.edu.unicauca.hidefit.modelo;

public record DetalleVenta(
        Integer idVenta,
        Integer idProducto,
        String producto,
        String marca,
        Integer cantidad,
        String precioUnitCop,
        String subtotalCop
) {}
