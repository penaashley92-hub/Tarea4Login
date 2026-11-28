package dao;

import conexion.ConexionBD;
import modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase de acceso a datos de la tabla USUARIOS.
 * Contiene todas las consultas SQL relacionadas con los usuarios.
 *
 * PATRÓN DE DISEÑO: DAO (Data Access Object)
 *   - Dónde: toda esta clase.
 *   - Para qué: separar el acceso a la base de datos de las ventanas.
 *     Las vistas solo llaman a métodos (listar, insertar...) sin escribir SQL.
 *
 * PATRÓN DE DISEÑO: SINGLETON (uso)
 *   - Dónde: método getConexion(), que obtiene la única conexión de ConexionBD.
 *
 * PILAR POO: POLIMORFISMO
 *   - Dónde: "implements IDao<Usuario>" y los métodos marcados con @Override.
 *   - Esta clase da su propia implementación del contrato CRUD de IDao.
 *
 * PILAR POO: ENCAPSULAMIENTO
 *   - Dónde: la constante TABLA y los métodos auxiliares son private.
 *
 * BORRADO LÓGICO:
 *   Los registros no se eliminan físicamente; se marca la fecha en deleted_at
 *   y las consultas solo muestran los registros con deleted_at IS NULL.
 */
public class UsuarioDAO implements IDao<Usuario> {

    // Nombre de la tabla en la base de datos
    private static final String TABLA = "USUARIOS";

    /**
     * Obtiene la conexión compartida.
     * SINGLETON: siempre se reutiliza la misma instancia de ConexionBD.
     */
    private Connection getConexion() throws SQLException {
        return ConexionBD.getInstancia().getConexion();
    }

    /**
     * Crea la tabla USUARIOS si todavía no existe.
     * Si la tabla ya existe, no realiza ningún cambio.
     */
    public void crearTablaSiNoExiste() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLA + " ("
                + " idUser INT AUTO_INCREMENT PRIMARY KEY,"
                + " UserName VARCHAR(50) NOT NULL UNIQUE,"
                + " Nombre VARCHAR(50) NOT NULL,"
                + " Apellido VARCHAR(50) NOT NULL,"
                + " Telefono VARCHAR(20) NOT NULL,"
                + " Email VARCHAR(100) NOT NULL,"
                + " Password VARCHAR(255) NOT NULL,"
                + " created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                + " updated_at TIMESTAMP NULL,"
                + " deleted_at TIMESTAMP NULL"
                + ")";

        try (Statement st = getConexion().createStatement()) {
            st.executeUpdate(sql);
        } catch (SQLException e) {
            System.out.println("Error creando la tabla: " + e.getMessage());
        }
    }

    // ===================== CREATE =====================

    /**
     * Registra un nuevo usuario.
     * idUser y created_at los genera MySQL automáticamente.
     * @param u usuario con los datos del formulario de registro
     * @return true si se insertó correctamente
     */
    @Override
    public boolean insertar(Usuario u) {
        String sql = "INSERT INTO " + TABLA
                + " (UserName, Nombre, Apellido, Telefono, Email, Password)"
                + " VALUES (?, ?, ?, ?, ?, ?)";

        // PreparedStatement: los valores viajan separados del SQL (evita inyección SQL)
        try (PreparedStatement ps = getConexion().prepareStatement(sql)) {
            ps.setString(1, u.getUserName());
            ps.setString(2, u.getNombre());      // getter heredado de Persona
            ps.setString(3, u.getApellido());
            ps.setString(4, u.getTelefono());
            ps.setString(5, u.getEmail());
            ps.setString(6, u.getPassword());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al insertar: " + e.getMessage());
            return false;
        }
    }

    // ===================== READ =====================

    /**
     * Obtiene todos los usuarios activos (no eliminados).
     * @return lista de usuarios; vacía si no hay registros o si ocurre un error
     */
    @Override
    public List<Usuario> listar() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLA
                + " WHERE deleted_at IS NULL"
                + " ORDER BY idUser";

        try (PreparedStatement ps = getConexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(crearUsuarioDesdeFila(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar: " + e.getMessage());
        }
        return lista;
    }

    // ===================== UPDATE =====================

    /**
     * Actualiza los datos de un usuario existente y registra la fecha en updated_at.
     * @param u usuario con los datos modificados (debe incluir su idUser)
     * @return true si se actualizó correctamente
     */
    @Override
    public boolean actualizar(Usuario u) {
        String sql = "UPDATE " + TABLA
                + " SET UserName = ?, Nombre = ?, Apellido = ?, Telefono = ?,"
                + " Email = ?, Password = ?, updated_at = NOW()"
                + " WHERE idUser = ?";

        try (PreparedStatement ps = getConexion().prepareStatement(sql)) {
            ps.setString(1, u.getUserName());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getApellido());
            ps.setString(4, u.getTelefono());
            ps.setString(5, u.getEmail());
            ps.setString(6, u.getPassword());
            ps.setInt(7, u.getIdUser());         // parámetro del WHERE
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar: " + e.getMessage());
            return false;
        }
    }

    // ===================== DELETE =====================

    /**
     * Elimina un usuario mediante BORRADO LÓGICO:
     * no borra la fila, registra la fecha actual en deleted_at.
     * @param id idUser del usuario a eliminar
     * @return true si se marcó como eliminado
     */
    @Override
    public boolean eliminar(int id) {
        String sql = "UPDATE " + TABLA
                + " SET deleted_at = NOW()"
                + " WHERE idUser = ?";

        try (PreparedStatement ps = getConexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar: " + e.getMessage());
            return false;
        }
    }

    // ===================== MÉTODOS PROPIOS DE USUARIO =====================

    /**
     * Valida las credenciales de inicio de sesión.
     * Un usuario eliminado (deleted_at con fecha) no puede iniciar sesión.
     * @return el Usuario si las credenciales son correctas, o null si no
     */
    public Usuario login(String userName, String password) {
        String sql = "SELECT * FROM " + TABLA
                + " WHERE UserName = ? AND Password = ?"
                + " AND deleted_at IS NULL";

        try (PreparedStatement ps = getConexion().prepareStatement(sql)) {
            ps.setString(1, userName);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearUsuarioDesdeFila(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error en login: " + e.getMessage());
        }
        return null;
    }

    /**
     * Verifica si un nombre de usuario ya está registrado.
     * Se usa en el registro para evitar nombres de usuario repetidos.
     * @return true si el UserName ya existe
     */
    public boolean existeUsuario(String userName) {
        String sql = "SELECT idUser FROM " + TABLA + " WHERE UserName = ?";

        try (PreparedStatement ps = getConexion().prepareStatement(sql)) {
            ps.setString(1, userName);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Error verificando usuario: " + e.getMessage());
            return false;
        }
    }

    /**
     * Convierte la fila actual del ResultSet en un objeto Usuario.
     * Se reutiliza en listar() y login() para no repetir código.
     */
    private Usuario crearUsuarioDesdeFila(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("idUser"),
                rs.getString("UserName"),
                rs.getString("Nombre"),
                rs.getString("Apellido"),
                rs.getString("Telefono"),
                rs.getString("Email"),
                rs.getString("Password"));
    }
}