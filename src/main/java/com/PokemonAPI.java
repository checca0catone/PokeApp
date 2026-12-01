package com;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;

public class PokemonAPI {
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public Optional<PokemonInfo> fetchPokemon(String nameOrId) {
        String encoded = URLEncoder.encode(nameOrId, StandardCharsets.UTF_8);
        URI uri = URI.create("https://pokeapi.co/api/v2/pokemon/" + encoded);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        try {
            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 404) {
                return Optional.empty();
            }

            if (response.statusCode() != 200) {
                System.out.println("Risposta HTTP inattesa da PokéAPI: " + response.statusCode());
                return Optional.empty();
            }

            JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
            int id = root.get("id").getAsInt();
            String name = root.get("name").getAsString().toLowerCase();

            String type1 = null;
            String type2 = null;

            JsonArray typesArray = root.getAsJsonArray("types");
            for (JsonElement element : typesArray) {
                JsonObject typeObj = element.getAsJsonObject();
                int slot = typeObj.get("slot").getAsInt();
                String typeName = typeObj.getAsJsonObject("type").get("name").getAsString();

                if (slot == 1) {
                    type1 = typeName;
                } else if (slot == 2) {
                    type2 = typeName;
                }
            }

            if (type1 == null || type1.isBlank()) {
                return Optional.empty();
            }

            return Optional.of(new PokemonInfo(id, name, type1, type2));
        } catch (IOException e) {
            System.out.println("Errore di rete durante la chiamata a PokéAPI: " + e.getMessage());
            return Optional.empty();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Richiesta interrotta.");
            return Optional.empty();
        }
    }
}