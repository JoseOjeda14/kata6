package software.ulpgc.katas.infrastructure.adapters;

import software.ulpgc.katas.architecture.model.Person;
import software.ulpgc.katas.architecture.ports.PersonStore;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InMemoryPersonStore implements PersonStore {
    private final Map<Integer, Person> people = new LinkedHashMap<>();

    @Override
    public List<Person> loadAll() {
        return new ArrayList<>(people.values());
    }

    @Override
    public Person load(int id) {
        return people.get(id);
    }

    @Override
    public void store(Person person) {
        people.put(person.id(), person);
    }

    @Override
    public void store(List<Person> people) {
        for (Person person : people) {
            store(person);
        }
    }

    @Override
    public void close() {

    }
}
