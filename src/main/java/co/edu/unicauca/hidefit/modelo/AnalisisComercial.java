package co.edu.unicauca.hidefit.modelo;

import java.math.BigDecimal;

public record AnalisisComercial(
        String categoria,
        Integer idProducto,
        String producto,
        String marca,
        String estadoProducto,
        Integer stockActual,
        Integer stockMinimo,
        String precioVentaCop,
        Integer numeroPedidos,
        Integer unidadesVendidas,
        BigDecimal ingresosBrutosNum,
        String ingresosBrutosCop,
        BigDecimal mejorCostoProveedor
) {}
