# Evidencias de ejecución

## Estado de ejecución local

La verificación local se realizó con el perfil `local`, Spring Boot 4.2.0, Java 17
y puertos alternativos para evitar colisiones con otros procesos del entorno:

- API HTTP: `http://localhost:61675`.
- DynamoDB Local embebida: `http://localhost:61676`.
- Tabla creada: `franquicia-service-products`.
- Carga del CSV: completada al iniciar el servicio.
- Contrato OpenAPI: `GET /v3/api-docs` respondió `200`.
- Consulta de prueba: `GET /api/v1/franchises/franquicia-cafeteria-centro` respondió `200`.
- Swagger UI se sirvió correctamente en `/swagger-ui/index.html` y mostró las
  operaciones agrupadas con títulos y descripciones en español.

Las capturas se guardan en `docs/screenshots/`:

![Swagger UI generado desde OpenAPI](screenshots/swagger-ui.png)

![Respuesta HTTP de una franquicia sembrada localmente](screenshots/franchise-response.png)

## Pruebas automatizadas

La suite Maven contiene pruebas de servicios, controladores WebFlux y carga del CSV.
JaCoCo instrumenta la ejecución de pruebas y genera HTML/XML localmente.

| Métrica | Resultado |
|---|---:|
| Pruebas ejecutadas | 12 |
| Fallos | 0 |
| Errores | 0 |
| Omitidas | 0 |
| Instrucciones cubiertas | 60,1 % (1.033 de 1.719) |
| Líneas cubiertas | 65,1 % (300 de 461) |
| Ramas cubiertas | 48,1 % (25 de 52) |
| Métodos cubiertos | 58,6 % (75 de 128) |
| Clases cubiertas | 85,7 % (24 de 28) |
| Reporte HTML | `target/site/jacoco/index.html` |
| Reporte XML | `target/site/jacoco/jacoco.xml` |

La cobertura porcentual corresponde al reporte JaCoCo generado en esta ejecución y
puede variar cuando cambien las pruebas o el código. No se publica un umbral mínimo;
consulta el reporte HTML para el desglose por paquete y clase.

![Resumen HTML de cobertura JaCoCo](screenshots/jacoco-summary.png)

Para regenerar estas métricas:

```powershell
.\mvnw.cmd clean test
```

La cobertura de pruebas unitarias no equivale a cobertura de despliegue. El reporte
actual tampoco acredita el comportamiento de servicios AWS desplegados en una cuenta.
La CLI de Docker está instalada en el entorno de verificación, pero el motor Docker no
estaba disponible; por ello, no se afirma que la imagen/Compose se hayan construido o
ejecutado en este entorno.

## Evidencia AWS

No se ejecutó un despliegue en una cuenta AWS. `terraform/main.tf` y
`cloudformation/dynamodb-table.yaml` describen la tabla; el cómputo que ejecuta la API,
el rol IAM, el registro de contenedores y la URL pública deben aprovisionarse por
separado. No se presentan capturas AWS como si fueran despliegues reales.
