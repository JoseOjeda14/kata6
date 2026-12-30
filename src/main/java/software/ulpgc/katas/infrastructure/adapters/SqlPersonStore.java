package software.ulpgc.katas.infrastructure.adapters;

import software.ulpgc.katas.architecture.model.Person;
import software.ulpgc.katas.architecture.ports.PersonStore;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class SqlPersonStore implements PersonStore {
    private final Connection connection;
    private final SqlDialect dialect;

    public SqlPersonStore(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
    }

    @Override
    public List<Person> loadAll() {
        throw new UnsupportedOperationException("Pendiente de implementar loadAll()");
    }

    @Override
    public Person load(int id) {
        throw new UnsupportedOperationException("Pendiente de implementar load(int id)");
    }

    @Override
    public void store(Person person) {
    }

    @Override
    public void store(List<Person> people) {
    }

    @Override
    public void close() throws IOException {
    }

    public interface SqlDialect {
        String createPersonTable();
        String addPerson();
        String loadAll();
        String loadPersonById();
    }
}
