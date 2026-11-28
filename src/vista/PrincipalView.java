package vista;

import dao.UsuarioDAO;
import modelo.Usuario;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla principal: muestra los usuarios registrados y permite
 * crear, actualizar y eliminar usuarios, además de cerrar sesión.
 *
 * PILAR POO: HERENCIA
 *   - Dónde: "extends VentanaBase".
 *
 * PILAR POO: POLIMORFISMO
 *   - Dónde: inicializarComponentes() con @Override; isCellEditable() sobrescrito
 *     en el modelo de la tabla; uso de mostrarInfo() del Usuario.
 *
 * PILAR POO: ENCAPSULAMIENTO
 *   - Dónde: componentes, lista y DAO son private.
 */
public class PrincipalView extends VentanaBase {

    private static final long serialVersionUID = 1L;

    // Encabezados de la tabla
    private static final String[] COLUMNAS = {
            "Nombre", "Apellido", "Teléfono", "Correo electrónico", "Usuario"
    };

    // PATRÓN DAO: acceso a datos sin SQL en la vista
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    // Usuario que inició sesión
    private final Usuario usuarioActual;

    // Tabla y su modelo de datos
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    // Usuarios mostrados en la tabla (misma posición que cada fila)
    private List<Usuario> usuarios = new ArrayList<>();

    public PrincipalView(Usuario usuarioActual) {
        super("Usuarios registrados", 900, 560);
        this.usuarioActual = usuarioActual;
        inicializarComponentes();
        cargarTabla();
    }

    @Override
    protected void inicializarComponentes() {
        // Título
        JLabel lblTitulo = crearTitulo("USUARIOS REGISTRADOS");
        lblTitulo.setBounds(0, 20, 900, 40);
        add(lblTitulo);

        // Usuario en sesión (POLIMORFISMO: mostrarInfo() implementado en Usuario)
        JLabel lblSesion = crearEtiqueta("Sesión iniciada: " + usuarioActual.mostrarInfo());
        lblSesion.setBounds(30, 65, 600, 20);
        add(lblSesion);

        // Modelo de la tabla: las celdas no se editan directamente
        modeloTabla = new DefaultTableModel(COLUMNAS, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);
        tabla.setFont(FUENTE_NORMAL);
        tabla.setRowHeight(28);
        tabla.getTableHeader().setFont(FUENTE_BOTON);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // JScrollPane: agrega barra de desplazamiento y muestra los encabezados
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBounds(30, 95, 840, 340);
        add(scroll);

        // Botones
        JButton btnNuevo = crearBoton("Nuevo", COLOR_PRIMARIO);
        btnNuevo.setBounds(30, 455, 150, 40);
        add(btnNuevo);

        JButton btnActualizar = crearBoton("Actualizar", COLOR_PRIMARIO);
        btnActualizar.setBounds(190, 455, 150, 40);
        add(btnActualizar);

        JButton btnEliminar = crearBoton("Eliminar", COLOR_PELIGRO);
        btnEliminar.setBounds(350, 455, 150, 40);
        add(btnEliminar);

        JButton btnCerrarSesion = crearBoton("Cerrar sesión", new Color(100, 116, 139));
        btnCerrarSesion.setBounds(720, 455, 150, 40);
        add(btnCerrarSesion);

        // Eventos
        btnNuevo.addActionListener(e -> nuevoUsuario());
        btnActualizar.addActionListener(e -> actualizarUsuario());
        btnEliminar.addActionListener(e -> eliminarUsuario());
        btnCerrarSesion.addActionListener(e -> cerrarSesion());
    }

    /**
     * Vuelve a consultar la base de datos y llena la tabla.
     * Se llama al abrir la ventana y después de cada cambio,
     * para que los cambios se muestren automáticamente.
     */
    private void cargarTabla() {
        modeloTabla.setRowCount(0);           // borra las filas actuales
        usuarios = usuarioDAO.listar();       // trae los usuarios activos

        for (Usuario u : usuarios) {
            modeloTabla.addRow(new Object[]{
                    u.getNombre(),
                    u.getApellido(),
                    u.getTelefono(),
                    u.getEmail(),
                    u.getUserName()
            });
        }
    }

    /**
     * Devuelve el usuario de la fila seleccionada.
     * @return el Usuario seleccionado, o null si no hay ninguna fila seleccionada
     */
    private Usuario obtenerSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            mostrarError("Seleccione un usuario de la tabla.");
            return null;
        }
        return usuarios.get(fila);
    }

    /** Abre el formulario vacío; al guardar se recarga la tabla. */
    private void nuevoUsuario() {
        new FormularioUsuarioView(null, () -> cargarTabla()).setVisible(true);
    }

    /** Abre el formulario con los datos del usuario seleccionado. */
    private void actualizarUsuario() {
        Usuario seleccionado = obtenerSeleccionado();
        if (seleccionado == null) {
            return;
        }
        new FormularioUsuarioView(seleccionado, () -> cargarTabla()).setVisible(true);
    }

    /** Pide confirmación y elimina (borrado lógico) el usuario seleccionado. */
    private void eliminarUsuario() {
        Usuario seleccionado = obtenerSeleccionado();
        if (seleccionado == null) {
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Seguro que desea eliminar a " + seleccionado.mostrarInfo() + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        if (!usuarioDAO.eliminar(seleccionado.getIdUser())) {
            mostrarError("No se pudo eliminar. Verifique la conexión con la base de datos.");
            return;
        }

        // Si el usuario se eliminó a sí mismo, se cierra su sesión
        if (seleccionado.getIdUser() == usuarioActual.getIdUser()) {
            mostrarMensaje("Eliminó su propio usuario. La sesión se cerrará.");
            cerrarSesion();
            return;
        }

        mostrarMensaje("Usuario eliminado correctamente.");
        cargarTabla();
    }

    /** Cierra esta ventana y vuelve a mostrar el login. */
    private void cerrarSesion() {
        dispose();
        new LoginView().setVisible(true);
    }
}
