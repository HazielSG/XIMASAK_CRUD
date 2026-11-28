package com.ximasak.ximasak_backend.auditoria;

import com.ximasak.ximasak_backend.services.AuditoriaService;
import com.ximasak.ximasak_backend.models.CitaModel;
import com.ximasak.ximasak_backend.models.MovimientoStockModel;
import com.ximasak.ximasak_backend.models.ServicioTecnicoModel;
import com.ximasak.ximasak_backend.repositories.IClienteRepository;
import com.ximasak.ximasak_backend.repositories.IProductoRepository;
import com.ximasak.ximasak_backend.repositories.ITecnicoRepository;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.beans.Introspector;
import java.lang.reflect.Method;
import java.time.temporal.TemporalAccessor;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;

/** Registra los datos reales de operaciones CRUD y compara valores anteriores/nuevos. */
@Aspect
@Component
public class AuditoriaAspect {
    private static final int MAX_DESCRIPCION = 500;
    private final AuditoriaService auditoria;
    private final IProductoRepository productos;
    private final IClienteRepository clientes;
    private final ITecnicoRepository tecnicos;

    public AuditoriaAspect(AuditoriaService auditoria, IProductoRepository productos,
                           IClienteRepository clientes, ITecnicoRepository tecnicos) {
        this.auditoria = auditoria;
        this.productos = productos;
        this.clientes = clientes;
        this.tecnicos = tecnicos;
    }

    @Around("(execution(public * com.ximasak.ximasak_backend.services..*.registrar(..)) || "
            + "execution(public * com.ximasak.ximasak_backend.services..*.actualizar(..)) || "
            + "execution(public * com.ximasak.ximasak_backend.services..*.eliminar(..)) || "
            + "execution(public * com.ximasak.ximasak_backend.services.CitaService.cambiarEstado(..))) "
            + "&& !within(com.ximasak.ximasak_backend.services.AuditoriaService)")
    public Object auditarOperacion(ProceedingJoinPoint pjp) throws Throwable {
        String metodo = pjp.getSignature().getName();
        Object objetivo = pjp.getTarget();
        Object anterior = "registrar".equals(metodo) ? null : buscarAnterior(objetivo, pjp.getArgs());
        // Capturar antes de ejecutar: JPA puede modificar la misma instancia administrada.
        Map<String, String> antes = anterior == null ? Map.of() : capturar(anterior);

        Object resultado = pjp.proceed();
        Object entidad = resultado != null ? resultado : anterior;
        if (entidad == null && pjp.getArgs().length > 0 && pjp.getArgs()[0] != null
                && pjp.getArgs()[0].getClass().getPackageName().contains(".models")) {
            entidad = pjp.getArgs()[0];
        }

        if (entidad != null) {
            String clase = objetivo.getClass().getSimpleName().split("\\$\\$")[0].replace("Service", "");
            String modulo = modulo(clase);
            String accion = accion(metodo);
            Map<String, String> despues = "eliminar".equals(metodo) ? Map.of() : capturar(entidad);
            auditoria.registrarAccionActual(accion, modulo,
                    construirDescripcion(metodo, antes, despues, entidad));
        }
        return resultado;
    }

    private Object buscarAnterior(Object objetivo, Object[] args) {
        if (args.length == 0 || args[0] == null) return null;
        try {
            for (Method metodo : objetivo.getClass().getMethods()) {
                if ("buscar".equals(metodo.getName()) && metodo.getParameterCount() == 1
                        && metodo.getParameterTypes()[0].isAssignableFrom(args[0].getClass())) {
                    return metodo.invoke(objetivo, args[0]);
                }
            }
        } catch (Exception ignored) { }
        return null;
    }

    private Map<String, String> capturar(Object entidad) {
        Map<String, String> datos = new LinkedHashMap<>();
        for (Method metodo : entidad.getClass().getMethods()) {
            if (!metodo.getName().startsWith("get") || metodo.getParameterCount() != 0
                    || "getClass".equals(metodo.getName())) continue;
            String propiedad = Introspector.decapitalize(metodo.getName().substring(3));
            if (propiedad.toLowerCase().contains("password") || propiedad.endsWith("Normalizado")) continue;
            Class<?> tipo = metodo.getReturnType();
            if (!(tipo.isPrimitive() || tipo == String.class || Number.class.isAssignableFrom(tipo)
                    || tipo == Boolean.class || tipo.isEnum()
                    || TemporalAccessor.class.isAssignableFrom(tipo))) continue;
            try {
                Object valor = metodo.invoke(entidad);
                if (valor != null) datos.put(propiedad, valor.toString());
            } catch (Exception ignored) { }
        }
        return datos;
    }

