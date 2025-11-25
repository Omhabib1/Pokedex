package dev.omhabib.pokedex.service;

import dev.omhabib.pokedex.client.PokeApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.annotation.PostConstruct;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PokemonService {
    private final PokeApiClient client;
    private final Cache<String, String> cache;
    private final String pokeBaseUrl;
    private final List<String> allPokemonNames = new ArrayList<>();

    public PokemonService(PokeApiClient client,
                          @Value("${cache.ttl-seconds:3600}") long ttlSeconds,
                          @Value("${cache.max-size:1000}") long maxSize,
                          @Value("${pokeapi.base-url:https://pokeapi.co/api/v2}") String pokeBaseUrl) {
        this.client = client;
        this.pokeBaseUrl = pokeBaseUrl;
        this.cache = Caffeine.newBuilder()
                .expireAfterWrite(Duration.ofSeconds(ttlSeconds))
                .maximumSize(maxSize)
                .build();
    }

    public Mono<String> getPokemon(String name) {
        String key = "pokemon:" + name.toLowerCase();
        String cached = cache.getIfPresent(key);
        if (cached != null) {
            return Mono.just(cached);
        }
        return client.getPokemonRaw(name)
                .doOnNext(json -> cache.put(key, json));
    }

    public Mono<String> getPokemonSpecies(String idOrName) {
        String key = "species:" + idOrName.toLowerCase();
        String cached = cache.getIfPresent(key);
        if (cached != null) return Mono.just(cached);
        return client.getPokemonSpeciesRaw(idOrName)
                .doOnNext(json -> cache.put(key, json));
    }

    @PostConstruct
    public void loadAllPokemon() {
        try {
            String json = WebClient.create(pokeBaseUrl)
                    .get()
                    .uri(uriBuilder -> uriBuilder.path("/pokemon").queryParam("limit", 2000).build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (json != null) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode node = mapper.readTree(json).get("results");
                if (node != null && node.isArray()) {
                    for (JsonNode n : node) {
                        if (n.has("name")) allPokemonNames.add(n.get("name").asText());
                    }
                }
            }
        } catch (Exception e) {
            // Log but don't fail startup hard; fallback is empty list
            e.printStackTrace();
        }
    }

    public List<String> recommend(String input) {
        if (input == null || input.isBlank()) return List.of();
        String q = input.toLowerCase();
        LevenshteinDistance ld = new LevenshteinDistance();
        List<String> result = new ArrayList<>();
        for (String name : allPokemonNames) {
            String n = name.toLowerCase();
            int maxLen = Math.max(q.length(), n.length());
            if (maxLen == 0) continue;
            Integer dist = ld.apply(q, n);
            if (dist == null) continue;
            int score = (int) ((1.0 - ((double) dist / maxLen)) * 100);
            if (score > 70) result.add(name);
        }

        return result.stream()
                .sorted(Comparator.comparingInt((String a) -> {
                    String n = a.toLowerCase();
                    Integer d = ld.apply(n, q);
                    int max = Math.max(q.length(), n.length());
                    if (d == null || max == 0) return 0;
                    return (int) ((1.0 - ((double) d / max)) * 100);
                }).reversed())
                .limit(10)
                .collect(Collectors.toList());
    }

    // Expose the loaded list safely for other components (e.g., controller)
    public List<String> getAllPokemonNames() {
        return List.copyOf(allPokemonNames);
    }
}
