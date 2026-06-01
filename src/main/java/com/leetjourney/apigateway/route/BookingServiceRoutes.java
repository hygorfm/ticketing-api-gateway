package com.leetjourney.apigateway.route;

import org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.filter.CircuitBreakerFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import java.net.URI;

@Configuration
public class BookingServiceRoutes {

    @Bean
    public RouterFunction<ServerResponse> bookingRoutes() {

        return GatewayRouterFunctions.route("booking-service")
                .POST("/api/v1/booking", HandlerFunctions.http())
                .before(BeforeFilterFunctions.uri("http://localhost:8082/api/v1/booking"))
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("bookingServiceCircuitBreaker",
                        URI.create("forward:/fallbackRoute")))
                .build();
    }


    @Bean
    public RouterFunction<ServerResponse> fallbackRoute() {
        return GatewayRouterFunctions.route("fallbackRoute")
                .POST("/fallbackRoute",
                        request -> ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE)
                                .body("Booking service is currently unavailable. Please try again later."))
                .build();
    }


    @Bean
    public RouterFunction<ServerResponse> bookingServiceApiDocs() {

        return GatewayRouterFunctions.route("booking-service-api-docs")
                .GET("/docs/bookingservice/V1/api-docs", HandlerFunctions.http())
                .before(BeforeFilterFunctions.uri("http://localhost:8082"))
                .filter(FilterFunctions.setPath("/V1/api-docs"))
                .build();
    }

}
