package co.edu.unicauca.hidefit.repositorio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import co.edu.unicauca.hidefit.modelo.*;

public interface HidefitRepository {
    // Seguridad / Autenticación
    Optional<Usuario> autenticar(String correo, String password);

    // Usuarios (PKG_USUARIO)
    List<Usuario> listarUsuarios(Integer idRol);
    Optional<Usuario> buscarUsuarioPorId(int idUsuario);
    int insertarUsuario(Usuario u);
    void actualizarUsuario(int idUsuario, String telefono, String direccion, String estado);
    void eliminarUsuario(int idUsuario);

    // Categorías (PKG_CATEGORIA)
    List<Categoria> listarCategorias();
    int insertarCategoria(String nombre, String descripcion);
    void actualizarCategoria(int idCategoria, String nombre, String descripcion);
    void eliminarCategoria(int idCategoria);

    // Productos (PKG_PRODUCTO)
    List<Producto> listarProductos(Integer idCategoria, String estado);
    Optional<Producto> buscarProductoPorId(int idProducto);
    int insertarProducto(Producto p);
    void actualizarProducto(int idProducto, BigDecimal precioVenta, Integer stockMinimo, String estado);
    void ajustarInventario(int idProducto, int deltaCantidad);
    void eliminarProducto(int idProducto);

    // Proveedores y relación N:M (PKG_PROVEEDOR)
    List<Proveedor> listarProveedores();
    int insertarProveedor(Proveedor pr);
    void actualizarProveedor(int idProveedor, String contacto, String telefono, String direccion);
    void eliminarProveedor(int idProveedor);
    void asignarProductoProveedor(int idProducto, int idProveedor, BigDecimal precioCompra, int diasEntrega);
    List<OfertaProveedor> consultarOfertasProducto(int idProducto);
    List<OfertaProveedor> listarConveniosAbastecimiento();

    // Ventas y Facturación (PKG_VENTA & PKG_DETALLE_VENTA)
    List<Venta> listarVentas(Integer idClienteFiltro);
    Optional<Venta> buscarVentaPorId(int idVenta);
    int insertarVenta(LocalDate fechaVenta, String metodoPago, String estado, int idCliente, Integer idVendedor);
    void actualizarEstadoVenta(int idVenta, String nuevoEstado);
    void eliminarVenta(int idVenta);

    List<DetalleVenta> listarDetallesVenta(int idVenta);
    void insertarDetalleVenta(int idVenta, int idProducto, int cantidad, BigDecimal precioUnitario);
    void actualizarCantidadDetalle(int idVenta, int idProducto, int nuevaCantidad);
    void eliminarDetalleVenta(int idVenta, int idProducto);

    // Vista Analítica y Diccionario de Datos Oracle
    List<AnalisisComercial> listarAnalisisComercial();
    List<DiccionarioTabla> consultarDiccionarioTablas();
    List<DiccionarioObjeto> consultarDiccionarioObjetos();
}
