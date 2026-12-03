package co.edu.unicauca.hidefit.repositorio;

public class DatosException extends RuntimeException {
    public DatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
