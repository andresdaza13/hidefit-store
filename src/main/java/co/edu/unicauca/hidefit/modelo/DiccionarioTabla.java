package co.edu.unicauca.hidefit.modelo;

public record DiccionarioTabla(
        String tabla,
        int columnas,
        int pk,
        int fk,
        int checksNn,
        int uniques
) {}
