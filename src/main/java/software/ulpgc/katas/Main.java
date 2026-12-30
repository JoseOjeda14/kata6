package software.ulpgc.katas;

import software.ulpgc.katas.architecture.model.Person;
import software.ulpgc.katas.architecture.ports.PersonStore;
import software.ulpgc.katas.infrastructure.adapters.InMemoryPersonStore;
import software.ulpgc.katas.infrastructure.adapters.SqlPersonStore;
import software.ulpgc.katas.infrastructure.dialects.MysqlDialect;
import software.ulpgc.katas.infrastructure.dialects.SqliteDialect;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

public class Main {
    private static final String SQLITE_URL = "jdbc:sqlite:db/sqlite/people.db";
    private static final String SQLITE_FAIL_URL = "jdbc:sqlite:db/carpeta_inexistente/people.db";
    private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/people";
    private static final String MYSQL_USER = "user";
    private static final String MYSQL_PASSWORD = "1234";

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "";
        try {
            switch (mode) {
                case "--fail" -> demoSqliteAndMemory(SQLITE_FAIL_URL);
                case "--mysql" -> migrateSqliteToMysql();
                default -> demoSqliteAndMemory(SQLITE_URL);
            }
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage() + " (SQLState=" + e.getSQLState() + ")");
        } catch (IOException e) {
            System.err.println("Error closing storage resource: " + e.getMessage());
        }
    }

    private static void demoSqliteAndMemory(String sqliteUrl) throws SQLException, IOException {
        List<Person> sample = List.of(
                new Person(1, "Jose", Instant.parse("2000-01-15T00:00:00Z")),
                new Person(2, "Miguel", Instant.parse("2001-06-20T00:00:00Z"))
        );

        List<Person> fromSqlite;
        try (Connection connection = DriverManager.getConnection(sqliteUrl);
             PersonStore store = new SqlPersonStore(connection, new SqliteDialect())) {
            store.store(sample);
            fromSqlite = store.loadAll();
            System.out.println("SQLite loadAll: " + fromSqlite);
            System.out.println("SQLite load(1): " + store.load(1));
        }

        List<Person> fromMemory;
        try (PersonStore store = new InMemoryPersonStore()) {
            store.store(sample);
            fromMemory = store.loadAll();
            System.out.println("Memory loadAll: " + fromMemory);
        }

        System.out.println("Same result (SQLite == Memory): " + fromSqlite.equals(fromMemory));
    }

    private static void migrateSqliteToMysql() throws SQLException, IOException {
        try (Connection sourceConnection = DriverManager.getConnection(SQLITE_URL);
             Connection targetConnection = DriverManager.getConnection(MYSQL_URL, MYSQL_USER, MYSQL_PASSWORD);
             PersonStore source = new SqlPersonStore(sourceConnection, new SqliteDialect());
             PersonStore target = new SqlPersonStore(targetConnection, new MysqlDialect())) {
            List<Person> people = source.loadAll();
            if (people.isEmpty()) {
                System.out.println("SQLite is empty; run without --mysql first.");
                return;
            }
            target.store(people);
            System.out.println("Migrated to MySQL:");
            target.loadAll().forEach(System.out::println);
        }
    }
}
