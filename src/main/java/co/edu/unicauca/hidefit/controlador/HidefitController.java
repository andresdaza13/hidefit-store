package co.edu.unicauca.hidefit.controlador;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import co.edu.unicauca.hidefit.modelo.*;
import co.edu.unicauca.hidefit.repositorio.DatosException;
import co.edu.unicauca.hidefit.repositorio.HidefitRepository;

@Controller
public class HidefitController {

    private final HidefitRepository repo;

    public HidefitController(HidefitRepository repo) {
        this.repo = repo;
    }

    private Usuario getSesion(HttpSession session) {
        return (Usuario) session.getAttribute("usuarioSesion");
    }

    private boolean esAdmin(Usuario u) {
        return u != null && u.getIdRol() == 1;
    }

    private boolean esStaff(Usuario u) {
        return u != null && (u.getIdRol() == 1 || u.getIdRol() == 2);
    }

    // ==================== 1. SEGURIDAD: LOGIN & LOGOUT ====================
    @GetMapping("/login")
    public String loginForm(HttpSession session) {
        if (getSesion(session) != null) return "redirect:/";
        return "login";
    }

    @PostMapping("/login")
    public String procesarLogin(@RequestParam String correo,
                                @RequestParam String password,
                                HttpSession session,
                                RedirectAttributes flash) {
        try {
            Optional<Usuario> opt = repo.autenticar(correo, password);
            if (opt.isPresent()) {
                session.setAttribute("usuarioSesion", opt.get());
                flash.addFlashAttribute("ok", "Bienvenido a HIDEFIT, " + opt.get().getNombreCompleto() + " (" + opt.get().getRolNombre() + ").");
                return "redirect:/";
            } else {
                flash.addFlashAttribute("error", "Credenciales incorrectas o usuario INACTIVO.");
                return "redirect:/login";
            }
        } catch (DatosException e) {
            flash.addFlashAttribute("error", "Error de conexión Oracle: " + e.getMessage());
            return "redirect:/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes flash) {
        session.invalidate();
        flash.addFlashAttribute("ok", "Sesión cerrada correctamente.");
        return "redirect:/login";
    }

    // ==================== 2. DASHBOARD & VISTA ANALÍTICA ====================
    @GetMapping("/")
    public String dashboard(HttpSession session, Model model) {
        Usuario u = getSesion(session);
        if (u == null) return "redirect:/login";

        model.addAttribute("usuario", u);
        model.addAttribute("analisis", repo.listarAnalisisComercial());
        model.addAttribute("totalProductos", repo.listarProductos(null, null).size());
        model.addAttribute("totalVentas", repo.listarVentas(u.getIdRol() == 3 ? u.getIdUsuario() : null).size());
        return "dashboard";
    }

    // ==================== 3. CATÁLOGO & PRODUCTOS (PKG_PRODUCTO) ====================
    @GetMapping("/productos")
    public String productos(@RequestParam(required = false) Integer cat,
                            @RequestParam(required = false) String estado,
                            HttpSession session, Model model) {
        Usuario u = getSesion(session);
        if (u == null) return "redirect:/login";

        model.addAttribute("usuario", u);
        model.addAttribute("productos", repo.listarProductos(cat, estado));
        model.addAttribute("categorias", repo.listarCategorias());
        model.addAttribute("catActual", cat);
        model.addAttribute("estadoActual", estado);
        model.addAttribute("nuevoProducto", new Producto());
        return "productos";
    }

    @PostMapping("/productos/crear")
    public String crearProducto(@ModelAttribute Producto p, HttpSession session, RedirectAttributes flash) {
        Usuario u = getSesion(session);
        if (!esAdmin(u)) {
            flash.addFlashAttribute("error", "Acceso denegado: Solo ADMINISTRADOR puede crear productos.");
            return "redirect:/productos";
        }
        try {
            int idGen = repo.insertarProducto(p);
            flash.addFlashAttribute("ok", "Producto #" + idGen + " registrado vía PKG_PRODUCTO.");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos";
    }

    @PostMapping("/productos/actualizar")
    public String actualizarProducto(@RequestParam int idProducto,
                                     @RequestParam BigDecimal precioVenta,
                                     @RequestParam int stockMinimo,
                                     @RequestParam String estado,
                                     HttpSession session, RedirectAttributes flash) {
        Usuario u = getSesion(session);
        if (!esAdmin(u)) {
            flash.addFlashAttribute("error", "Acceso denegado: Solo ADMINISTRADOR puede editar productos.");
            return "redirect:/productos";
        }
        try {
            repo.actualizarProducto(idProducto, precioVenta, stockMinimo, estado);
            flash.addFlashAttribute("ok", "Producto #" + idProducto + " actualizado.");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos";
    }

    @PostMapping("/productos/stock")
    public String ajustarStock(@RequestParam int idProducto,
                               @RequestParam int deltaCantidad,
                               HttpSession session, RedirectAttributes flash) {
        Usuario u = getSesion(session);
        if (!esAdmin(u)) {
            flash.addFlashAttribute("error", "Acceso denegado.");
            return "redirect:/productos";
        }
        try {
            repo.ajustarInventario(idProducto, deltaCantidad);
            flash.addFlashAttribute("ok", "Inventario ajustado (Trigger TRG_PRODUCTO_ESTADO_BIU verificó estado).");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos";
    }

    @PostMapping("/productos/eliminar/{id}")
    public String eliminarProducto(@PathVariable int id, HttpSession session, RedirectAttributes flash) {
        Usuario u = getSesion(session);
        if (!esAdmin(u)) {
            flash.addFlashAttribute("error", "Acceso denegado.");
            return "redirect:/productos";
        }
        try {
            repo.eliminarProducto(id);
            flash.addFlashAttribute("ok", "Producto #" + id + " eliminado.");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos";
    }

    // ==================== 4. CATEGORÍAS (PKG_CATEGORIA) ====================
    @GetMapping("/categorias")
    public String categorias(HttpSession session, Model model, RedirectAttributes flash) {
        Usuario u = getSesion(session);
        if (!esAdmin(u)) {
            flash.addFlashAttribute("error", "Acceso restringido a ADMINISTRADOR.");
            return "redirect:/";
        }
        model.addAttribute("usuario", u);
        model.addAttribute("categorias", repo.listarCategorias());
        return "categorias";
    }

    @PostMapping("/categorias/crear")
    public String crearCategoria(@RequestParam String nombre, @RequestParam String descripcion,
                                 HttpSession session, RedirectAttributes flash) {
        if (!esAdmin(getSesion(session))) return "redirect:/";
        try {
            int id = repo.insertarCategoria(nombre, descripcion);
            flash.addFlashAttribute("ok", "Categoría #" + id + " creada (normalizada por Trigger).");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/categorias";
    }

    @PostMapping("/categorias/actualizar")
    public String actualizarCategoria(@RequestParam int idCategoria, @RequestParam String nombre,
                                      @RequestParam String descripcion, HttpSession session, RedirectAttributes flash) {
        if (!esAdmin(getSesion(session))) return "redirect:/";
        try {
            repo.actualizarCategoria(idCategoria, nombre, descripcion);
            flash.addFlashAttribute("ok", "Categoría #" + idCategoria + " actualizada.");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/categorias";
    }

    @PostMapping("/categorias/eliminar/{id}")
    public String eliminarCategoria(@PathVariable int id, HttpSession session, RedirectAttributes flash) {
        if (!esAdmin(getSesion(session))) return "redirect:/";
        try {
            repo.eliminarCategoria(id);
            flash.addFlashAttribute("ok", "Categoría #" + id + " eliminada.");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/categorias";
    }

    // ==================== 5. USUARIOS & ROLES (PKG_USUARIO) ====================
    @GetMapping("/usuarios")
    public String usuarios(@RequestParam(required = false) Integer rol,
                           HttpSession session, Model model, RedirectAttributes flash) {
        Usuario u = getSesion(session);
        if (!esAdmin(u)) {
            flash.addFlashAttribute("error", "Acceso restringido a ADMINISTRADOR.");
            return "redirect:/";
        }
        model.addAttribute("usuario", u);
        model.addAttribute("usuarios", repo.listarUsuarios(rol));
        model.addAttribute("rolActual", rol);
        model.addAttribute("nuevoUsuario", new Usuario());
        return "usuarios";
    }

    @PostMapping("/usuarios/crear")
    public String crearUsuario(@ModelAttribute Usuario nuevo, HttpSession session, RedirectAttributes flash) {
        if (!esAdmin(getSesion(session))) return "redirect:/";
        try {
            int id = repo.insertarUsuario(nuevo);
            flash.addFlashAttribute("ok", "Usuario #" + id + " registrado. Correo normalizado por PKG_USUARIO.");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/usuarios/actualizar")
    public String actualizarUsuario(@RequestParam int idUsuario, @RequestParam String telefono,
                                    @RequestParam String direccion, @RequestParam String estado,
                                    HttpSession session, RedirectAttributes flash) {
        if (!esAdmin(getSesion(session))) return "redirect:/";
        try {
            repo.actualizarUsuario(idUsuario, telefono, direccion, estado);
            flash.addFlashAttribute("ok", "Usuario #" + idUsuario + " actualizado.");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/usuarios/eliminar/{id}")
    public String eliminarUsuario(@PathVariable int id, HttpSession session, RedirectAttributes flash) {
        if (!esAdmin(getSesion(session))) return "redirect:/";
        try {
            repo.eliminarUsuario(id);
            flash.addFlashAttribute("ok", "Usuario #" + id + " eliminado.");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    // ==================== 6. PROVEEDORES & ABASTECIMIENTO N:M (PKG_PROVEEDOR) ====================
    @GetMapping("/proveedores")
    public String proveedores(HttpSession session, Model model, RedirectAttributes flash) {
        Usuario u = getSesion(session);
        if (!esAdmin(u)) {
            flash.addFlashAttribute("error", "Acceso restringido a ADMINISTRADOR.");
            return "redirect:/";
        }
        model.addAttribute("usuario", u);
        model.addAttribute("proveedores", repo.listarProveedores());
        model.addAttribute("convenios", repo.listarConveniosAbastecimiento());
        model.addAttribute("productos", repo.listarProductos(null, null));
        model.addAttribute("nuevoProveedor", new Proveedor());
        return "proveedores";
    }

    @PostMapping("/proveedores/crear")
    public String crearProveedor(@ModelAttribute Proveedor pr, HttpSession session, RedirectAttributes flash) {
        if (!esAdmin(getSesion(session))) return "redirect:/";
        try {
            int id = repo.insertarProveedor(pr);
            flash.addFlashAttribute("ok", "Proveedor #" + id + " creado.");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/proveedores";
    }

    @PostMapping("/proveedores/asignar")
    public String asignarConvenio(@RequestParam int idProducto, @RequestParam int idProveedor,
                                  @RequestParam BigDecimal precioCompra, @RequestParam int diasEntrega,
                                  HttpSession session, RedirectAttributes flash) {
        if (!esAdmin(getSesion(session))) return "redirect:/";
        try {
            repo.asignarProductoProveedor(idProducto, idProveedor, precioCompra, diasEntrega);
            flash.addFlashAttribute("ok", "Convenio N:M registrado/actualizado (Rentabilidad validada por Trigger).");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/proveedores";
    }

    @PostMapping("/proveedores/eliminar/{id}")
    public String eliminarProveedor(@PathVariable int id, HttpSession session, RedirectAttributes flash) {
        if (!esAdmin(getSesion(session))) return "redirect:/";
        try {
            repo.eliminarProveedor(id);
            flash.addFlashAttribute("ok", "Proveedor #" + id + " eliminado.");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/proveedores";
    }

    // ==================== 7. VENTAS & FACTURACIÓN MAESTRO-DETALLE (PKG_VENTA) ====================
    @GetMapping("/ventas")
    public String ventas(HttpSession session, Model model) {
        Usuario u = getSesion(session);
        if (u == null) return "redirect:/login";

        Integer filtroCliente = (u.getIdRol() == 3) ? u.getIdUsuario() : null;
        model.addAttribute("usuario", u);
        model.addAttribute("ventas", repo.listarVentas(filtroCliente));
        model.addAttribute("clientes", repo.listarUsuarios(3));
        model.addAttribute("vendedores", repo.listarUsuarios(2));
        model.addAttribute("hoy", LocalDate.now());
        return "ventas";
    }

    @PostMapping("/ventas/crear")
    public String crearVenta(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaVenta,
                             @RequestParam String metodoPago,
                             @RequestParam String estado,
                             @RequestParam int idCliente,
                             @RequestParam(required = false) Integer idVendedor,
                             HttpSession session, RedirectAttributes flash) {
        Usuario u = getSesion(session);
        if (u == null) return "redirect:/login";

        int clienteFinal = (u.getIdRol() == 3) ? u.getIdUsuario() : idCliente;
        Integer vendedorFinal = (u.getIdRol() == 3) ? null : (u.getIdRol() == 2 ? u.getIdUsuario() : idVendedor);

        try {
            int idVenta = repo.insertarVenta(fechaVenta, metodoPago, estado, clienteFinal, vendedorFinal);
            flash.addFlashAttribute("ok", "Factura #" + idVenta + " creada. Agrega los productos en el detalle.");
            return "redirect:/ventas/" + idVenta;
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/ventas";
        }
    }

    @GetMapping("/ventas/{id}")
    public String detalleVenta(@PathVariable int id, HttpSession session, Model model, RedirectAttributes flash) {
        Usuario u = getSesion(session);
        if (u == null) return "redirect:/login";

        Optional<Venta> opt = repo.buscarVentaPorId(id);
        if (opt.isEmpty()) {
            flash.addFlashAttribute("error", "La venta #" + id + " no existe.");
            return "redirect:/ventas";
        }
        Venta v = opt.get();
        if (u.getIdRol() == 3 && !v.getIdCliente().equals(u.getIdUsuario())) {
            flash.addFlashAttribute("error", "No tienes permiso para ver facturas de otro cliente.");
            return "redirect:/ventas";
        }

        model.addAttribute("usuario", u);
        model.addAttribute("venta", v);
        model.addAttribute("detalles", repo.listarDetallesVenta(id));
        model.addAttribute("productosDisponibles", repo.listarProductos(null, "DISPONIBLE"));
        return "venta_detalle";
    }

    @PostMapping("/ventas/{id}/agregar-item")
    public String agregarItemVenta(@PathVariable int id,
                                   @RequestParam int idProducto,
                                   @RequestParam int cantidad,
                                   HttpSession session, RedirectAttributes flash) {
        if (getSesion(session) == null) return "redirect:/login";
        try {
            repo.insertarDetalleVenta(id, idProducto, cantidad, null);
            flash.addFlashAttribute("ok", "Ítem agregado. Stock y total sincronizados por Triggers PL/SQL.");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ventas/" + id;
    }

    @PostMapping("/ventas/{id}/actualizar-item")
    public String actualizarItemVenta(@PathVariable int id,
                                      @RequestParam int idProducto,
                                      @RequestParam int nuevaCantidad,
                                      HttpSession session, RedirectAttributes flash) {
        if (getSesion(session) == null) return "redirect:/login";
        try {
            repo.actualizarCantidadDetalle(id, idProducto, nuevaCantidad);
            flash.addFlashAttribute("ok", "Cantidad actualizada.");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ventas/" + id;
    }

    @PostMapping("/ventas/{id}/eliminar-item")
    public String eliminarItemVenta(@PathVariable int id,
                                    @RequestParam int idProducto,
                                    HttpSession session, RedirectAttributes flash) {
        if (getSesion(session) == null) return "redirect:/login";
        try {
            repo.eliminarDetalleVenta(id, idProducto);
            flash.addFlashAttribute("ok", "Ítem eliminado y stock restaurado.");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ventas/" + id;
    }

    @PostMapping("/ventas/{id}/estado")
    public String cambiarEstadoVenta(@PathVariable int id,
                                     @RequestParam String nuevoEstado,
                                     HttpSession session, RedirectAttributes flash) {
        if (!esStaff(getSesion(session))) {
            flash.addFlashAttribute("error", "Solo personal autorizado puede cambiar estados de pedido.");
            return "redirect:/ventas/" + id;
        }
        try {
            repo.actualizarEstadoVenta(id, nuevoEstado);
            flash.addFlashAttribute("ok", "Estado cambiado a " + nuevoEstado + " (Si se canceló, el Trigger devolvió el stock).");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ventas/" + id;
    }

    @PostMapping("/ventas/{id}/eliminar")
    public String eliminarVenta(@PathVariable int id, HttpSession session, RedirectAttributes flash) {
        if (!esAdmin(getSesion(session))) {
            flash.addFlashAttribute("error", "Solo ADMINISTRADOR puede eliminar facturas pendientes.");
            return "redirect:/ventas";
        }
        try {
            repo.eliminarVenta(id);
            flash.addFlashAttribute("ok", "Factura #" + id + " eliminada.");
        } catch (DatosException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ventas";
    }

    // ==================== 8. DICCIONARIO DE DATOS ORACLE ====================
    @GetMapping("/diccionario")
    public String diccionario(HttpSession session, Model model, RedirectAttributes flash) {
        Usuario u = getSesion(session);
        if (!esAdmin(u)) {
            flash.addFlashAttribute("error", "El Diccionario de Datos Oracle es exclusivo de ADMINISTRADOR.");
            return "redirect:/";
        }
        model.addAttribute("usuario", u);
        model.addAttribute("tablas", repo.consultarDiccionarioTablas());
        model.addAttribute("objetos", repo.consultarDiccionarioObjetos());
        return "diccionario";
    }
}
