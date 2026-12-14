# Arquitectura de franquicia-service

## Propósito y decisiones

El servicio administra franquicias, sucursales y productos con una API HTTP reactiva.
La estructura separa el dominio y los casos de uso del transporte HTTP y de la
persistencia, para que las reglas de negocio no dependan del SDK de AWS ni de
Spring WebFlux.

| Decisión | Motivo |
|---|---|
| Spring WebFlux y Reactor | Mantener operaciones HTTP y acceso a DynamoDB no bloqueantes (`Mono`/`Flux`). |
| Puertos de repositorio | Aislar servicios de aplicación de detalles del SDK y permitir dobles de prueba. |
| Adaptadores DynamoDB Enhanced Async | Mapear elementos tipados y usar operaciones asíncronas en las rutas de API. |
| DynamoDB Local embebida solo en perfil `local` | Facilitar desarrollo sin una cuenta AWS; usa almacenamiento en memoria y se reinicia al cerrar. |
| CSV con encabezados para datos locales | Permitir que los datos de demostración se inspeccionen y editen sin recompilar la lógica del inicializador. |
| Tabla única con claves compuestas y GSI | Guardar entidades relacionadas en una tabla y soportar consultas por sucursal y franquicia. |
| `PATCH` para cambiar nombres | Expresar que se actualiza un atributo y conservar el resto del recurso. |
| Terraform y CloudFormation | Ofrecer dos opciones equivalentes para aprovisionar la tabla en AWS; se debe usar solo una por entorno. |

## Por qué se construyó un único servicio

Franquicia, sucursal y producto pertenecen al mismo contexto de negocio: forman una
jerarquía y las operaciones de productos necesitan comprobar su relación con una
sucursal y una franquicia. Para el alcance actual se eligió un único servicio
desplegable, `franquicia-service`, en lugar de desplegar un servicio independiente
por entidad.

| Criterio | Razón para mantener un servicio en esta etapa |
|---|---|
| Cohesión del dominio | Las entidades y sus casos de uso forman parte de la misma capacidad de administración, no de dominios autónomos con ciclos de negocio distintos. |
| Reglas entre entidades | Al crear un producto se valida la existencia de su sucursal y franquicia. Resolverlo dentro del mismo servicio evita llamadas de red y fallos distribuidos para una regla local. |
| Persistencia | Las entidades comparten una tabla DynamoDB y claves que permiten consultas por franquicia y sucursal. Separarlas por entidad obligaría a decidir propiedad de datos y coordinación entre servicios sin que el alcance actual lo requiera. |
| Complejidad operativa | Un solo artefacto reduce despliegues, pipelines, configuración, permisos, monitoreo, contratos versionados y costos de infraestructura que habría que mantener para varios procesos. |
| Tamaño y escala conocidos | No se han establecido cargas, equipos ni requisitos de disponibilidad independientes que justifiquen escalar cada entidad por separado. |
| Desarrollo local | Una sola aplicación puede iniciar DynamoDB Local, crear la tabla y cargar los datos CSV de forma reproducible. |

La decisión no supone que un único servicio sea la mejor opción para cualquier etapa
futura. Las capas, los paquetes y los puertos de repositorio mantienen separadas las
responsabilidades dentro del código, pero no hacen que cada entidad sea ya un
microservicio independiente.

Se debería reconsiderar la separación si aparecen razones verificables como equipos y
responsabilidades de negocio independientes, necesidades de escalado o disponibilidad
muy diferentes, límites de seguridad propios o ciclos de despliegue que deban avanzar
sin coordinación. Antes de dividirlo habría que definir APIs o eventos entre servicios,
propiedad de datos, consistencia distribuida, tolerancia a fallos, observabilidad,
versionado y costos. La frontera debe seguir capacidades de negocio estables; crear un
servicio por cada entidad solo por existir como modelo aumentaría la complejidad sin
aportar necesariamente autonomía.

## Capas y responsabilidades

