package software.ulpgc.katas.infrastructure.dialects;

import software.ulpgc.katas.infrastructure.adapters.SqlPersonStore;

public class SqliteDialect implements SqlPersonStore.SqlDialect {
    private static final String CREATE_PEOPLE_TABLE = """
            CREATE TABLE IF NOT EXISTS people (
                id INTEGER NOT NULL UNIQUE,
                name TEXT,
                birthday INT,
                PRIMARY KEY (id)
            )
            """;

    private static final String ADD_PERSON = """
            INSERT INTO people (id, name, birthday)
            VALUES (?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                name = excluded.name,
                birthday = excluded.birthday
            """;

    private static final String LOAD_ALL_PEOPLE = "SELECT id, name, birthday FROM people";
    private static final String LOAD_PERSON_BY_ID = "SELECT id, name, birthday FROM people WHERE id = ?";

    @Override
    public String createPersonTable() {
        return CREATE_PEOPLE_TABLE;
    }

    @Override
    public String addPerson() {
        return ADD_PERSON;
    }

    @Override
    public String loadAll() {
        return LOAD_ALL_PEOPLE;
    }

    @Override
    public String loadPersonById() {
        return LOAD_PERSON_BY_ID;
    }
}
