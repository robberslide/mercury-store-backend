# Mercury Store — Backend (API REST)

Backend de **Mercury Store** para la **Evaluación Parcial 3** de *Desarrollo Full Stack II (DSY1104)*, Duoc UC.
Es la API que consume el frontend React de la entrega 2: productos, usuarios, órdenes y cupones guardados en
base de datos, con autenticación **JWT** y permisos por **rol**.

- Frontend: <https://github.com/robberslide/mercury-store-frontend>
- Swagger (con el backend encendido): <http://localhost:8080/swagger-ui.html>

## Tecnologías

| Herramienta | Para qué |
|---|---|
| Java 17 + Spring Boot 3.3 | API REST |
| Spring Data JPA + Hibernate | Entidades y repositorios |
| H2 (archivo) / MySQL | Base de datos (H2 por defecto, MySQL con el perfil `mysql`) |
| Spring Security + JJWT | Autenticación con tokens JWT y roles |
| BCrypt | Cifrado de contraseñas |
| Bean Validation | Validación de los datos que llegan (RUN, correo, precios…) |
| springdoc-openapi | Documentación Swagger |
| JUnit 5 + MockMvc | Pruebas de integración |

## Cómo ejecutarlo

Requisitos: **JDK 17 o superior** y Maven (o abrir el proyecto en IntelliJ / VS Code, que trae Maven).

```bash
mvn spring-boot:run          # levanta la API en http://localhost:8080
mvn test                     # corre las pruebas de integración
```

Al primer arranque se crea la base `./data/mercurystore.mv.db` con los mismos datos de las entregas 1 y 2
(11 productos, 3 usuarios, 5 órdenes y 3 cupones). Consola de la BD: <http://localhost:8080/h2-console>
(JDBC URL `jdbc:h2:file:./data/mercurystore`, usuario `sa`, sin contraseña).

También se puede ejecutar el `.jar` ya compilado que publica GitHub Actions
(release [`ultima-compilacion`](../../releases/tag/ultima-compilacion)): `java -jar mercury-store-backend.jar`.

### Con MySQL (XAMPP, Laragon o MySQL Workbench)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

Usa `localhost:3306`, usuario `root` sin clave y crea la base `mercurystore` si no existe.
Para otro usuario: variables de entorno `DB_USUARIO` y `DB_CLAVE`.

### Cuentas de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | administrador@duoc.cl | admin123 |
| Vendedor | vendedor@duoc.cl | vende123 |
| Cliente | cliente@gmail.com | cliente123 |

Cupones: `MERCURY10` (10 %), `GAMER20` (20 %), `PRIMERA5` (5 %).

## Arquitectura

```
controller  →  service  →  repository  →  entity  →  BD
   (HTTP)      (reglas)     (Spring Data)   (JPA)
```

```
src/main/java/cl/mercurystore/backend/
├── entity/        Producto, Usuario, Orden, DetalleOrden, Cupon, Rol, EstadoOrden
├── repository/    Interfaces JpaRepository (consultas por método)
├── service/       Lógica de negocio: stock, totales, cupones, roles, contraseñas
├── controller/    Endpoints REST + anotaciones Swagger + @PreAuthorize
├── dto/           Lo que entra y sale de la API (nunca se expone la contraseña)
├── security/      JwtService (genera/valida tokens) y JwtFiltro (lee el header)
├── config/        SecurityConfig, CORS, Swagger, datos iniciales
├── exception/     Errores con mensaje en español y código HTTP correcto
└── validation/    @RunValido (RUN chileno, módulo 11)
```

## Endpoints

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/login` | Público | Devuelve token de acceso (30 min) y de renovación (7 días) |
| POST | `/api/auth/refresh` | Público | Cambia el token de renovación por un par nuevo |
| POST | `/api/auth/registro` | Público | Crea una cuenta (siempre rol Cliente) |
| GET | `/api/auth/me` | Con sesión | Usuario del token (recupera la sesión tras un F5) |
| GET | `/api/productos[?categoria=]` | Público | Catálogo |
| GET | `/api/productos/{codigo}` | Público | Un producto |
| POST / PUT / DELETE | `/api/productos[/{codigo}]` | Administrador | CRUD del catálogo |
| GET | `/api/cupones/{codigo}` | Público | Valida un cupón |
| GET | `/api/usuarios/existe-correo` | Público | ¿Correo ya registrado? |
| GET / POST / PUT / DELETE | `/api/usuarios[/{run}]` | Administrador | CRUD de usuarios |
| GET | `/api/ordenes[?estado=]` | Administrador, Vendedor | Todas las órdenes |
| PATCH | `/api/ordenes/{numero}/estado` | Administrador, Vendedor | Entregar o anular (anular devuelve stock) |
| POST | `/api/ordenes` | Con sesión | Checkout |
| GET | `/api/ordenes/mias` | Con sesión | Pedidos del usuario conectado |
| GET | `/api/ordenes/{numero}` | Dueño o personal | Detalle |
| POST | `/api/admin/reiniciar` | Administrador | Restablece los datos de ejemplo |

Códigos de respuesta: `200/201/204` éxito · `400` datos inválidos · `401` sin sesión o token inválido ·
`403` rol sin permiso · `404` no existe · `409` conflicto (stock insuficiente, RUN/correo/código repetido).
Todos los errores responden `{ "estado", "mensaje", "errores", "fecha" }`.

## Seguridad

- **JWT firmado (HS256).** Si alguien cambia el rol dentro del token, la firma deja de coincidir y se rechaza.
- **Dos tokens:** el de acceso dura 30 minutos; el de renovación (7 días) solo sirve en `/api/auth/refresh`
  y no se acepta como token de acceso.
- **El filtro JWT consulta la BD en cada petición:** un usuario eliminado o al que le cambiaron el rol pierde
  sus permisos aunque su token siga vigente.
- **Roles en dos capas:** reglas por ruta en `SecurityConfig` y `@PreAuthorize` en cada endpoint.
- **El backend calcula el dinero:** el navegador solo manda códigos y cantidades; precios, descuento, total
  y stock salen de la BD, así que editar el carro desde las DevTools no sirve para pagar menos.
- **Contraseñas con BCrypt**, nunca en texto plano ni en las respuestas.
- **CORS** limitado al frontend (`app.cors.origenes`). Secreto JWT por variable de entorno `JWT_SECRETO`.

## Pruebas (38, todas en verde en GitHub Actions)

| Carpeta | Pruebas | Qué revisan |
|---|---|---|
| `bd/` | 15 | Capa de base de datos: CRUD real contra H2, consultas de los repositorios, correo único, campos obligatorios, cascada orden → detalle, llave foránea usuario → órdenes, rol guardado como texto, contraseñas BCrypt, datos iniciales |
| `integracion/` | 22 | API completa con MockMvc (ver abajo) |
| raíz | 1 | Validación del RUN (módulo 11) |

`src/test/java/.../integracion/` levanta la aplicación completa (seguridad + controllers + services + JPA + H2
en memoria) y la recorre con peticiones HTTP simuladas (MockMvc). Antes de cada prueba la BD vuelve a los
datos de ejemplo. Cubren login, renovación y adulteración de tokens, registro, permisos de cada rol en cada
recurso, CRUD de productos y usuarios, checkout con cupón, stock insuficiente, privacidad de órdenes y
devolución de stock al anular.
