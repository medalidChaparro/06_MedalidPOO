package vallegrande.edu.pe;

import vallegrande.edu.pe.controller.ContactController;
import vallegrande.edu.pe.model.InMemoryContactRepository;
import vallegrande.edu.pe.view.ContactView;

public class App {

    public static void main(String[] args) {
        // Crear repositorio en memoria
        InMemoryContactRepository repo = new InMemoryContactRepository();

        // Crear controlador
        ContactController controller = new ContactController(repo);

        // Abrir la ventana de la vista
        new ContactView(controller);
    }
}