    private String construirDescripcion(String metodo, Map<String, String> antes,
                                        Map<String, String> despues, Object entidad) {
        String nombre = identificador(entidad, despues.isEmpty() ? antes : despues);
        StringBuilder texto = new StringBuilder();
        if ("registrar".equals(metodo)) {
            texto.append("Se registró ").append(nombre).append(". Datos: ");
            agregarDatos(texto, despues);
        } else if ("eliminar".equals(metodo)) {
            texto.append("Se eliminó ").append(nombre).append(". Datos anteriores: ");
            agregarDatos(texto, antes);
        } else {
            texto.append("Se editó ").append(nombre).append(". Cambios: ");
            StringJoiner cambios = new StringJoiner("; ");
            for (Map.Entry<String, String> campo : despues.entrySet()) {
                String valorAnterior = antes.get(campo.getKey());
                String valorNuevo = campo.getValue();
                if (!Objects.equals(valorAnterior, valorNuevo)) {
                    cambios.add(etiqueta(campo.getKey()) + ": "
                            + (valorAnterior == null ? "vacío" : valorAnterior) + " → " + valorNuevo);
                }
            }
            texto.append(cambios.length() == 0 ? "la operación se guardó sin cambios detectables." : cambios);
        }
        texto.append(detalleRelacionado(entidad, antes, metodo));
        return limitar(texto.toString());
    }

    private String detalleRelacionado(Object entidad, Map<String, String> antes, String metodo) {
        StringBuilder detalle = new StringBuilder();
        if (entidad instanceof MovimientoStockModel movimiento) {
            productos.findById(movimiento.getIdProducto()).ifPresent(producto -> detalle
                    .append(". Producto: ").append(producto.getCodigo()).append(" - ")
                    .append(producto.getNombre()).append(" (").append(producto.getMarca()).append(")")
                    .append("; stock actual después de la operación: ").append(producto.getStockActual()));
            String idAnterior = antes.get("idProducto");
            if ("actualizar".equals(metodo) && idAnterior != null
                    && !idAnterior.equals(String.valueOf(movimiento.getIdProducto()))) {
                try {
                    productos.findById(Integer.valueOf(idAnterior)).ifPresent(producto -> detalle
                            .append(". Producto anterior: ").append(producto.getCodigo()).append(" - ")
                            .append(producto.getNombre()).append("; stock actual: ").append(producto.getStockActual()));
                } catch (NumberFormatException ignored) { }
            }
        } else if (entidad instanceof CitaModel cita) {
            clientes.findById(cita.getIdCliente()).ifPresent(cliente -> detalle.append(". Cliente: ")
                    .append(cliente.getNombres()).append(" ").append(cliente.getApellidos()));
            if (cita.getIdTecnico() != null) {
                tecnicos.findById(cita.getIdTecnico()).ifPresent(tecnico -> detalle.append("; técnico: ")
                        .append(tecnico.getNombres()).append(" ").append(tecnico.getApellidos()));
            }
        } else if (entidad instanceof ServicioTecnicoModel servicio) {
            clientes.findById(servicio.getIdCliente()).ifPresent(cliente -> detalle.append(". Cliente: ")
                    .append(cliente.getNombres()).append(" ").append(cliente.getApellidos()));
            if (servicio.getIdTecnico() != null) {
                tecnicos.findById(servicio.getIdTecnico()).ifPresent(tecnico -> detalle.append("; técnico: ")
                        .append(tecnico.getNombres()).append(" ").append(tecnico.getApellidos()));
            }
        }
        return detalle.toString();
    }

    private void agregarDatos(StringBuilder texto, Map<String, String> datos) {
        StringJoiner detalle = new StringJoiner("; ");
        datos.forEach((campo, valor) -> detalle.add(etiqueta(campo) + ": " + valor));
        texto.append(detalle.length() == 0 ? "sin datos adicionales." : detalle.toString());
    }

