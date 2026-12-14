package com.api.franquicias.franquiciasservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

/**
 * FranquiciaServiceApplication
 *
 * @author Diego Ahumada
 *
 * Punto de entrada de la aplicación de gestión de franquicias.
 */
@SpringBootApplication
@OpenAPIDefinition(info = @Info(
		title = "API de Franquicias",
		version = "v1",
		description = "API reactiva para administrar franquicias, sucursales y productos. "
				+ "Los cambios de nombre se realizan parcialmente mediante PATCH."
))
public class FranquiciaServiceApplication {

	/** Inicia el contexto de Spring Boot y pone en marcha el servicio. */
	public static void main(String[] args) {
		SpringApplication.run(FranquiciaServiceApplication.class, args);
	}

}
