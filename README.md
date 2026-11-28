# Sistema Web para la Gestión de Citas y Control de Stock — XIMASAK

Proyecto del curso **Soluciones Web y Aplicaciones Distribuidas**.
Empresa: XIMASAK (Puquio — telecomunicaciones y servicio técnico).

| Capa | Tecnología |
|---|---|
| Base de datos | Microsoft SQL Server (`bd_ximasak`) |
| Backend | Java 21 + Spring Boot (REST, Spring Data JPA, Bean Validation) |
| Frontend | Angular (componentes standalone, HttpClient, FormsModule) |

---

## 1. Contenido

```
XIMASAK_CRUD/
├── bd_ximasak_sqlserver.sql     Script completo de la base de datos
├── ximasak_backend/             API REST (Spring Boot, puerto 8081)
└── ximasak_frontend/            Aplicación Angular (puerto 4200)
```

## 2. Base de datos

1. Abrir **SQL Server Management Studio** y conectarse al motor.
2. Abrir `bd_ximasak_sqlserver.sql` y ejecutarlo completo (F5).
3. El script crea la base `bd_ximasak`, las 7 tablas, las vistas de reportes y datos de prueba.

Tablas creadas:

| Tabla | Proceso de la empresa que atiende |
|---|---|
| `clientes` | Gestión de clientes |
| `tecnicos` | Personal que atiende los servicios |
| `categorias` | Clasificación de productos y repuestos |
| `productos` | Gestión de productos y repuestos / inventario |
| `citas` | Gestión de citas |
| `servicios_tecnicos` | Gestión y seguimiento de servicios técnicos |
| `movimientos_stock` | Control de entradas y salidas de stock |

Vistas para reportes: `vw_reporte_citas`, `vw_reporte_inventario`, `vw_reporte_servicios`.

## 3. Backend

Editar `ximasak_backend/src/main/resources/application.properties` con los datos del servidor:

```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=bd_ximasak;encrypt=true;trustServerCertificate=true
spring.datasource.username=sa
spring.datasource.password=1234
```

Si se usa una instancia nombrada (por ejemplo SQLEXPRESS):

```properties
spring.datasource.url=jdbc:sqlserver://localhost\\SQLEXPRESS;databaseName=bd_ximasak;encrypt=true;trustServerCertificate=true
```

Requisitos en SQL Server: habilitar **TCP/IP** en SQL Server Configuration Manager y la
**autenticación mixta** (SQL Server y Windows) si se usa el usuario `sa`.

Ejecutar:

```bash
cd ximasak_backend
./mvnw spring-boot:run        # en Windows: mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8081`.

## 4. Frontend

```bash
cd ximasak_frontend
npm install
npm start
```

La aplicación queda en `http://localhost:4200`.

## 5. Endpoints de la API

Cada módulo expone el CRUD completo con la misma estructura:

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/{recurso}` | Listar |
| GET | `/api/{recurso}/{id}` | Buscar por id |
| POST | `/api/{recurso}` | Registrar |
| PUT | `/api/{recurso}/{id}` | Actualizar |
| DELETE | `/api/{recurso}/{id}` | Eliminar |

Recursos: `clientes`, `tecnicos`, `categorias`, `productos`, `citas`, `servicios`, `movimientos`.

Endpoints adicionales:

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/clientes/activos` | Solo clientes activos |
| GET | `/api/tecnicos/activos` | Solo técnicos activos |
| GET | `/api/categorias/activas` | Solo categorías activas |
| GET | `/api/productos/stock-bajo` | Productos en o por debajo del stock mínimo |
| GET | `/api/productos/buscar?nombre=` | Búsqueda de productos por nombre |
| GET | `/api/citas/estado/{estado}` | Citas por estado |
| GET | `/api/citas/fecha?fecha=2026-11-03` | Citas de una fecha |
| PATCH | `/api/citas/{id}/estado` | Cambiar el estado de una cita |
| GET | `/api/servicios/estado/{estado}` | Servicios por estado |
| GET | `/api/movimientos/producto/{id}` | Kardex de un producto |
| GET | `/api/reportes/resumen` | Indicadores del panel de control |
| GET | `/api/reportes/citas-por-estado` | Conteo de citas por estado |
| GET | `/api/reportes/servicios-por-estado` | Conteo de servicios por estado |

## 6. Reglas de negocio implementadas

- **Citas**: el código (`CIT-0001`) se genera automáticamente y no se permite programar dos citas
  al mismo técnico en la misma fecha y hora.
- **Servicios técnicos**: al registrar un servicio originado en una cita, la cita pasa al estado
  *Atendida*; las fechas de inicio y fin se completan solas según el estado.
- **Movimientos de stock**: cada entrada o salida actualiza el stock del producto en la misma
  transacción. No se permite una salida mayor al stock disponible y al editar o eliminar un
  movimiento el stock se recalcula.
- **Integridad**: no se puede eliminar una categoría con productos asociados ni un producto con
  movimientos registrados.
- **Validaciones**: DNI de 8 dígitos y único, correo con formato válido, precios y cantidades
  no negativas, códigos de producto únicos.

## 7. Módulos del frontend

