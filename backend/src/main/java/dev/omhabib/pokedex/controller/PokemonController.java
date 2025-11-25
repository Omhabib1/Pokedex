package dev.omhabib.pokedex.controller;

import dev.omhabib.pokedex.service.*;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import java.util.List;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/v1/pokemon")
public class PokemonController {
    private static final Logger logger = Logger.getLogger(PokemonController.class.getName());
    private final PokemonService service;

    public PokemonController(PokemonService service) {
        this.service = service;
    }

    @GetMapping("/{name}")
    public Mono<ResponseEntity<String>> getPokemon(@PathVariable("name") @Pattern(regexp = "^[a-zA-Z0-9-]+$") String name) {
        return service.getPokemon(name)
                .map(json -> {
                    if (json == null || json.isEmpty() || json.equals("")) {
                        return ResponseEntity.status(502).body("{\"error\":\"upstream error\"}");
                    }
                    return ResponseEntity.ok().body(json);
                });
    }

    @GetMapping("/{name}/species")
    public Mono<ResponseEntity<String>> getSpecies(@PathVariable("name") String name) {
        return service.getPokemonSpecies(name)
                .map(json -> {
                    if (json == null || json.isEmpty() || json.equals("")) {
                        return ResponseEntity.status(502).body("{\"error\":\"upstream error\"}");
                    }
                    return ResponseEntity.ok().body(json);
                });
    }

    @GetMapping("/suggest/{query}")
    public ResponseEntity<List<String>> suggest(@PathVariable("query") String query) {
        return ResponseEntity.ok(service.recommend(query));
    }

    @GetMapping("/names")
    public ResponseEntity<List<String>> names() {
        return ResponseEntity.ok(service.getAllPokemonNames());
    }
}
