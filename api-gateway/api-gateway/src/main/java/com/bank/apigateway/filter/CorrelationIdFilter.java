package com.bank.apigateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class CorrelationIdFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(CorrelationIdFilter.class);
    private static final String CORRELATION_ID = "X-Correlation-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        HttpHeaders headers = exchange.getRequest().getHeaders();
        String existingId = headers.getFirst(CORRELATION_ID);

        String correlationId = (existingId != null)
                ? existingId
                : UUID.randomUUID().toString();

        ServerWebExchange updatedExchange = exchange.mutate()
                .request(builder -> builder.header(CORRELATION_ID, correlationId))
                .build();

        log.info("Incoming request {} {} with correlation-id {}",
                updatedExchange.getRequest().getMethod(),
                updatedExchange.getRequest().getPath(),
                correlationId);

        return chain.filter(updatedExchange);
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
