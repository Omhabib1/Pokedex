package dev.omhabib.pokedex.client;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClientResponse;

import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

@Component
public class PokeApiClient {
    private static final Logger logger = Logger.getLogger(PokeApiClient.class.getName());
    private final WebClient webClient;

    public PokeApiClient(WebClient webClient) {
        this.webClient = webClient;
    }

    public Mono<String> getPokemonRaw(String name) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/pokemon/{name}").build(name.toLowerCase()))
                .retrieve()
                .bodyToMono(String.class)
                .onErrorResume(WebClientResponseException.class, e -> {
                    logger.severe("WebClient error for pokemon " + name + ": " + e.getStatusCode() + " - " + e.getMessage());
                    return Mono.just("");
                })
                .onErrorResume(Exception.class, e -> {
                    logger.severe("Error fetching pokemon " + name + ": " + e.getClass().getSimpleName() + " - " + e.getMessage());
                    return Mono.just("");
                });
    }

    public Mono<String> getPokemonSpeciesRaw(String idOrName) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/pokemon-species/{id}").build(idOrName.toLowerCase()))
                .retrieve()
                .bodyToMono(String.class)
                .onErrorResume(WebClientResponseException.class, e -> {
                    logger.severe("WebClient error for species " + idOrName + ": " + e.getStatusCode() + " - " + e.getMessage());
                    return Mono.just("");
                })
                .onErrorResume(Exception.class, e -> {
                    logger.severe("Error fetching species " + idOrName + ": " + e.getClass().getSimpleName() + " - " + e.getMessage());
                    return Mono.just("");
                });
    }
}
