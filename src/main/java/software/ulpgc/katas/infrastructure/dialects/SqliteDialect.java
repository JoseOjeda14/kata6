package software.ulpgc.katas.infrastructure.dialects;

import software.ulpgc.katas.infrastructure.adapters.SqlPersonStore;

public class SqliteDialect implements SqlPersonStore.SqlDialect {
    @Override
    public String createPersonTable() {
        // TODO: devolver CREATE TABLE IF NOT EXISTS people (...) con tipos SQLite.
        throw new UnsupportedOperationException("Pendiente de implementar SqliteDialect.createPersonTable()");
    }

    @Override
    public String addPerson() {
        // TODO: devolver INSERT ... VALUES (?, ?, ?) ON CONFLICT(id) DO UPDATE SET ...
        throw new UnsupportedOperationException("Pendiente de implementar SqliteDialect.addPerson()");
    }

    @Override
    public String loadAll() {
        // TODO: devolver SELECT id, name, birthday FROM people.
        throw new UnsupportedOperationException("Pendiente de implementar SqliteDialect.loadAll()");
    }

    @Override
    public String loadPersonById() {
        // TODO: devolver SELECT id, name, birthday FROM people WHERE id = ? (parametrizada).
        throw new UnsupportedOperationException("Pendiente de implementar SqliteDialect.loadPersonById()");
    }
}
