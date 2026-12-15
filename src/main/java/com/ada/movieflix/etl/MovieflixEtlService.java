package com.ada.movieflix.etl;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MovieflixEtlService {

    private static final String DEFAULT_DB_URL = "jdbc:postgresql://localhost:5432/movieflix";
    private static final String DEFAULT_DB_USER = "movieflix";
    private static final String DEFAULT_DB_PASSWORD = "movieflix";

    private static final String DEFAULT_DATA_LAKE_DIR = "data-lake";

    public EtlReport run() {
        List<String> warnings = new ArrayList<>();

        Path dataLakeDir = Path.of(getEnv("DATA_LAKE_DIR", DEFAULT_DATA_LAKE_DIR));
        Path moviesCsv = dataLakeDir.resolve("movies.csv");
        Path usersCsv = dataLakeDir.resolve("users.csv");
        Path ratingsCsv = dataLakeDir.resolve("ratings.csv");

        Map<Long, MovieRow> movies = readMovies(moviesCsv, warnings);
        Map<Long, UserRow> users = readUsers(usersCsv, warnings);
        Map<Long, RatingRow> ratings = readRatings(ratingsCsv, movies, users, warnings);

        int moviesLoaded = 0;
        int usersLoaded = 0;
        int ratingsLoaded = 0;

        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);

            ensureDwSchemaAndTables(connection);
            moviesLoaded = loadMovies(connection, movies.values());
            usersLoaded = loadUsers(connection, users.values());
            ratingsLoaded = loadRatings(connection, ratings.values());

            connection.commit();
        } catch (SQLException e) {
            throw new IllegalStateException("Falha na carga ETL para PostgreSQL", e);
        }

        int invalidRecords = warnings.size();

        return new EtlReport(
                movies.size(),
                users.size(),
                ratings.size(),
                moviesLoaded,
                usersLoaded,
                ratingsLoaded,
                invalidRecords,
                List.copyOf(warnings)
        );
    }

    private Connection openConnection() throws SQLException {
        String dbUrl = getEnv("DB_URL", DEFAULT_DB_URL);
        String dbUser = getEnv("DB_USER", DEFAULT_DB_USER);
        String dbPassword = getEnv("DB_PASSWORD", DEFAULT_DB_PASSWORD);
        return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    }

    private Map<Long, MovieRow> readMovies(Path csvPath, List<String> warnings) {
        Map<Long, MovieRow> movies = new LinkedHashMap<>();
        for (String[] columns : readCsvRows(csvPath, warnings)) {
            if (columns.length != 4) {
                warnings.add("movies.csv linha invalida: quantidade de colunas diferente de 4");
                continue;
            }

            Long id = parseLong(columns[0], "movies.id", warnings);
            Integer year = parseInteger(columns[3], "movies.ano", warnings);
            String title = columns[1].trim();
            String genre = columns[2].trim();

            if (id == null || year == null || title.isBlank() || genre.isBlank()) {
                warnings.add("movies.csv registro invalido ignorado: " + String.join(",", columns));
                continue;
            }

            movies.put(id, new MovieRow(id, title, genre, year));
        }
        return movies;
    }

    private Map<Long, UserRow> readUsers(Path csvPath, List<String> warnings) {
        Map<Long, UserRow> users = new LinkedHashMap<>();
        for (String[] columns : readCsvRows(csvPath, warnings)) {
            if (columns.length != 4) {
                warnings.add("users.csv linha invalida: quantidade de colunas diferente de 4");
                continue;
            }

            Long id = parseLong(columns[0], "users.id", warnings);
            Integer age = parseInteger(columns[2], "users.idade", warnings);
            String name = columns[1].trim();
            String country = columns[3].trim();

            if (id == null || age == null || name.isBlank() || country.isBlank() || age < 0) {
                warnings.add("users.csv registro invalido ignorado: " + String.join(",", columns));
                continue;
            }

            users.put(id, new UserRow(id, name, age, country));
        }
        return users;
    }

    private Map<Long, RatingRow> readRatings(
            Path csvPath,
            Map<Long, MovieRow> movies,
            Map<Long, UserRow> users,
            List<String> warnings
    ) {
        Map<Long, RatingRow> ratings = new LinkedHashMap<>();
        for (String[] columns : readCsvRows(csvPath, warnings)) {
            if (columns.length != 5) {
                warnings.add("ratings.csv linha invalida: quantidade de colunas diferente de 5");
                continue;
            }

            Long id = parseLong(columns[0], "ratings.id", warnings);
            Long movieId = parseLong(columns[1], "ratings.movie_id", warnings);
            Long userId = parseLong(columns[2], "ratings.user_id", warnings);
            Integer score = parseInteger(columns[3], "ratings.nota", warnings);
            LocalDate ratingDate = parseDate(columns[4], "ratings.data_avaliacao", warnings);

            boolean basicValid = id != null && movieId != null && userId != null && score != null && ratingDate != null;
            if (!basicValid) {
                warnings.add("ratings.csv registro invalido ignorado: " + String.join(",", columns));
                continue;
            }

            if (score < 1 || score > 5) {
                warnings.add("ratings.csv nota fora do intervalo 1..5, id=" + id);
                continue;
            }

            if (!movies.containsKey(movieId)) {
                warnings.add("ratings.csv com movie_id inexistente no Data Lake, id=" + id + " movie_id=" + movieId);
                continue;
            }

            if (!users.containsKey(userId)) {
                warnings.add("ratings.csv com user_id inexistente no Data Lake, id=" + id + " user_id=" + userId);
                continue;
            }

            ratings.put(id, new RatingRow(id, movieId, userId, score, ratingDate));
        }
        return ratings;
    }

    private List<String[]> readCsvRows(Path csvPath, List<String> warnings) {
        List<String[]> rows = new ArrayList<>();
        if (!Files.exists(csvPath)) {
            throw new IllegalStateException("Arquivo CSV nao encontrado: " + csvPath);
        }

        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String line;
            boolean headerSkipped = false;
            while ((line = reader.readLine()) != null) {
                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }

                if (line.isBlank()) {
                    continue;
                }

                rows.add(line.split(",", -1));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao ler CSV: " + csvPath, e);
        }

        if (rows.isEmpty()) {
            warnings.add("CSV sem linhas de dados: " + csvPath);
        }

        return rows;
    }

    private void ensureDwSchemaAndTables(Connection connection) throws SQLException {
        String[] ddls = new String[] {
                "CREATE SCHEMA IF NOT EXISTS dw",
                """
                CREATE TABLE IF NOT EXISTS dw.filmes (
                    id BIGINT PRIMARY KEY,
                    titulo VARCHAR(255) NOT NULL,
                    genero VARCHAR(120) NOT NULL,
                    ano INTEGER NOT NULL CHECK (ano >= 1888)
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS dw.usuarios (
                    id BIGINT PRIMARY KEY,
                    nome VARCHAR(255) NOT NULL,
                    idade INTEGER NOT NULL CHECK (idade >= 0),
                    pais VARCHAR(120) NOT NULL
                )
                """,
                """
                CREATE TABLE IF NOT EXISTS dw.avaliacoes (
                    id BIGINT PRIMARY KEY,
                    filme_id BIGINT NOT NULL,
                    usuario_id BIGINT NOT NULL,
                    nota INTEGER NOT NULL CHECK (nota BETWEEN 1 AND 5),
                    data_avaliacao DATE NOT NULL,
                    CONSTRAINT fk_dw_avaliacoes_filme
                        FOREIGN KEY (filme_id)
                        REFERENCES dw.filmes (id),
                    CONSTRAINT fk_dw_avaliacoes_usuario
                        FOREIGN KEY (usuario_id)
                        REFERENCES dw.usuarios (id)
                )
                """,
                "CREATE INDEX IF NOT EXISTS idx_dw_avaliacoes_filme_id ON dw.avaliacoes(filme_id)",
                "CREATE INDEX IF NOT EXISTS idx_dw_avaliacoes_usuario_id ON dw.avaliacoes(usuario_id)",
                "CREATE INDEX IF NOT EXISTS idx_dw_avaliacoes_data ON dw.avaliacoes(data_avaliacao)"
        };

        try (Statement statement = connection.createStatement()) {
            for (String ddl : ddls) {
                statement.execute(ddl);
            }
        }
    }

    private int loadMovies(Connection connection, Iterable<MovieRow> movies) throws SQLException {
        String sql = """
                INSERT INTO dw.filmes (id, titulo, genero, ano)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE
                SET titulo = EXCLUDED.titulo,
                    genero = EXCLUDED.genero,
                    ano = EXCLUDED.ano
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int count = 0;
            for (MovieRow row : movies) {
                statement.setLong(1, row.id());
                statement.setString(2, row.titulo());
                statement.setString(3, row.genero());
                statement.setInt(4, row.ano());
                statement.addBatch();
                count++;
            }
            statement.executeBatch();
            return count;
        }
    }

    private int loadUsers(Connection connection, Iterable<UserRow> users) throws SQLException {
        String sql = """
                INSERT INTO dw.usuarios (id, nome, idade, pais)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE
                SET nome = EXCLUDED.nome,
                    idade = EXCLUDED.idade,
                    pais = EXCLUDED.pais
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int count = 0;
            for (UserRow row : users) {
                statement.setLong(1, row.id());
                statement.setString(2, row.nome());
                statement.setInt(3, row.idade());
                statement.setString(4, row.pais());
                statement.addBatch();
                count++;
            }
            statement.executeBatch();
            return count;
        }
    }

    private int loadRatings(Connection connection, Iterable<RatingRow> ratings) throws SQLException {
        String sql = """
                INSERT INTO dw.avaliacoes (id, filme_id, usuario_id, nota, data_avaliacao)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE
                SET filme_id = EXCLUDED.filme_id,
                    usuario_id = EXCLUDED.usuario_id,
                    nota = EXCLUDED.nota,
                    data_avaliacao = EXCLUDED.data_avaliacao
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int count = 0;
            for (RatingRow row : ratings) {
                statement.setLong(1, row.id());
                statement.setLong(2, row.movieId());
                statement.setLong(3, row.userId());
                statement.setInt(4, row.nota());
                statement.setDate(5, Date.valueOf(row.dataAvaliacao()));
                statement.addBatch();
                count++;
            }
            statement.executeBatch();
            return count;
        }
    }

    private Long parseLong(String value, String field, List<String> warnings) {
        String normalized = value == null ? "" : value.trim();
        if (normalized.isEmpty()) {
            warnings.add("Campo vazio: " + field);
            return null;
        }
        try {
            return Long.parseLong(normalized);
        } catch (NumberFormatException e) {
            warnings.add("Valor invalido para " + field + ": " + value);
            return null;
        }
    }

    private Integer parseInteger(String value, String field, List<String> warnings) {
        String normalized = value == null ? "" : value.trim();
        if (normalized.isEmpty()) {
            warnings.add("Campo vazio: " + field);
            return null;
        }
        try {
            return Integer.parseInt(normalized);
        } catch (NumberFormatException e) {
            warnings.add("Valor invalido para " + field + ": " + value);
            return null;
        }
    }

    private LocalDate parseDate(String value, String field, List<String> warnings) {
        String normalized = value == null ? "" : value.trim();
        if (normalized.isEmpty()) {
            warnings.add("Campo vazio: " + field);
            return null;
        }
        try {
            return LocalDate.parse(normalized);
        } catch (DateTimeParseException e) {
            warnings.add("Data invalida para " + field + ": " + value);
            return null;
        }
    }

    private String getEnv(String name, String fallback) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value;
    }

    private record MovieRow(Long id, String titulo, String genero, Integer ano) {
    }

    private record UserRow(Long id, String nome, Integer idade, String pais) {
    }

    private record RatingRow(Long id, Long movieId, Long userId, Integer nota, LocalDate dataAvaliacao) {
    }
}
