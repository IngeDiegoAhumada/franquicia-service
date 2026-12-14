# franquicia-service

API reactiva para administrar franquicias, sucursales y productos. En desarrollo usa
DynamoDB Local embebida y carga registros de ejemplo desde
`src/main/resources/data/local-seed.csv`. Para AWS usa DynamoDB regional.

## Versiones utilizadas

| Componente | Versión / configuración |
|---|---|
| Java | 17 |
| Spring Boot | 4.2.0 |
| Spring WebFlux | La administrada por Spring Boot 4.2.0 |
| AWS SDK para Java | 2.55.15 (BOM) |
| DynamoDB Local | 3.3.2 |
| springdoc OpenAPI WebFlux UI | 3.3.0 |
| JaCoCo Maven Plugin | 0.8.16 |
| Maven Wrapper | 3.10.3 (wrapper 3.3.4) |
| Docker build | Maven 3.9.9 / Eclipse Temurin 17; runtime Temurin 17 JRE |
| Terraform AWS provider | `~> 5.0` |

## Índice de documentación

| Documento | Contenido |
|---|---|
| [Arquitectura](docs/arquitectura.md) | Capas, decisiones técnicas, modelo DynamoDB y principios SOLID |
| [API](docs/api.md) | Endpoints, cuerpos de solicitud, respuestas y Swagger |
| [Evidencias de ejecución](docs/evidencias-ejecucion.md) | Arranque comprobado, Swagger, pruebas y cobertura |

## Requisitos para ejecutar localmente

- Java 17.
- Acceso a Maven Central la primera vez que se descargan dependencias.
- Para el modo local estándar, puertos libres `8080` (API) y `8000` (DynamoDB Local).
- Opcional: Docker Desktop para ejecutar el servicio en contenedor.

### Ejecución con Maven

Desde PowerShell, en la carpeta raíz del proyecto:

1. Confirma la versión de Java:

   ```powershell
   java -version
   ```

2. Ejecuta las pruebas:

   ```powershell
   .\mvnw.cmd test
   ```

   El informe HTML de cobertura se genera en `target/site/jacoco/index.html`.

3. Inicia el servicio:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   El perfil predeterminado `local` inicia DynamoDB Local en memoria, crea la tabla
   `franquicia-service-products` si no existe y carga el CSV. Los datos se pierden
   al detener el proceso.

4. Abre Swagger UI en <http://localhost:8080/swagger-ui/index.html>. El contrato
   OpenAPI JSON está en <http://localhost:8080/v3/api-docs>.

5. Prueba los datos iniciales en
   <http://localhost:8080/api/v1/franchises/franquicia-cafeteria-centro>.

