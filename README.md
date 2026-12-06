# Manga House - Backend

API REST de la tienda Manga House hecha con Spring Boot 4, Spring Security (JWT), JPA y MySQL. Se ejecuta con Docker Compose junto a su base de datos MySQL. Swagger documenta todos los endpoints.

## Arquitectura
Backend modular por capas (controller, service, repository, model, dto, security, config), con dominios separados: autenticación, usuarios, catálogo (productos y categorías) y boletas. La solución completa se ejecuta en tres contenedores independientes: frontend (nginx), backend (Spring Boot) y base de datos (MySQL 8.4).

## Requisitos
- Docker Desktop (incluye Docker Compose), abierto y en ejecución
- Java 21 solo si se quiere ejecutar sin Docker

## Ejecución con Docker (recomendada)

**Opción A: solo backend y base de datos.** En la carpeta de este proyecto:
```
docker compose up --build
```

**Opción B: tienda completa (frontend + backend + base de datos).** En la carpeta raíz del proyecto entregado, donde está el `docker-compose.yml` que incluye las carpetas `manga-house-backend` y `manga_house`:
```
docker compose up --build
```

Una vez iniciado:
- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- MySQL desde el equipo (opcional): localhost:3307, usuario `root`, contraseña `root`

Para detener los servicios: `docker compose stop`.
Para borrar la base de datos y empezar de cero: `docker compose down -v`.

## Ejecución sin Docker (opcional)
Con un MySQL local que tenga una base vacía llamada `manga_house`:
```
./mvnw spring-boot:run
```

## Datos de demostración
Al iniciar por primera vez se crean las tablas y se cargan categorías, productos y estos usuarios:

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | admin@mangahouse.cl | Admin123 |
| VENDEDOR | vendedor@mangahouse.cl | Vendedor123 |
| CLIENTE | cliente@mangahouse.cl | Cliente123 |

## Configuración
Con Docker, la conexión a MySQL y la clave JWT se definen como variables de entorno en `docker-compose.yml` (`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` y `JWT_SECRET`) y reemplazan los valores de `src/main/resources/application.properties`. Sin Docker se usan los valores de ese archivo. Las credenciales y la clave JWT de este proyecto son solo de demostración.

## Endpoints principales
- `/api/v1/auth`: login, register, refresh, me
- `/api/v1/productos` y `/api/v1/categorias`: lectura pública, escritura solo ADMIN
- `/api/v1/usuarios`: solo ADMIN
- `/api/v1/boletas`: compra (CLIENTE, ADMIN), consulta (ADMIN, VENDEDOR), anular (ADMIN)

## Seguridad
Contraseñas con BCrypt, tokens JWT (access de 30 minutos y refresh de 7 días) y permisos por rol validados en el backend con Spring Security.

Frontend: repositorio manga_house (React).
