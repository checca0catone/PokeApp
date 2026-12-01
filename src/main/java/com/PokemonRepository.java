package com;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Optional;

public class PokemonRepository {
    private final String jdbcUrl;

    public PokemonRepository(String dbFileName) {
        this.jdbcUrl = "jdbc:sqlite:" + dbFileName;
        initializeDatabase();
    }

    private void initializeDatabase() {
        String sql = """
                CREATE TABLE IF NOT EXISTS Pokemon (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL UNIQUE,
                    type1 TEXT NOT NULL,
                    type2 TEXT NULL
                );
                """;

        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante l'inizializzazione del database SQLite", e);
        }
    }

    public Optional<PokemonInfo> findByNameOrId(String query) {
        boolean isNumeric = query.chars().allMatch(Character::isDigit);
        String sql = isNumeric
                ? "SELECT id, name, type1, type2 FROM Pokemon WHERE id = ? LIMIT 1;"
                : "SELECT id, name, type1, type2 FROM Pokemon WHERE name = ? LIMIT 1;";

        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (isNumeric) {
                pstmt.setInt(1, Integer.parseInt(query));
            } else {
                pstmt.setString(1, query);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }

                int id = rs.getInt("id");
                String name = rs.getString("name");
                String type1 = rs.getString("type1");
                String type2 = rs.getString("type2");

                return Optional.of(new PokemonInfo(id, name, type1, type2));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante la lettura da SQLite", e);
        }
    }

    public void save(PokemonInfo pokemon) {
        String sql = """
                INSERT OR REPLACE INTO Pokemon (id, name, type1, type2)
                VALUES (?, ?, ?, ?);
                """;

        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, pokemon.id());
            pstmt.setString(2, pokemon.name());
            pstmt.setString(3, pokemon.type1());
            if (pokemon.type2() != null) {
                pstmt.setString(4, pokemon.type2());
            } else {
                pstmt.setNull(4, Types.VARCHAR);
            }

            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante il salvataggio in SQLite", e);
        }
    }
}