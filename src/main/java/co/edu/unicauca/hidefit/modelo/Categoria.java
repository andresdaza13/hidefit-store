package co.edu.unicauca.hidefit.modelo;

public class Categoria {
    private Integer idCategoria;
    private String nombre;
    private String descripcion;
    private Integer productosAsociados;

    public Integer getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getProductosAsociados() { return productosAsociados; }
    public void setProductosAsociados(Integer productosAsociados) { this.productosAsociados = productosAsociados; }
}