    private String identificador(Object entidad, Map<String, String> datos) {
        return switch (entidad.getClass().getSimpleName()) {
            case "ProductoModel" -> "producto " + combinar(datos, "nombre", "marca", "codigo");
            case "ClienteModel" -> "cliente " + combinar(datos, "nombres", "apellidos", "dni");
            case "CitaModel" -> "cita " + combinar(datos, "codigoCita", "fechaCita", "horaCita");
            case "ServicioTecnicoModel" -> "servicio técnico " + combinar(datos, "equipo", "idServicio");
            case "MovimientoStockModel" -> "movimiento de stock " + combinar(datos, "tipoMovimiento", "idProducto");
            case "CategoriaModel" -> "categoría " + combinar(datos, "nombre", "idCategoria");
            case "TecnicoModel" -> "técnico " + combinar(datos, "nombres", "apellidos");
            default -> entidad.getClass().getSimpleName().replace("Model", "") + " "
                    + datos.values().stream().findFirst().orElse("");
        };
    }

    private String combinar(Map<String, String> datos, String... campos) {
        StringJoiner resultado = new StringJoiner(" ");
        for (String campo : campos) {
            String valor = datos.get(campo);
            if (valor != null && !valor.isBlank()) resultado.add(valor);
        }
        return resultado.length() == 0 ? "(sin identificación)" : resultado.toString();
    }

    private String accion(String metodo) {
        return switch (metodo) {
            case "registrar" -> "CREAR";
            case "actualizar" -> "ACTUALIZAR";
            case "eliminar" -> "ELIMINAR";
            case "cambiarEstado" -> "CAMBIAR_ESTADO";
            default -> metodo.toUpperCase();
        };
    }

    private String modulo(String clase) {
        return switch (clase) {
            case "Cliente" -> "Clientes";
            case "Cita" -> "Citas";
            case "Producto" -> "Productos";
            case "MovimientoStock" -> "Movimientos de stock";
            case "ServicioTecnico" -> "Servicios técnicos";
            case "Categoria" -> "Categorías";
            case "Tecnico" -> "Técnicos";
            default -> "Gestión";
        };
    }

    private String etiqueta(String campo) {
        return switch (campo) {
            case "idProducto" -> "ID producto"; case "idCliente" -> "ID cliente";
            case "idTecnico" -> "ID técnico"; case "idCategoria" -> "ID categoría";
            case "idCita" -> "ID cita"; case "idServicio" -> "ID servicio";
            case "idMovimiento" -> "ID movimiento"; case "codigoCita" -> "Código de cita";
            case "codigo" -> "Código"; case "nombre" -> "Nombre"; case "marca" -> "Marca";
            case "precioUnitario" -> "Precio"; case "stockActual" -> "Stock actual";
            case "stockMinimo" -> "Stock mínimo"; case "fechaCita" -> "Fecha de cita";
            case "horaCita" -> "Hora"; case "tipoServicio" -> "Tipo de servicio";
            case "descripcionProblema" -> "Descripción del problema";
            case "tipoMovimiento" -> "Tipo de movimiento"; case "cantidad" -> "Cantidad";
            case "motivo" -> "Motivo"; case "equipo" -> "Equipo";
            case "diagnostico" -> "Diagnóstico"; case "solucion" -> "Solución";
            case "costoServicio" -> "Costo del servicio"; case "fechaInicio" -> "Fecha de inicio";
            case "fechaFin" -> "Fecha de fin"; case "activo" -> "Activo";
            case "nombres" -> "Nombres"; case "apellidos" -> "Apellidos";
            case "dni" -> "DNI"; case "telefono" -> "Teléfono"; case "correo" -> "Correo";
            case "direccion" -> "Dirección"; case "especialidad" -> "Especialidad";
            case "estado" -> "Estado"; case "fechaRegistro" -> "Fecha de registro";
            case "fechaMovimiento" -> "Fecha del movimiento";
            case "usuarioRegistro" -> "Usuario del movimiento";
            case "descripcion" -> "Descripción"; default -> campo;
        };
    }

    private String limitar(String texto) {
        return texto.length() <= MAX_DESCRIPCION ? texto : texto.substring(0, MAX_DESCRIPCION - 3) + "...";
    }
}
