package co.com.credit.api;

import co.com.credit.api.handler.Handler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RequestPredicates.path;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
@RequiredArgsConstructor
public class RouterRest {

    private static final String API_V1 = "/api/v1";

    private final Handler handler;

    @Bean
    public RouterFunction<ServerResponse> routerFunction() {

        return RouterFunctions.route()
                .path(API_V1, api -> api
                        .nest(path("/credits"), clients -> clients
                                .GET("/{clientId}/audit", handler::getAuditByClientId)
                                .GET("/all", handler::getAllAudit)

                        )
                )
                .build();
    }
}
