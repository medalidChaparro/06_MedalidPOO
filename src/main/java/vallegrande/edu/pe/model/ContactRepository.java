package vallegrande.edu.pe.model;

import java.util.List;
import java.util.Optional;

public interface ContactRepository {

    Contact save(Contact contact);            // Crear/guardar contacto

    void remove(Contact contact);             // Eliminar contacto

    Optional<Contact> findById(String id);   // Buscar por ID

    List<Contact> findAll();                 // Listar todos los contactos
}