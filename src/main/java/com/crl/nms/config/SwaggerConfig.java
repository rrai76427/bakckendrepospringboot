package com.crl.nms.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.lang.reflect.Type;

@Configuration
@OpenAPIDefinition(info = @Info(title = "TELECOM_SCADA_API",
        description = "Api for managing and monitoring Telecom Scada system Info",
        contact = @Contact(name ="CENTRAL RESEARCH LABORATORY"),
        version = "Api/V1"),
        security = @SecurityRequirement(name= "bearerAuth"),
        servers = {@Server(description = "ProductionEnv", url = "${swagger.server.url}")}
)

@SecurityScheme( name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class SwaggerConfig {

   @Value("${swagger.server.url}")
   private String swaggerServerUrl;
}
