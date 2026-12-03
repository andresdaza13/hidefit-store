package co.edu.unicauca.hidefit.repositorio;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.sql.DataSource;

import org.springframework.stereotype.Repository;

import co.edu.unicauca.hidefit.modelo.*;
import oracle.jdbc.OracleTypes;

@Repository
public class OracleHidefitRepository implements HidefitRepository {

    private final DataSource dataSource;

    public OracleHidefitRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // ==================== AUTENTICACIÓN ====================
    @Override
    public Optional<Usuario> autenticar(String correo, String password) {
        String sql = "SELECT u.id_usuario, u.nombre, u.apellido, u.correo, u.telefono, u.direccion, " +
                     "u.estado, u.fecha_registro, u.id_rol, r.nombre AS rol_nombre " +
                     "FROM USUARIO u INNER JOIN ROL r ON u.id_rol = r.id_rol " +
                     "WHERE LOWER(TRIM(u.correo)) = LOWER(TRIM(?)) AND u.password = ? AND u.estado = 'ACTIVO'";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapUsuario(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    // ==================== USUARIOS (PKG_USUARIO) ====================
    @Override
    public List<Usuario> listarUsuarios(Integer idRol) {
        String sql = "SELECT u.id_usuario, u.nombre, u.apellido, u.correo, u.telefono, u.direccion, " +
                     "u.estado, u.fecha_registro, u.id_rol, r.nombre AS rol_nombre " +
                     "FROM USUARIO u INNER JOIN ROL r ON u.id_rol = r.id_rol " +
                     (idRol != null ? "WHERE u.id_rol = ? " : "") +
                     "ORDER BY u.id_usuario ASC";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (idRol != null) ps.setInt(1, idRol);
            List<Usuario> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapUsuario(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public Optional<Usuario> buscarUsuarioPorId(int idUsuario) {
        String sql = "SELECT u.id_usuario, u.nombre, u.apellido, u.correo, u.telefono, u.direccion, " +
                     "u.estado, u.fecha_registro, u.id_rol, r.nombre AS rol_nombre " +
                     "FROM USUARIO u INNER JOIN ROL r ON u.id_rol = r.id_rol WHERE u.id_usuario = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapUsuario(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public int insertarUsuario(Usuario u) {
        String sql = "{call PKG_USUARIO.pr_insertar_usuario(?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, u.getNombre());
            cs.setString(2, u.getApellido());
            cs.setString(3, u.getCorreo());
            cs.setString(4, u.getTelefono());
            cs.setString(5, u.getDireccion());
            cs.setString(6, u.getPassword());
            cs.setInt(7, u.getIdRol() != null ? u.getIdRol() : 3);
            cs.registerOutParameter(8, Types.NUMERIC);
            cs.execute();
            return cs.getInt(8);
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public void actualizarUsuario(int idUsuario, String telefono, String direccion, String estado) {
        String sql = "{call PKG_USUARIO.pr_actualizar_usuario(?, ?, ?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idUsuario);
            cs.setString(2, telefono);
            cs.setString(3, direccion);
            cs.setString(4, estado);
            cs.execute();
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public void eliminarUsuario(int idUsuario) {
        String sql = "{call PKG_USUARIO.pr_eliminar_usuario(?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idUsuario);
            cs.execute();
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    // ==================== CATEGORÍAS (PKG_CATEGORIA) ====================
    @Override
    public List<Categoria> listarCategorias() {
        String sql = "{call PKG_CATEGORIA.pr_consultar_categorias(?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.registerOutParameter(1, OracleTypes.CURSOR);
            cs.execute();
            List<Categoria> lista = new ArrayList<>();
            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs.next()) {
                    Categoria c = new Categoria();
                    c.setIdCategoria(rs.getInt("ID_CATEGORIA"));
                    c.setNombre(rs.getString("NOMBRE"));
                    c.setDescripcion(rs.getString("DESCRIPCION"));
                    c.setProductosAsociados(rs.getInt("PRODUCTOS_ASOCIADOS"));
                    lista.add(c);
                }
            }
            return lista;
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public int insertarCategoria(String nombre, String descripcion) {
        String sql = "{call PKG_CATEGORIA.pr_insertar_categoria(?, ?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, nombre);
            cs.setString(2, descripcion);
            cs.registerOutParameter(3, Types.NUMERIC);
            cs.execute();
            return cs.getInt(3);
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public void actualizarCategoria(int idCategoria, String nombre, String descripcion) {
        String sql = "{call PKG_CATEGORIA.pr_actualizar_categoria(?, ?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idCategoria);
            cs.setString(2, nombre);
            cs.setString(3, descripcion);
            cs.execute();
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public void eliminarCategoria(int idCategoria) {
        String sql = "{call PKG_CATEGORIA.pr_eliminar_categoria(?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idCategoria);
            cs.execute();
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    // ==================== PRODUCTOS (PKG_PRODUCTO) ====================
    @Override
    public List<Producto> listarProductos(Integer idCategoria, String estado) {
        StringBuilder sb = new StringBuilder(
            "SELECT p.id_producto, p.nombre, p.descripcion, p.marca, p.precio_venta, " +
            "PKG_VENTA.fn_formatear_moneda(p.precio_venta) AS precio_formateado, " +
            "p.stock_actual, p.stock_minimo, p.estado, p.id_categoria, c.nombre AS categoria_nombre " +
            "FROM PRODUCTO p INNER JOIN CATEGORIA c ON p.id_categoria = c.id_categoria WHERE 1=1 "
        );
        if (idCategoria != null) sb.append("AND p.id_categoria = ? ");
        if (estado != null && !estado.isBlank()) sb.append("AND p.estado = ? ");
        sb.append("ORDER BY p.id_producto ASC");

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sb.toString())) {
            int idx = 1;
            if (idCategoria != null) ps.setInt(idx++, idCategoria);
            if (estado != null && !estado.isBlank()) ps.setString(idx++, estado);

            List<Producto> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Producto p = new Producto();
                    p.setIdProducto(rs.getInt("ID_PRODUCTO"));
                    p.setNombre(rs.getString("NOMBRE"));
                    p.setDescripcion(rs.getString("DESCRIPCION"));
                    p.setMarca(rs.getString("MARCA"));
                    p.setPrecioVenta(rs.getBigDecimal("PRECIO_VENTA"));
                    p.setPrecioFormateado(rs.getString("PRECIO_FORMATEADO"));
                    p.setStockActual(rs.getInt("STOCK_ACTUAL"));
                    p.setStockMinimo(rs.getInt("STOCK_MINIMO"));
                    p.setEstado(rs.getString("ESTADO"));
                    p.setIdCategoria(rs.getInt("ID_CATEGORIA"));
                    p.setCategoriaNombre(rs.getString("CATEGORIA_NOMBRE"));
                    lista.add(p);
                }
            }
            return lista;
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public Optional<Producto> buscarProductoPorId(int idProducto) {
        return listarProductos(null, null).stream()
                .filter(p -> p.getIdProducto() == idProducto)
                .findFirst();
    }

    @Override
    public int insertarProducto(Producto p) {
        String sql = "{call PKG_PRODUCTO.pr_insertar_producto(?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, p.getNombre());
            cs.setString(2, p.getDescripcion());
            cs.setString(3, p.getMarca());
            cs.setBigDecimal(4, p.getPrecioVenta());
            cs.setInt(5, p.getStockActual());
            cs.setInt(6, p.getStockMinimo());
            cs.setInt(7, p.getIdCategoria());
            cs.registerOutParameter(8, Types.NUMERIC);
            cs.execute();
            return cs.getInt(8);
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public void actualizarProducto(int idProducto, BigDecimal precioVenta, Integer stockMinimo, String estado) {
        String sql = "{call PKG_PRODUCTO.pr_actualizar_producto(?, ?, ?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idProducto);
            if (precioVenta != null) cs.setBigDecimal(2, precioVenta); else cs.setNull(2, Types.DECIMAL);
            if (stockMinimo != null) cs.setInt(3, stockMinimo); else cs.setNull(3, Types.INTEGER);
            cs.setString(4, estado);
            cs.execute();
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public void ajustarInventario(int idProducto, int deltaCantidad) {
        String sql = "{call PKG_PRODUCTO.pr_ajustar_inventario(?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idProducto);
            cs.setInt(2, deltaCantidad);
            cs.execute();
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public void eliminarProducto(int idProducto) {
        String sql = "{call PKG_PRODUCTO.pr_eliminar_producto(?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idProducto);
            cs.execute();
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    // ==================== PROVEEDORES N:M (PKG_PROVEEDOR) ====================
    @Override
    public List<Proveedor> listarProveedores() {
        String sql = "SELECT id_proveedor, nombre_empresa, contacto, telefono, direccion, correo " +
                     "FROM PROVEEDOR ORDER BY id_proveedor ASC";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Proveedor> lista = new ArrayList<>();
            while (rs.next()) {
                Proveedor pr = new Proveedor();
                pr.setIdProveedor(rs.getInt("ID_PROVEEDOR"));
                pr.setNombreEmpresa(rs.getString("NOMBRE_EMPRESA"));
                pr.setContacto(rs.getString("CONTACTO"));
                pr.setTelefono(rs.getString("TELEFONO"));
                pr.setDireccion(rs.getString("DIRECCION"));
                pr.setCorreo(rs.getString("CORREO"));
                lista.add(pr);
            }
            return lista;
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public int insertarProveedor(Proveedor pr) {
        String sql = "{call PKG_PROVEEDOR.pr_insertar_proveedor(?, ?, ?, ?, ?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, pr.getNombreEmpresa());
            cs.setString(2, pr.getContacto());
            cs.setString(3, pr.getTelefono());
            cs.setString(4, pr.getDireccion());
            cs.setString(5, pr.getCorreo());
            cs.registerOutParameter(6, Types.NUMERIC);
            cs.execute();
            return cs.getInt(6);
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public void actualizarProveedor(int idProveedor, String contacto, String telefono, String direccion) {
        String sql = "{call PKG_PROVEEDOR.pr_actualizar_proveedor(?, ?, ?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idProveedor);
            cs.setString(2, contacto);
            cs.setString(3, telefono);
            cs.setString(4, direccion);
            cs.execute();
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public void eliminarProveedor(int idProveedor) {
        String sql = "{call PKG_PROVEEDOR.pr_eliminar_proveedor(?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idProveedor);
            cs.execute();
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public void asignarProductoProveedor(int idProducto, int idProveedor, BigDecimal precioCompra, int diasEntrega) {
        String sql = "{call PKG_PROVEEDOR.pr_asignar_producto_proveedor(?, ?, ?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idProducto);
            cs.setInt(2, idProveedor);
            cs.setBigDecimal(3, precioCompra);
            cs.setInt(4, diasEntrega);
            cs.execute();
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public List<OfertaProveedor> consultarOfertasProducto(int idProducto) {
        String sql = "{call PKG_PROVEEDOR.pr_consultar_ofertas_producto(?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idProducto);
            cs.registerOutParameter(2, OracleTypes.CURSOR);
            cs.execute();
            List<OfertaProveedor> lista = new ArrayList<>();
            try (ResultSet rs = (ResultSet) cs.getObject(2)) {
                while (rs.next()) {
                    lista.add(new OfertaProveedor(
                            idProducto, null, null,
                            rs.getString("PROVEEDOR"),
                            null,
                            rs.getString("COSTO_COP"),
                            rs.getInt("DIAS_ENTREGA")
                    ));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public List<OfertaProveedor> listarConveniosAbastecimiento() {
        String sql = "SELECT pp.id_producto, p.nombre AS producto_nombre, pp.id_proveedor, " +
                     "pr.nombre_empresa AS proveedor_empresa, pp.precio_compra, " +
                     "PKG_VENTA.fn_formatear_moneda(pp.precio_compra) AS costo_cop, pp.dias_entrega " +
                     "FROM PRODUCTO_PROVEEDOR pp " +
                     "INNER JOIN PRODUCTO p ON pp.id_producto = p.id_producto " +
                     "INNER JOIN PROVEEDOR pr ON pp.id_proveedor = pr.id_proveedor " +
                     "ORDER BY p.nombre ASC, pp.precio_compra ASC";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<OfertaProveedor> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new OfertaProveedor(
                        rs.getInt("ID_PRODUCTO"),
                        rs.getString("PRODUCTO_NOMBRE"),
                        rs.getInt("ID_PROVEEDOR"),
                        rs.getString("PROVEEDOR_EMPRESA"),
                        rs.getBigDecimal("PRECIO_COMPRA"),
                        rs.getString("COSTO_COP"),
                        rs.getInt("DIAS_ENTREGA")
                ));
            }
            return lista;
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    // ==================== VENTAS Y FACTURACIÓN (PKG_VENTA & PKG_DETALLE_VENTA) ====================
    @Override
    public List<Venta> listarVentas(Integer idClienteFiltro) {
        String sql = "SELECT v.id_venta, v.fecha_venta, TO_CHAR(v.fecha_venta, 'DD/MM/YYYY') AS fecha_formateada, " +
                     "v.valor_total, PKG_VENTA.fn_formatear_moneda(v.valor_total) AS total_cop, " +
                     "v.metodo_pago, v.estado, v.id_cliente, " +
                     "u_cli.nombre || ' ' || u_cli.apellido AS cliente_nombre, v.id_vendedor, " +
                     "NVL(u_ven.nombre || ' ' || u_ven.apellido, 'CANAL VIRTUAL (WEB)') AS canal_atencion " +
                     "FROM VENTA v " +
                     "INNER JOIN USUARIO u_cli ON v.id_cliente = u_cli.id_usuario " +
                     "LEFT JOIN USUARIO u_ven ON v.id_vendedor = u_ven.id_usuario " +
                     (idClienteFiltro != null ? "WHERE v.id_cliente = ? " : "") +
                     "ORDER BY v.fecha_venta DESC, v.id_venta DESC";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (idClienteFiltro != null) ps.setInt(1, idClienteFiltro);
            List<Venta> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Venta v = new Venta();
                    v.setIdVenta(rs.getInt("ID_VENTA"));
                    v.setFechaVenta(rs.getDate("FECHA_VENTA").toLocalDate());
                    v.setFechaFormateada(rs.getString("FECHA_FORMATEADA"));
                    v.setValorTotal(rs.getBigDecimal("VALOR_TOTAL"));
                    v.setTotalCop(rs.getString("TOTAL_COP"));
                    v.setMetodoPago(rs.getString("METODO_PAGO"));
                    v.setEstado(rs.getString("ESTADO"));
                    v.setIdCliente(rs.getInt("ID_CLIENTE"));
                    v.setClienteNombre(rs.getString("CLIENTE_NOMBRE"));
                    v.setIdVendedor(rs.getObject("ID_VENDEDOR") == null ? null : rs.getInt("ID_VENDEDOR"));
                    v.setCanalAtencion(rs.getString("CANAL_ATENCION"));
                    lista.add(v);
                }
            }
            return lista;
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public Optional<Venta> buscarVentaPorId(int idVenta) {
        return listarVentas(null).stream().filter(v -> v.getIdVenta() == idVenta).findFirst();
    }

    @Override
    public int insertarVenta(LocalDate fechaVenta, String metodoPago, String estado, int idCliente, Integer idVendedor) {
        String sql = "{call PKG_VENTA.pr_insertar_venta(?, ?, ?, ?, ?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            if (fechaVenta != null) cs.setDate(1, Date.valueOf(fechaVenta)); else cs.setNull(1, Types.DATE);
            cs.setString(2, metodoPago);
            cs.setString(3, estado);
            cs.setInt(4, idCliente);
            if (idVendedor != null) cs.setInt(5, idVendedor); else cs.setNull(5, Types.INTEGER);
            cs.registerOutParameter(6, Types.NUMERIC);
            cs.execute();
            return cs.getInt(6);
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public void actualizarEstadoVenta(int idVenta, String nuevoEstado) {
        String sql = "{call PKG_VENTA.pr_actualizar_estado_venta(?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idVenta);
            cs.setString(2, nuevoEstado);
            cs.execute();
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public void eliminarVenta(int idVenta) {
        String sql = "{call PKG_VENTA.pr_eliminar_venta(?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idVenta);
            cs.execute();
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public List<DetalleVenta> listarDetallesVenta(int idVenta) {
        String sql = "{call PKG_DETALLE_VENTA.pr_consultar_detalles_venta(?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idVenta);
            cs.registerOutParameter(2, OracleTypes.CURSOR);
            cs.execute();
            List<DetalleVenta> lista = new ArrayList<>();
            try (ResultSet rs = (ResultSet) cs.getObject(2)) {
                while (rs.next()) {
                    lista.add(new DetalleVenta(
                            rs.getInt("ID_VENTA"),
                            rs.getInt("ID_PRODUCTO"),
                            rs.getString("PRODUCTO"),
                            rs.getString("MARCA"),
                            rs.getInt("CANTIDAD"),
                            rs.getString("PRECIO_UNIT_COP"),
                            rs.getString("SUBTOTAL_COP")
                    ));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public void insertarDetalleVenta(int idVenta, int idProducto, int cantidad, BigDecimal precioUnitario) {
        String sql = "{call PKG_DETALLE_VENTA.pr_insertar_detalle(?, ?, ?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idVenta);
            cs.setInt(2, idProducto);
            cs.setInt(3, cantidad);
            if (precioUnitario != null) cs.setBigDecimal(4, precioUnitario); else cs.setNull(4, Types.DECIMAL);
            cs.execute();
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public void actualizarCantidadDetalle(int idVenta, int idProducto, int nuevaCantidad) {
        String sql = "{call PKG_DETALLE_VENTA.pr_actualizar_cantidad_detalle(?, ?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idVenta);
            cs.setInt(2, idProducto);
            cs.setInt(3, nuevaCantidad);
            cs.execute();
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public void eliminarDetalleVenta(int idVenta, int idProducto) {
        String sql = "{call PKG_DETALLE_VENTA.pr_eliminar_detalle(?, ?)}";
        try (Connection con = dataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idVenta);
            cs.setInt(2, idProducto);
            cs.execute();
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    // ==================== VISTA ANALÍTICA & DICCIONARIO DE DATOS ====================
    @Override
    public List<AnalisisComercial> listarAnalisisComercial() {
        String sql = "SELECT categoria, id_producto, producto, marca, estado_producto, " +
                     "stock_actual, stock_minimo, precio_venta_cop, numero_pedidos, " +
                     "unidades_vendidas, ingresos_brutos_num, ingresos_brutos_cop, mejor_costo_proveedor " +
                     "FROM VW_ANALISIS_COMERCIAL_HIDEFIT " +
                     "WHERE id_producto IS NOT NULL " +
                     "ORDER BY ingresos_brutos_num DESC, producto ASC";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<AnalisisComercial> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new AnalisisComercial(
                        rs.getString("CATEGORIA"),
                        rs.getInt("ID_PRODUCTO"),
                        rs.getString("PRODUCTO"),
                        rs.getString("MARCA"),
                        rs.getString("ESTADO_PRODUCTO"),
                        rs.getInt("STOCK_ACTUAL"),
                        rs.getInt("STOCK_MINIMO"),
                        rs.getString("PRECIO_VENTA_COP"),
                        rs.getInt("NUMERO_PEDIDOS"),
                        rs.getInt("UNIDADES_VENDIDAS"),
                        rs.getBigDecimal("INGRESOS_BRUTOS_NUM"),
                        rs.getString("INGRESOS_BRUTOS_COP"),
                        rs.getBigDecimal("MEJOR_COSTO_PROVEEDOR")
                ));
            }
            return lista;
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public List<DiccionarioTabla> consultarDiccionarioTablas() {
        String sql = "SELECT t.table_name AS tabla, " +
                     "COUNT(DISTINCT c.column_id) AS columnas, " +
                     "COUNT(DISTINCT CASE WHEN r.constraint_type = 'P' THEN r.constraint_name END) AS pk, " +
                     "COUNT(DISTINCT CASE WHEN r.constraint_type = 'R' THEN r.constraint_name END) AS fk, " +
                     "COUNT(DISTINCT CASE WHEN r.constraint_type = 'C' THEN r.constraint_name END) AS checks_nn, " +
                     "COUNT(DISTINCT CASE WHEN r.constraint_type = 'U' THEN r.constraint_name END) AS uniques " +
                     "FROM USER_TABLES t " +
                     "INNER JOIN USER_TAB_COLUMNS c ON t.table_name = c.table_name " +
                     "LEFT JOIN USER_CONSTRAINTS r ON t.table_name = r.table_name " +
                     "GROUP BY t.table_name ORDER BY t.table_name ASC";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<DiccionarioTabla> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new DiccionarioTabla(
                        rs.getString("TABLA"),
                        rs.getInt("COLUMNAS"),
                        rs.getInt("PK"),
                        rs.getInt("FK"),
                        rs.getInt("CHECKS_NN"),
                        rs.getInt("UNIQUES")
                ));
            }
            return lista;
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    @Override
    public List<DiccionarioObjeto> consultarDiccionarioObjetos() {
        String sql = "SELECT o.object_type AS tipo_objeto, " +
                     "o.object_name AS nombre_objeto, " +
                     "NVL(p.procedure_name, '(Objeto principal)') AS procedimiento_o_funcion, " +
                     "o.status AS estado " +
                     "FROM USER_OBJECTS o " +
                     "LEFT JOIN USER_PROCEDURES p ON o.object_name = p.object_name AND o.object_type = 'PACKAGE' " +
                     "WHERE o.object_type IN ('PACKAGE', 'PACKAGE BODY', 'TRIGGER', 'VIEW', 'SEQUENCE', 'INDEX') " +
                     "ORDER BY o.object_type ASC, o.object_name ASC, p.subprogram_id ASC";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<DiccionarioObjeto> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new DiccionarioObjeto(
                        rs.getString("TIPO_OBJETO"),
                        rs.getString("NOMBRE_OBJETO"),
                        rs.getString("PROCEDIMIENTO_O_FUNCION"),
                        rs.getString("ESTADO")
                ));
            }
            return lista;
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    // ==================== AUXILIARES ====================
    private Usuario mapUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("ID_USUARIO"));
        u.setNombre(rs.getString("NOMBRE"));
        u.setApellido(rs.getString("APELLIDO"));
        u.setCorreo(rs.getString("CORREO"));
        u.setTelefono(rs.getString("TELEFONO"));
        u.setDireccion(rs.getString("DIRECCION"));
        u.setEstado(rs.getString("ESTADO"));
        if (rs.getDate("FECHA_REGISTRO") != null) {
            u.setFechaRegistro(rs.getDate("FECHA_REGISTRO").toLocalDate());
        }
        u.setIdRol(rs.getInt("ID_ROL"));
        u.setRolNombre(rs.getString("ROL_NOMBRE"));
        return u;
    }

    private DatosException traducir(SQLException e) {
        int codigo = e.getErrorCode();
        String mensaje;
        if (codigo >= 20000 && codigo <= 20999) {
            String primeraLinea = e.getMessage().split("\n")[0];
            mensaje = primeraLinea.substring(primeraLinea.indexOf(':') + 1).trim();
        } else {
            mensaje = switch (codigo) {
                case 1     -> "Registro duplicado: ya existe un valor único idéntico en Oracle.";
                case 1400  -> "Falta un dato obligatorio (restricción NOT NULL).";
                case 2290  -> "El valor ingresado viola una regla de validación (CHECK).";
                case 2291  -> "Referencia inválida: el registro padre asociado no existe (FK).";
                case 2292  -> "No se puede eliminar porque existen registros dependientes asociados.";
                default    -> e.getMessage();
            };
        }
        return new DatosException(mensaje, e);
    }
}
