package co.com.credit.api;

import co.com.credit.api.handler.AuditHandler;
import co.com.credit.api.handler.RequestValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import java.util.Map;

import static org.springframework.web.reactive.function.server.RequestPredicates.path;

@Configuration
@RequiredArgsConstructor
public class RouterRest {

    private static final String API_V1 = "/api/v1";
    private static final Map<String, String> INFO_HEADERS = Map.of(
            Constants.MESSAGE_ID, Constants.MESSAGE_ID_REGEX
    );


    private final AuditHandler auditHandler;

    private final RequestValidator validator;

    @Bean
    public RouterFunction<ServerResponse> routerFunction() {

        return RouterFunctions.route()
                .path(API_V1, api -> api
                        .nest(path("/events"), events -> events
                                .GET("/{clientId}", auditHandler::getEventsByClientId)
                                .GET("", auditHandler::getAllEvents)
                        )
                        .nest(path("/credits"), credits -> credits
                                .GET("/by-state", auditHandler::getCreditsByState)
                                .GET("/by-limit", auditHandler::getCreditsGreaterThan)
                                .GET("/{clientId}", auditHandler::getCreditByClientId)
                                .GET("", auditHandler::getAllCredits)

                        )
                )
                .filter((request, next) ->
                        validator.requireHeaders(request, INFO_HEADERS)
                                .flatMap(result -> next.handle(request))
                )
                .build();
    }
}
