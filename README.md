# Manga House - Backend

API REST de la tienda Manga House hecha con Spring Boot 4, Spring Security (JWT), JPA y MySQL.

## Requisitos
- Java 21
- MySQL (XAMPP) con una base de datos vacía llamada `manga_house`

## Ejecución
```
./mvnw spring-boot:run
```
La API queda en http://localhost:8080 y Swagger en http://localhost:8080/swagger-ui.html.

Al iniciar por primera vez se crean las tablas y se cargan categorías, productos y estos usuarios:

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | admin@mangahouse.cl | Admin123 |
| VENDEDOR | vendedor@mangahouse.cl | Vendedor123 |
| CLIENTE | cliente@mangahouse.cl | Cliente123 |

## Configuración
Se cambia en `src/main/resources/application.properties`: conexión a MySQL y tiempos de los tokens. La clave de firma JWT se puede definir con la variable de entorno `JWT_SECRET`.

## Endpoints principales
- `/api/v1/auth`: login, register, refresh, me
- `/api/v1/productos` y `/api/v1/categorias`: lectura pública, escritura solo ADMIN
- `/api/v1/usuarios`: solo ADMIN
- `/api/v1/boletas`: compra (CLIENTE, ADMIN), consulta (ADMIN, VENDEDOR), anular (ADMIN)

Frontend: repositorio manga_house (React).