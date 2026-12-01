
package com;

import java.util.Locale;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        PokemonRepository repository = new PokemonRepository("pokemon.db");
        PokemonAPI apiClient = new PokemonAPI();

        System.out.println("RICERCA POKEMON");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("\nInserisci nome o ID (oppure 'esci'): ");
                if (!scanner.hasNextLine()) {
                    break;
                }

                String rawInput = scanner.nextLine();
                if (rawInput == null || rawInput.isBlank()) {
                    continue;
                }

                String query = rawInput.trim().toLowerCase(Locale.ROOT);
                if (query.equals("esci") || query.equals("exit") || query.equals("quit")) {
                    break;
                }

                var cached = repository.findByNameOrId(query);
                if (cached.isPresent()) {
                    printPokemon(cached.get(), "Database SQLite (locale)");
                    continue;
                }

                var fetched = apiClient.fetchPokemon(query);
                if (fetched.isEmpty()) {
                    System.out.println("Nessun Pokémon trovato per '" + query);
                    continue;
                }

                repository.save(fetched.get());
                printPokemon(fetched.get(), "PokéAPI (salvato in SQLite)");
            }
        }
    }

    private static void printPokemon(PokemonInfo p, String source) {
        System.out.printf("[%s] #%d - %s | Tipi: %s%n",
                source, p.id(), p.name(), p.formattedTypes());
    }
}