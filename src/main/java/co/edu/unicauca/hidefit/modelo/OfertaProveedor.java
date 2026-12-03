package co.edu.unicauca.hidefit.modelo;

import java.math.BigDecimal;

public record OfertaProveedor(
        Integer idProducto,
        String productoNombre,
        Integer idProveedor,
        String proveedorEmpresa,
        BigDecimal precioCompra,
        String costoCop,
        Integer diasEntrega
) {}