Si un puerto está ocupado, configura un puerto HTTP y el endpoint local de DynamoDB
alternativos. Por ejemplo:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=18080 --app.dynamodb.endpoint=http://localhost:18001"
```

En ese caso Swagger queda en
<http://localhost:18080/swagger-ui/index.html>. El puerto indicado en
`app.dynamodb.endpoint` es utilizado por el servidor embebido y los clientes SDK.
No ejecutes dos instancias locales con el mismo puerto DynamoDB.

### Ejecución con Docker Compose

Con Docker Desktop iniciado y el puerto `8080` libre:

```powershell
docker compose up --build
```

Compose compila una imagen de dos etapas y ejecuta la aplicación como usuario sin
privilegios. La API queda disponible en el puerto `8080`; DynamoDB Local se ejecuta
embebida dentro del contenedor. Detén el contenedor con `Ctrl+C` y, si se inició en
modo separado, con `docker compose down`.

### Evidencia visual local

Las imágenes corresponden a una instancia local iniciada con el perfil `local`.

![Swagger UI con las operaciones descritas en español](docs/screenshots/swagger-ui.png)

![Respuesta de consulta de una franquicia de prueba](docs/screenshots/franchise-response.png)

## Despliegue en AWS

La infraestructura incluida aprovisiona **DynamoDB**, no crea por sí sola el servicio
de cómputo ni publica una URL. Para ejecutar la API en AWS se debe desplegar además la
imagen o el JAR en un runtime (por ejemplo, AWS App Runner o ECS) y asignarle un rol
de instancia con permisos de DynamoDB. Nunca uses credenciales de usuario embebidas
en la imagen.

1. Elige una sola herramienta de infraestructura para crear la tabla:

   **Terraform**

   ```powershell
   cd terraform
   terraform init
   terraform plan -var="aws_region=us-east-1" -var="table_name=franquicia-service-products"
   terraform apply -var="aws_region=us-east-1" -var="table_name=franquicia-service-products"
   ```

   **CloudFormation**

   ```powershell
   aws cloudformation deploy `
     --template-file cloudformation/dynamodb-table.yaml `
     --stack-name franquicia-service-dynamodb `
     --parameter-overrides TableName=franquicia-service-products `
     --region us-east-1
   ```

2. Crea un rol de ejecución para el servicio con acceso limitado a la tabla y al índice
   `GSI1`. Como mínimo, revisa las acciones que usa la aplicación (`DescribeTable`,
   `GetItem`, `PutItem`, `UpdateItem`, `DeleteItem` y `Query`) y restringe los recursos
   al ARN de esa tabla y su índice. Adjunta ese rol al runtime de cómputo.

3. Publica la imagen en Amazon ECR. En PowerShell, define la región y el nombre del
   repositorio y ejecuta:

   ```powershell
   $region = "us-east-1"
   $accountId = (aws sts get-caller-identity --query Account --output text)
   $repository = "franquicia-service"
   aws ecr create-repository --repository-name $repository --region $region
   docker build -t $repository .
   aws ecr get-login-password --region $region |
     docker login --username AWS --password-stdin "$accountId.dkr.ecr.$region.amazonaws.com"
   docker tag "$($repository):latest" "$accountId.dkr.ecr.$region.amazonaws.com/$($repository):latest"
   docker push "$accountId.dkr.ecr.$region.amazonaws.com/$($repository):latest"
   ```

   Si el repositorio ya existe, omite `aws ecr create-repository`. Para App Runner, crea
   un rol de acceso ECR si el repositorio es privado.

4. En AWS App Runner, selecciona **Create service** → **Container registry** → **Amazon
   ECR**, elige la imagen publicada y habilita el despliegue automático solo si lo
   deseas. En la configuración del servicio define el puerto `8080`, asigna un rol de
   instancia de App Runner con permisos limitados sobre la tabla DynamoDB y el índice
   `GSI1`, y configura las variables:

   | Variable | Valor |
   |---|---|
   | `SPRING_PROFILES_ACTIVE` | `aws` |
   | `APP_DYNAMODB_TABLE_NAME` | Nombre de la tabla creada |
   | `AWS_REGION` | Región en la que se creó la tabla |

   El rol de instancia debe confiar en `tasks.apprunner.amazonaws.com` y permitir al
   menos las acciones que utiliza el servicio: `dynamodb:DescribeTable`,
   `dynamodb:GetItem`, `dynamodb:PutItem`, `dynamodb:UpdateItem`,
   `dynamodb:DeleteItem` y `dynamodb:Query`. Limita `Resource` al ARN de la tabla y
   `table/index/GSI1`. App Runner provee credenciales temporales a la aplicación. El
   perfil `aws` no inicia DynamoDB Local ni carga los datos de ejemplo.

5. Espera que App Runner muestre el servicio como **Running** y valida
   `GET /api/v1/franchises/{id}` o `GET /v3/api-docs` contra el dominio HTTPS que
   asigne. Los identificadores de
   demostración del CSV local no existirán en AWS salvo que se creen explícitamente.

6. Al terminar pruebas, elimina el servicio App Runner, la imagen o repositorio ECR y
   el stack/tabla que ya no uses. DynamoDB bajo demanda y los runtimes administrados
   pueden generar cargos.

Antes de habilitar Swagger en un entorno público, limita su acceso o desactívalo según
la política de exposición del servicio (`springdoc.api-docs.enabled=false` y
`springdoc.swagger-ui.enabled=false`).
