package com.InfraManagement.InfraManagement.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Infra Management Analytics API",
        version = "v1",
        description = "REST endpoints for infrastructure cost & usage analytics"
    ),
    servers = {
        @Server(url = "/", description = "Default Server URL")
    }
)
public class OpenAPIConfig {
    // additional customization can go here if needed
}
