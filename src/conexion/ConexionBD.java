package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase que se conecta a la base de datos MySQL.
 *
 * PATRÓN DE DISEÑO: SINGLETON
 *   - Dónde: atributo estático "instancia", constructor private y getInstancia().
 *   - Para qué: garantizar una sola conexión para toda la aplicación.
 *
 * PILAR POO: ENCAPSULAMIENTO
 *   - Dónde: datos de conexión y objeto Connection son private.
 */
public class ConexionBD {

    // Selector de servidor: true = MySQL local (pruebas), false = servidor remoto Aiven
    private static final boolean USAR_LOCAL = true;

    // ---------- Servidor remoto (Aiven) ----------
    // sslMode=REQUIRED   -> conexión cifrada (Aiven lo exige)
    // serverTimezone=UTC -> zona horaria para guardar bien las fechas
    private static final String URL_REMOTO =
            "jdbc:mysql://mysql-2773bfae-mysql-p1.g.aivencloud.com:12384/almacenitlafinal"
            + "?sslMode=REQUIRED&serverTimezone=UTC";
    private static final String USUARIO_REMOTO = "avnadmin";
    private static final String CLAVE_REMOTO = ""; // Por seguridad, la contraseña no se sube al repositorio

    // ---------- Servidor local (pruebas) ----------
    // sslMode=DISABLED              -> sin cifrado (la conexión no sale de la PC)
    // allowPublicKeyRetrieval=true  -> permite autenticarse sin SSL
    // createDatabaseIfNotExist=true -> crea la base de datos si no existe
    private static final String URL_LOCAL =
            "jdbc:mysql://localhost:3306/almacenitlafinal"
            + "?sslMode=DISABLED&serverTimezone=UTC"
            + "&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true";
    private static final String USUARIO_LOCAL = "root";
    private static final String CLAVE_LOCAL = "root1234";

    // SINGLETON (pieza 1): aquí se guarda la ÚNICA instancia de esta clase
    private static ConexionBD instancia;

    // La conexión real con MySQL
    private Connection conexion;

    /**
     * SINGLETON (pieza 2): constructor PRIVADO.
     * Nadie fuera de esta clase puede hacer "new ConexionBD()".
     */
    private ConexionBD() throws SQLException {
        try {
            // Carga el driver de MySQL (el .jar de la carpeta lib)
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver de MySQL en la carpeta lib", e);
        }

        // Abre la conexión con el servidor elegido
        if (USAR_LOCAL) {
            conexion = DriverManager.getConnection(URL_LOCAL, USUARIO_LOCAL, CLAVE_LOCAL);
        } else {
            conexion = DriverManager.getConnection(URL_REMOTO, USUARIO_REMOTO, CLAVE_REMOTO);
        }
    }

    /**
     * SINGLETON (pieza 3): único punto de acceso a la conexión.
     * La primera vez crea el objeto; las siguientes devuelve el mismo.
     */
    public static ConexionBD getInstancia() throws SQLException {
        if (instancia == null || instancia.conexion.isClosed()) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    /** Getter: entrega la conexión para ejecutar consultas SQL. */
    public Connection getConexion() {
        return conexion;
    }
}