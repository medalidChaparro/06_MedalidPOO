package vallegrande.edu.pe.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InMemoryContactRepository implements ContactRepository {

    private final List<Contact> contacts = new ArrayList<>();

    @Override
    public Contact save(Contact contact) {
        contacts.add(contact);
        return contact;
    }

    @Override
    public void remove(Contact contact) {
        contacts.remove(contact);
    }

    @Override
    public Optional<Contact> findById(String id) {
        return contacts.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<Contact> findAll() {
        return new ArrayList<>(contacts);
    }
}
