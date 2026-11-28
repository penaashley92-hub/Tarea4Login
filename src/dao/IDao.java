package dao;

import java.util.List;

/**
 * Interfaz genérica con las operaciones CRUD.
 * CRUD = Create (crear), Read (leer), Update (actualizar), Delete (eliminar).
 *
 * PATRÓN DE DISEÑO: DAO (Data Access Object)
 * Separa el código de la base de datos del código de las ventanas.
 *
 * PILAR POO: ABSTRACCIÓN
 * Solo define QUÉ operaciones existen, no CÓMO se hacen.
 * Cada clase que la implemente decide el "cómo".
 *
 * <T> = cualquier tipo. Hoy: IDao<Usuario>. En el Proyecto Final: IDao<Producto>.
 */
public interface IDao<T> {

    // CREATE: guarda un objeto nuevo. Devuelve true si se guardó.
    boolean insertar(T obj);

    // READ: devuelve todos los registros (que no estén eliminados).
    List<T> listar();

    // UPDATE: guarda los cambios de un objeto existente.
    boolean actualizar(T obj);

    // DELETE: elimina el registro con ese id (borrado lógico: deleted_at).
    boolean eliminar(int id);
}
