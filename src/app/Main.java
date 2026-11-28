package app;

import dao.UsuarioDAO;
import vista.LoginView;

import javax.swing.SwingUtilities;

/**
 * Punto de entrada de la aplicación.
 * Prepara la base de datos y abre la pantalla de inicio de sesión.
 */
public class Main {

    public static void main(String[] args) {
        // Verifica que la tabla USUARIOS exista antes de usar la aplicación
        new UsuarioDAO().crearTablaSiNoExiste();

        // Las ventanas de Swing deben crearse en el hilo de eventos de Swing (EDT)
        SwingUtilities.invokeLater(() -> {
            LoginView login = new LoginView();
            login.setVisible(true);
        });
    }
}