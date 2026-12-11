/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file choose Tools | Templates
 * and open the template in the editor.
 */
package info.hccis.squash;

import info.hccis.squash.rest.FoodDeliveryOrderService;
import info.hccis.squash.rest.FoodDeliveryOrderServiceSecure;
import info.hccis.squash.rest.GraphQLService;
import info.hccis.squash.rest.OAuthService;
import info.hccis.squash.rest.SkillsAssessmentService;
import io.swagger.v3.jaxrs2.integration.resources.OpenApiResource;
import io.swagger.v3.oas.integration.SwaggerConfiguration;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.PostConstruct;
import javax.ws.rs.ApplicationPath;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.stereotype.Component;

/**
 * Jersey will handle the restful web services
 * @author cis2232
 * @since 2023
 * @modified 20261207 Harry Abraham Issue#7 Registered the food delivery REST,
 * OAuth and GraphQL services and the Swagger (OpenAPI) resource.
 * @modified 20261211 Harry Abraham Issue#7 Registered the secured get all
 * service (FoodDeliveryOrderServiceSecure).
 */
@Component
@ApplicationPath("/api")
public class JerseyConfig extends ResourceConfig {

    @PostConstruct
    private void init() {
        registerClasses(SkillsAssessmentService.class,
                FoodDeliveryOrderService.class,
                FoodDeliveryOrderServiceSecure.class,
                OAuthService.class,
                GraphQLService.class);

        //Issue#7 Swagger: publishes the API description at /api/openapi.json
        //which the Swagger page (/swagger-ui.html) reads.
        register(createOpenApiResource());
    }

    /**
     * Set up Swagger (OpenAPI) to describe the REST services in the rest
     * package. Also tells Swagger that the secured service uses a Bearer JWT
     * token, so the Swagger page shows an "Authorize" button.
     *
     * @return the OpenAPI resource to register with Jersey
     * @since 20261207
     * @author Harry Abraham
     */
    private OpenApiResource createOpenApiResource() {

        OpenAPI openApi = new OpenAPI()
                .info(new Info()
                        .title("Food Delivery Calculator API")
                        .version("1.0")
                        .description("CIS2232 Sprint 4 REST API (Harry Abraham)"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));

        Set<String> resourcePackages = new HashSet<>();
        resourcePackages.add("info.hccis.squash.rest");

        SwaggerConfiguration swaggerConfiguration = new SwaggerConfiguration()
                .openAPI(openApi)
                .prettyPrint(true)
                .resourcePackages(resourcePackages);

        OpenApiResource openApiResource = new OpenApiResource();
        openApiResource.setOpenApiConfiguration(swaggerConfiguration);
        return openApiResource;
    }
}