| Ruta | Módulo |
|---|---|
| `/dashboard` | Panel de control con indicadores y reportes |
| `/citas` | Programación y seguimiento de citas |
| `/servicios` | Registro y seguimiento de servicios técnicos |
| `/clientes` | Gestión de clientes |
| `/tecnicos` | Gestión de técnicos |
| `/productos` | Inventario de productos y repuestos |
| `/categorias` | Categorías de productos |
| `/movimientos` | Entradas y salidas de stock |

## 8. Orden recomendado para la demostración

1. Registrar una **categoría** y luego un **producto** de esa categoría.
2. Registrar un **cliente** y un **técnico**.
3. Programar una **cita** para ese cliente con el técnico asignado.
4. Registrar el **servicio técnico** tomando esa cita como origen (la cita pasa a *Atendida*).
5. Registrar una **salida de stock** del producto asociada a ese servicio y verificar en
   `/productos` que el stock bajó.
6. Revisar el **panel de control** con los indicadores actualizados.

## Módulo de auditoría

Se incorporó el módulo **Auditoría**: los técnicos consultan únicamente sus movimientos y el administrador consulta los movimientos de todos los usuarios. La fecha y hora se generan en el backend usando `America/Lima`. Las operaciones exitosas de registro, actualización, eliminación y cambio de estado en los servicios se guardan automáticamente; también se registra el inicio de sesión y las operaciones de administración de usuarios.

### Activación en una base existente

Ejecuta una sola vez en MySQL Workbench, seleccionando la base `bd_ximasak`:

```sql
CREATE TABLE IF NOT EXISTS auditoria (
  id_auditoria BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(80) NOT NULL,
  rol VARCHAR(20) NOT NULL,
  accion VARCHAR(40) NOT NULL,
  modulo VARCHAR(80) NOT NULL,
  descripcion VARCHAR(500),
  fecha_hora DATETIME NOT NULL,
  INDEX idx_auditoria_usuario_fecha (username, fecha_hora),
  INDEX idx_auditoria_fecha (fecha_hora)
);
```

### Ejecutar

1. Abre la carpeta `XIMASAK_CRUD1` en VS Code.
2. Verifica que MySQL esté iniciado y que `ximasak_backend/src/main/resources/application.properties` tenga tus credenciales correctas.
3. Ejecuta el SQL anterior en `bd_ximasak`.
4. Backend (Java 21): abre una terminal en `ximasak_backend` y ejecuta `./mvnw spring-boot:run` (Windows PowerShell: `.\mvnw.cmd spring-boot:run`).
5. Frontend: abre otra terminal en `ximasak_frontend`, ejecuta `npm install` y luego `npm start`.
6. Entra en `http://localhost:4200` y accede a **Auditoría** desde el menú.


## Regla anti-duplicados del inventario

La version actual impide registrar dos productos con el mismo nombre y marca, aunque cambien mayusculas/minusculas o espacios repetidos. Permite el mismo nombre con marcas diferentes. La regla se valida en Angular, Spring Boot y mediante un indice unico en MySQL.

Si ya tienes una base de datos con informacion, no la borres ni ejecutes el SQL de instalacion como si fuera una migracion. Haz una copia de seguridad, ejecuta `SQL/00_DIAGNOSTICO_DUPLICADOS_PRODUCTOS.sql` y, si no hay grupos duplicados, ejecuta `SQL/02_MIGRACION_UNICIDAD_PRODUCTOS.sql`. Luego ejecuta `SQL/03_VERIFICAR_BASE_DATOS.sql`. Lee `SQL/LEEME_ANTI_DUPLICADOS.txt`.

Para una instalacion nueva, usa `XIMASAK BASE DE DATOS.sql`. Las cuentas de demostracion se crean al iniciar el backend mediante `InicializadorUsuarios.java`; cambia esas contrasenas antes de un uso real.

## Mejoras de interfaz incorporadas

- El formulario de productos ofrece sugerencias de autocompletado para código, nombre y marca, usando los productos ya cargados desde la API.
- Se conserva la validación de código único y de combinación nombre + marca.
- Auditoría carga al entrar, actualiza sus registros automáticamente cada 30 segundos y permite actualizar manualmente. El botón Limpiar solo elimina filtros.

## Mejoras recientes incluidas

- Autocompletado de códigos, nombres y marcas en el formulario de registro de productos, usando los productos ya cargados desde la base de datos.
- Auditoría con descripciones detalladas de las operaciones CRUD: identifica el elemento, muestra sus datos y compara valores anteriores y nuevos al editar. En citas y servicios añade los nombres del cliente/técnico; en movimientos de stock identifica el producto y muestra el stock resultante.
- Auditoría General carga al entrar y se actualiza automáticamente cada 30 segundos. El botón Limpiar solo restablece filtros.
- Los teléfonos de clientes y técnicos filtran letras al escribir. Se aceptan dígitos y formato telefónico internacional como `+51 987 654 321`; se valida que existan entre 7 y 15 dígitos. La validación se aplica tanto en frontend como en backend.
- La auditoría no almacena contraseñas. La columna `descripcion` existente (varchar(500)) se reutiliza; no se requiere una nueva tabla para estas mejoras.

> Nota: el proyecto debe probarse en el entorno local con Java 21, Node.js 22.22.3 o superior y la base MySQL configurada. La validación de compilación completa depende de esas herramientas instaladas.
