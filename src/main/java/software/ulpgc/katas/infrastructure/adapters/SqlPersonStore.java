package software.ulpgc.katas.infrastructure.adapters;

import software.ulpgc.katas.architecture.model.Person;
import software.ulpgc.katas.architecture.ports.PersonStore;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class SqlPersonStore implements PersonStore {
    private final Connection connection;
    private final SqlDialect dialect;
    private final Statement statement;
    private final PreparedStatement addPersonStatement;
    private final PreparedStatement loadByIdStatement;

    public SqlPersonStore(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.connection.setAutoCommit(false);
        this.dialect = dialect;
        this.statement = connection.createStatement();
        this.statement.execute(dialect.createPersonTable());
        this.connection.commit();
        this.addPersonStatement = connection.prepareStatement(dialect.addPerson());
        this.loadByIdStatement = connection.prepareStatement(dialect.loadPersonById());
    }

    @Override
    public List<Person> loadAll() {
        try (ResultSet resultSet = statement.executeQuery(dialect.loadAll())) {
            return load(resultSet);
        } catch (SQLException e) {
            throw new IllegalStateException("Error loading all people", e);
        }
    }

    @Override
    public Person load(int id) {
        try {
            loadByIdStatement.setInt(1, id);
            try (ResultSet resultSet = loadByIdStatement.executeQuery()) {
                List<Person> result = load(resultSet);
                return result.isEmpty() ? null : result.getFirst();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error loading person with id=" + id, e);
        }
    }

    @Override
    public void store(Person person) {
        try {
            savePerson(person);
            connection.commit();
        } catch (SQLException e) {
            rollback(e);
            throw new IllegalStateException("Error storing person with id=" + person.id(), e);
        }
    }

    @Override
    public void store(List<Person> people) {
        try {
            for (Person person : people) {
                savePerson(person);
            }
            connection.commit();
        } catch (SQLException e) {
            rollback(e);
            throw new IllegalStateException("Error storing people batch", e);
        }
    }

    @Override
    public void close() throws IOException {
        try (Connection c = connection;
             Statement s = statement;
             PreparedStatement add = addPersonStatement;
             PreparedStatement byId = loadByIdStatement) {
            // Cierra todos los recursos en orden inverso automaticamente
        } catch (SQLException e) {
            throw new IOException("Error closing SQL resources", e);
        }
    }

    private void savePerson(Person person) throws SQLException {
        addPersonStatement.setInt(1, person.id());
        addPersonStatement.setString(2, person.name());
        addPersonStatement.setLong(3, person.birthday().getEpochSecond());
        addPersonStatement.executeUpdate();
    }

    private List<Person> load(ResultSet resultSet) throws SQLException {
        List<Person> result = new ArrayList<>();
        while (resultSet.next()) {
            result.add(readPerson(resultSet));
        }
        return result;
    }

    private Person readPerson(ResultSet resultSet) throws SQLException {
        return new Person(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                Instant.ofEpochSecond(resultSet.getLong("birthday"))
        );
    }

    private void rollback(SQLException cause) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            cause.addSuppressed(rollbackError);
        }
    }

    public interface SqlDialect {
        String createPersonTable();
        String addPerson();
        String loadAll();
        String loadPersonById();
    }
}
