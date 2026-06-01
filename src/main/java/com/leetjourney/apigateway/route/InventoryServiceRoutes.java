package com.leetjourney.apigateway.route;

import org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class InventoryServiceRoutes {

    private static final WebClient webClient = WebClient.create();

    @Bean
    public RouterFunction<ServerResponse> inventoryRoutes() {
        return GatewayRouterFunctions.route("inventory-service")
                .route(RequestPredicates.path("/api/v1/inventory/venue/{venueId}"),
                        request -> forwardWithPathVariable(request, "venueId", "http://localhost:8081/api/v1/inventory/venue/"))

                .route(RequestPredicates.path("/api/v1/inventory/event/{eventId}"),
                        request -> forwardWithPathVariable(request, "eventId", "http://localhost:8081/api/v1/inventory/event/"))
                .build();
    }


    private static ServerResponse forwardWithPathVariable(ServerRequest request,
                                                                String pathVariable,
                                                                String baseUrl) {
        String value = request.pathVariable(pathVariable);

        String body = webClient
                .method(request.method())
                .uri(baseUrl + value)
                .retrieve()
                .bodyToMono(String.class)
                .block(); // block() call for synchronous behavior - not ideal for production systems, but suitable for learning purposes

        return ServerResponse.ok().body(body);
    }


    @Bean
    public RouterFunction<ServerResponse> inventoryServiceApiDocs() {

        return GatewayRouterFunctions.route("inventory-service-api-docs")
                .GET("/docs/inventoryservice/V1/api-docs", HandlerFunctions.http())
                .before(BeforeFilterFunctions.uri("http://localhost:8081"))
                .filter(FilterFunctions.setPath("/V1/api-docs"))
                .build();
    }

}
