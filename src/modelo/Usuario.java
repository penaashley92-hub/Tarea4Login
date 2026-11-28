package modelo;

/**
 * Usuario del sistema (el que inicia sesión).
 * Representa una fila de la tabla USUARIOS.
 *
 * PILAR POO: HERENCIA
 * "extends Persona" -> hereda nombre, apellido, telefono, email
 * y sus getters/setters. Solo agrega lo propio de un usuario.
 *
 * PILAR POO: POLIMORFISMO
 * Sobrescribe (@Override) mostrarInfo() de Persona y toString() de Object.
 */
public class Usuario extends Persona {

    // Atributos propios de Usuario
    private int idUser;        // columna idUser (PK, la genera MySQL)
    private String userName;   // columna UserName
    private String password;   // columna Password

    // Constructor vacío
    public Usuario() {
        super(); // llama al constructor vacío de Persona
    }

    // Constructor con todos los datos
    public Usuario(int idUser, String userName, String nombre, String apellido,
                   String telefono, String email, String password) {
        super(nombre, apellido, telefono, email); // Persona guarda sus datos
        this.idUser = idUser;
        this.userName = userName;
        this.password = password;
    }

    /** POLIMORFISMO: versión propia del método abstracto de Persona. */
    @Override
    public String mostrarInfo() {
        return getNombre() + " " + getApellido() + " (@" + userName + ")";
    }

    /** POLIMORFISMO: sobrescribe toString() heredado de Object. */
    @Override
    public String toString() {
        return mostrarInfo();
    }

    // ---------- Getters y Setters (ENCAPSULAMIENTO) ----------

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}