| Capa / paquete | Responsabilidad |
|---|---|
| `domain` | Modelos de negocio `Franchise`, `Branch` y `Product`, sin anotaciones de DynamoDB ni HTTP. |
| `repository` | Puertos que expresan las operaciones de persistencia requeridas por los servicios. |
| `service` | Casos de uso, validación de relaciones entre entidades y coordinación con repositorios. |
| `controller` | Adaptadores HTTP WebFlux: rutas, validación de entrada, conversión a códigos HTTP y respuestas. |
| `api.dto` | Contratos de entrada específicos de la API y restricciones de validación. |
| `infrastructure.dynamodb.model` | Representaciones de elementos persistidos, incluyendo claves de tabla e índice. |
| `infrastructure.dynamodb.mapper` | Conversión entre entidades del dominio y modelos de DynamoDB. |
| `infrastructure.dynamodb.repository` | Adaptadores concretos de los puertos, implementados con AWS SDK asíncrono. |
| `infrastructure.dynamodb.config` | Clientes SDK, propiedades, servidor local, creación de tabla y carga CSV. |

### Flujo de una solicitud

1. Un controlador recibe la solicitud, valida el DTO y delega en el servicio.
2. El servicio aplica las reglas del caso de uso y llama al puerto de repositorio.
3. El adaptador de DynamoDB mapea dominio a persistencia y ejecuta una llamada SDK asíncrona.
4. El resultado se convierte nuevamente al dominio y vuelve por la cadena reactiva hasta
   el controlador.

La preparación de tabla y carga de datos locales ocurre durante el arranque y usa
operaciones síncronas del cliente DynamoDB; las solicitudes de negocio utilizan el
cliente asíncrono.

## Cumplimiento de SOLID

| Principio | Aplicación en el servicio |
|---|---|
| **S — Responsabilidad única** | Los controladores atienden HTTP, los servicios coordinan casos de uso, los mappers convierten datos y los repositorios persisten. La configuración de DynamoDB está separada de todos ellos. |
| **O — Abierto/cerrado** | Los servicios dependen de interfaces de repositorio; una implementación nueva de persistencia puede agregarse como otro adaptador sin reescribir los casos de uso. |
| **L — Sustitución de Liskov** | Los adaptadores implementan los contratos de `FranchiseRepository`, `BranchRepository` y `ProductRepository`; deben conservar sus resultados reactivos y semántica. Los tests sustituyen servicios por mocks en la capa HTTP. |
| **I — Segregación de interfaces** | Hay puertos separados para franquicias, sucursales y productos; cada consumidor expone solo las operaciones que necesita para su agregado. |
| **D — Inversión de dependencias** | Los servicios dependen de los puertos del paquete `repository`, no de las clases `DynamoDb*Repository`. Spring inyecta el adaptador concreto en ejecución. |

## Esquema DynamoDB

Nombre por defecto: `franquicia-service-products`. La tabla usa `PK` (partition key)
y `SK` (sort key); el índice global `GSI1` usa `GSI1PK` y `GSI1SK`, con proyección
`ALL` y capacidad bajo demanda.

| Entidad | PK | SK | Acceso principal |
|---|---|---|---|
| Franquicia | `FRANCHISE#<franchiseId>` | `METADATA` | Consulta por identificador |
| Sucursal | `FRANCHISE#<franchiseId>` | `BRANCH#<branchId>` | Consulta de sucursales por franquicia |
| Producto | `BRANCH#<branchId>` | `PRODUCT#<productId>` | Consulta de productos por sucursal |
| Producto (GSI1) | `FRANCHISE#<franchiseId>` | `BRANCH#<branchId>#PRODUCT#<productId>` | Consulta de productos por franquicia |

El inicializador local crea la tabla si falta y carga primero franquicias, luego
sucursales y por último productos. No sobrescribe claves ya existentes. En AWS, la
tabla se provisiona mediante una de las plantillas y la aplicación usa el rol IAM del
runtime.

## Perfiles de ejecución

| Perfil | Persistencia | Datos semilla |
|---|---|---|
| `local` (predeterminado) | DynamoDB Local embebida; endpoint configurable, por defecto `http://localhost:8000` | Lee `src/main/resources/data/local-seed.csv` |
| `aws` | Endpoint regional resuelto por AWS SDK y región `AWS_REGION` | No carga registros automáticamente |
