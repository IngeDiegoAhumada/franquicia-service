# Documentación de la API

## Descripción general

La API implementa recursos de franquicias, sucursales y productos bajo `/api/v1`.
Los endpoints son reactivos y devuelven JSON. Los DTO de entrada se validan con
Jakarta Validation. Los cambios de nombre son parciales y usan `PATCH`.

- Swagger UI local: `/swagger-ui/index.html`
- Contrato OpenAPI: `/v3/api-docs`
- OpenAPI muestra operaciones agrupadas y descritas en español.
- La API no expone un `GET /api/v1/franchises` para listar todas las franquicias.

## Operaciones

| Método | Ruta | Función | Respuestas principales |
|---|---|---|---|
| `POST` | `/api/v1/franchises` | Crear franquicia | `201 Created` |
| `GET` | `/api/v1/franchises/{franchiseId}` | Obtener franquicia por ID | `200 OK`, `404 Not Found` |
| `PATCH` | `/api/v1/franchises/{franchiseId}` | Cambiar nombre de franquicia | `200 OK`, `404 Not Found` |
| `POST` | `/api/v1/franchises/{franchiseId}/branches` | Crear sucursal bajo franquicia | `201 Created`, `404 Not Found` si la franquicia no existe |
| `GET` | `/api/v1/franchises/{franchiseId}/branches` | Listar sucursales de franquicia | `200 OK` (lista, vacía si no hay resultados) |
| `PATCH` | `/api/v1/franchises/{franchiseId}/branches/{branchId}` | Cambiar nombre de sucursal | `200 OK`, `404 Not Found` |
| `POST` | `/api/v1/products` | Crear producto en una sucursal | `201 Created` |
| `GET` | `/api/v1/branches/{branchId}/products` | Listar productos de sucursal | `200 OK` (lista, vacía si no hay resultados) |
| `GET` | `/api/v1/franchises/{franchiseId}/products` | Listar productos de franquicia | `200 OK` (lista, vacía si no hay resultados) |
| `GET` | `/api/v1/branches/{branchId}/products/{productId}` | Obtener producto | `200 OK`, `404 Not Found` |
| `PATCH` | `/api/v1/branches/{branchId}/products/{productId}` | Cambiar nombre de producto | `200 OK`, `404 Not Found` |
| `DELETE` | `/api/v1/branches/{branchId}/products/{productId}` | Eliminar producto | `204 No Content` |

## Ejemplos de solicitud

Crear franquicia:

```http
POST /api/v1/franchises
Content-Type: application/json
```

```json
{
  "name": "Cafeterías El Buen Café"
}
```

Crear sucursal:

```http
POST /api/v1/franchises/franquicia-cafeteria-centro/branches
Content-Type: application/json
```

```json
{
  "name": "Sucursal Centro"
}
```

Crear producto:

```http
POST /api/v1/products
Content-Type: application/json
```

```json
{
  "franchiseId": "franquicia-cafeteria-centro",
  "branchId": "sucursal-centro",
  "name": "Café molido",
  "description": "Café colombiano de origen, paquete de 500 g",
  "stock": 35,
  "price": 18900
}
```

Actualizar nombre (el ejemplo aplica a franquicia, sucursal o producto; la ruta
cambia según el recurso):

```http
PATCH /api/v1/franchises/franquicia-cafeteria-centro
Content-Type: application/json
```

```json
{
  "name": "Cafeterías El Buen Café - Centro"
}
```

## Datos de respuesta

Los recursos devueltos incluyen sus identificadores y datos de dominio. El `POST`
de franquicia y el `POST` de sucursal responden `201`; el `POST` de producto agrega
una cabecera `Location` con la URI del producto creado. Una búsqueda puntual
inexistente devuelve `404` sin cuerpo. Las listas se transmiten como colecciones
JSON; una consulta sin coincidencias emite una lista vacía.

Las restricciones concretas de campos se definen en los records de
`src/main/java/com/api/franquicias/franquiciasservice/api/dto/`; Swagger también
expone sus esquemas generados.

## Identificadores iniciales de desarrollo

La carga local se define en `src/main/resources/data/local-seed.csv`. Por ejemplo:

- Franquicia: `franquicia-cafeteria-centro`.
- Sucursal: `sucursal-centro`.
- Producto: `cafe-molido`.

Los datos están en DynamoDB Local en memoria y no se copian al perfil `aws`.
