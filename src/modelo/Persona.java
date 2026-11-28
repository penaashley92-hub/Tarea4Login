package modelo;

/**
 * Representa a una persona de forma general.
 *
 * PILAR POO: ABSTRACCIÓN
 * Es una clase "abstract": no se pueden crear objetos Persona
 * directamente. Solo sirve como molde para las clases hijas.
 *
 * PILAR POO: ENCAPSULAMIENTO
 * Los atributos son private y se acceden con getters y setters.
 */
public abstract class Persona {

    // Atributos (coinciden con columnas de la tabla USUARIOS)
    private String nombre;     // columna Nombre
    private String apellido;   // columna Apellido
    private String telefono;   // columna Telefono
    private String email;      // columna Email

    // Constructor vacío
    public Persona() {
    }

    // Constructor con datos
    public Persona(String nombre, String apellido, String telefono, String email) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.email = email;
    }

    /**
     * Método ABSTRACTO: no tiene cuerpo.
     * Cada clase hija está obligada a escribir su propia versión.
     * (Base del POLIMORFISMO)
     */
    public abstract String mostrarInfo();

    // ---------- Getters y Setters (ENCAPSULAMIENTO) ----------

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}