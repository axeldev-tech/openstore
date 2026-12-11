package com.openstore.commons.web;

import java.time.Duration;
import java.util.function.Supplier;

import org.springframework.http.HttpHeaders;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/**
 * Crea los RestClient para llamar a otros servicios:
 * timeout de conexión y lectura, y reenvío del JWT del usuario (Authorization: Bearer).
 */
public final class RestClientFactory {

    private RestClientFactory() {
    }

    public static RestClient create(String baseUrl, Duration connectTimeout, Duration readTimeout) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .requestInterceptor(forwardBearerToken())
                .build();
    }

    /** Ejecuta la llamada y, si falla por red o timeout, la reintenta una sola vez. */
    public static <T> T withOneRetry(Supplier<T> call) {
        try {
            return call.get();
        } catch (ResourceAccessException firstFailure) {
            return call.get();
        }
    }

    private static ClientHttpRequestInterceptor forwardBearerToken() {
        return (request, body, execution) -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth instanceof JwtAuthenticationToken jwt && request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION) == null) {
                request.getHeaders().setBearerAuth(jwt.getToken().getTokenValue());
            }
            return execution.execute(request, body);
        };
    }
}
