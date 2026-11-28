package vista;

import dao.UsuarioDAO;
import modelo.Usuario;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Color;

/**
 * Formulario de usuario. Se usa para REGISTRAR un usuario nuevo
 * o para ACTUALIZAR uno existente.
 *   - Si recibe un Usuario null  -> modo registro (campos vacíos, insertar).
 *   - Si recibe un Usuario       -> modo edición (campos llenos, actualizar).
 *
 * PILAR POO: HERENCIA
 *   - Dónde: "extends VentanaBase".
 *
 * PILAR POO: POLIMORFISMO
 *   - Dónde: inicializarComponentes() con @Override, y agregarCampo(),
 *     que acepta un JTextField o un JPasswordField (JPasswordField hereda de JTextField).
 *
 * PILAR POO: ENCAPSULAMIENTO
 *   - Dónde: componentes, DAO y métodos auxiliares son private.
 */
public class FormularioUsuarioView extends VentanaBase {

    private static final long serialVersionUID = 1L;

    // Campos del formulario
    private JTextField txtUserName;
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtTelefono;
    private JTextField txtEmail;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmar;

    // PATRÓN DAO: acceso a datos sin SQL en la vista
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    // Usuario a editar (null = registrar uno nuevo)
    private final Usuario usuarioEditar;

    // Acción a ejecutar después de guardar (por ejemplo, refrescar la tabla). Puede ser null.
    private final Runnable alGuardar;

    /**
     * @param usuarioEditar usuario a actualizar, o null para registrar uno nuevo
     * @param alGuardar     acción a ejecutar después de guardar, o null
     */
    public FormularioUsuarioView(Usuario usuarioEditar, Runnable alGuardar) {
        super(usuarioEditar == null ? "Registro de usuario" : "Actualizar usuario", 440, 610);
        this.usuarioEditar = usuarioEditar;
        this.alGuardar = alGuardar;

        // Cerrar este formulario NO debe cerrar toda la aplicación
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        inicializarComponentes();

        if (usuarioEditar != null) {
            cargarDatos();
        }
    }

    @Override
    protected void inicializarComponentes() {
        JLabel lblTitulo = crearTitulo(usuarioEditar == null ? "REGISTRO" : "ACTUALIZAR");
        lblTitulo.setBounds(0, 20, 440, 40);
        add(lblTitulo);

        txtUserName = new JTextField();
        txtNombre = new JTextField();
        txtApellido = new JTextField();
        txtTelefono = new JTextField();
        txtEmail = new JTextField();
        txtPassword = new JPasswordField();
        txtConfirmar = new JPasswordField();

        agregarCampo("Nombre de Usuario", txtUserName, 75);
        agregarCampo("Nombre", txtNombre, 133);
        agregarCampo("Apellido", txtApellido, 191);
        agregarCampo("Teléfono", txtTelefono, 249);
        agregarCampo("Correo electrónico", txtEmail, 307);
        agregarCampo("Contraseña", txtPassword, 365);
        agregarCampo("Confirmar contraseña", txtConfirmar, 423);

        JButton btnGuardar = crearBoton("Guardar", COLOR_PRIMARIO);
        btnGuardar.setBounds(60, 500, 155, 40);
        add(btnGuardar);

        JButton btnCancelar = crearBoton("Cancelar", new Color(100, 116, 139));
        btnCancelar.setBounds(225, 500, 155, 40);
        add(btnCancelar);

        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());

        getRootPane().setDefaultButton(btnGuardar);
    }

    /**
     * Agrega una etiqueta y su campo en la posición vertical indicada.
     * POLIMORFISMO: recibe JTextField, por lo que también acepta JPasswordField.
     */
    private void agregarCampo(String texto, JTextField campo, int y) {
        JLabel etiqueta = crearEtiqueta(texto);
        etiqueta.setBounds(60, y, 320, 20);
        add(etiqueta);

        campo.setFont(FUENTE_NORMAL);
        campo.setBounds(60, y + 22, 320, 32);
        add(campo);
    }

    /** En modo edición, llena los campos con los datos del usuario. */
    private void cargarDatos() {
        txtUserName.setText(usuarioEditar.getUserName());
        txtNombre.setText(usuarioEditar.getNombre());
        txtApellido.setText(usuarioEditar.getApellido());
        txtTelefono.setText(usuarioEditar.getTelefono());
        txtEmail.setText(usuarioEditar.getEmail());
        txtPassword.setText(usuarioEditar.getPassword());
        txtConfirmar.setText(usuarioEditar.getPassword());
    }

    /** Valida el formulario y guarda (inserta o actualiza) el usuario. */
    private void guardar() {
        String userName = txtUserName.getText().trim();
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());
        String confirmar = new String(txtConfirmar.getPassword());

        // 1) Requisito: todos los campos son obligatorios; se indica el que falta
        if (faltaCampo(userName, "Nombre de Usuario", txtUserName)
                || faltaCampo(nombre, "Nombre", txtNombre)
                || faltaCampo(apellido, "Apellido", txtApellido)
                || faltaCampo(telefono, "Teléfono", txtTelefono)
                || faltaCampo(email, "Correo electrónico", txtEmail)
                || faltaCampo(password, "Contraseña", txtPassword)
                || faltaCampo(confirmar, "Confirmar contraseña", txtConfirmar)) {
            return;
        }

        // 2) Requisito: la contraseña y su confirmación deben coincidir
        if (!password.equals(confirmar)) {
            mostrarError("La contraseña y la confirmación no coinciden.");
            txtConfirmar.requestFocus();
            return;
        }

        // 3) El nombre de usuario no puede repetirse
        boolean userNameCambio = usuarioEditar == null
                || !userName.equals(usuarioEditar.getUserName());
        if (userNameCambio && usuarioDAO.existeUsuario(userName)) {
            mostrarError("El nombre de usuario \"" + userName + "\" ya está en uso.");
            txtUserName.requestFocus();
            return;
        }

        // 4) Guardar en la base de datos
        boolean exito;
        if (usuarioEditar == null) {
            Usuario nuevo = new Usuario(0, userName, nombre, apellido, telefono, email, password);
            exito = usuarioDAO.insertar(nuevo);
        } else {
            usuarioEditar.setUserName(userName);
            usuarioEditar.setNombre(nombre);
            usuarioEditar.setApellido(apellido);
            usuarioEditar.setTelefono(telefono);
            usuarioEditar.setEmail(email);
            usuarioEditar.setPassword(password);
            exito = usuarioDAO.actualizar(usuarioEditar);
        }

        if (!exito) {
            mostrarError("No se pudo guardar. Verifique la conexión con la base de datos.");
            return;
        }

        mostrarMensaje(usuarioEditar == null
                ? "Usuario registrado correctamente."
                : "Usuario actualizado correctamente.");

        // 5) Avisar a la ventana que abrió el formulario (refrescar tabla) y cerrar
        if (alGuardar != null) {
            alGuardar.run();
        }
        dispose();
    }

    /**
     * Si el valor está vacío, muestra qué campo falta y pone el cursor en él.
     * @return true si el campo está vacío
     */
    private boolean faltaCampo(String valor, String nombreCampo, JTextField campo) {
        if (valor.isEmpty()) {
            mostrarError("Falta el campo: " + nombreCampo);
            campo.requestFocus();
            return true;
        }
        return false;
    }
}