package com;

public record PokemonInfo(int id, String name, String type1, String type2) {
    public String formattedTypes() {
        return type2 == null ? type1 : type1 + " / " + type2;
    }
}