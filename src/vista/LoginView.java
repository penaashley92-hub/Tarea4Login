package vista;

import dao.UsuarioDAO;
import modelo.Usuario;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Color;

/**
 * Pantalla de inicio de sesión.
 *
 * PILAR POO: HERENCIA
 *   - Dónde: "extends VentanaBase" (hereda estilo, colores y métodos de mensajes).
 *
 * PILAR POO: POLIMORFISMO
 *   - Dónde: inicializarComponentes() con @Override.
 *
 * PILAR POO: ENCAPSULAMIENTO
 *   - Dónde: los componentes y el DAO son private.
 */
public class LoginView extends VentanaBase {

    private static final long serialVersionUID = 1L;

    // Componentes de la ventana
    private JTextField txtUsuario;
    private JPasswordField txtPassword;   // oculta lo que se escribe
    private JButton btnEntrar;
    private JButton btnRegistrarse;

    // Acceso a datos (PATRÓN DAO: la vista no escribe SQL)
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public LoginView() {
        super("Inicio de sesión", 420, 440);   // título, ancho, alto
        inicializarComponentes();
    }

    @Override
    protected void inicializarComponentes() {
        // Título
        JLabel lblTitulo = crearTitulo("LOGIN");
        lblTitulo.setBounds(0, 30, 420, 40);
        add(lblTitulo);

        // Usuario
        JLabel lblUsuario = crearEtiqueta("Nombre de Usuario");
        lblUsuario.setBounds(60, 100, 300, 20);
        add(lblUsuario);

        txtUsuario = new JTextField();
        txtUsuario.setFont(FUENTE_NORMAL);
        txtUsuario.setBounds(60, 125, 300, 35);
        add(txtUsuario);

        // Contraseña
        JLabel lblPassword = crearEtiqueta("Contraseña");
        lblPassword.setBounds(60, 175, 300, 20);
        add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setFont(FUENTE_NORMAL);
        txtPassword.setBounds(60, 200, 300, 35);
        add(txtPassword);

        // Botones
        btnEntrar = crearBoton("Entrar", COLOR_PRIMARIO);
        btnEntrar.setBounds(60, 260, 300, 40);
        add(btnEntrar);

        btnRegistrarse = crearBoton("Registrarse", new Color(100, 116, 139));
        btnRegistrarse.setBounds(60, 312, 300, 40);
        add(btnRegistrarse);

        // Eventos: qué pasa al hacer clic
        btnEntrar.addActionListener(e -> iniciarSesion());
        btnRegistrarse.addActionListener(e -> abrirRegistro());

        // La tecla Enter equivale a pulsar "Entrar"
        getRootPane().setDefaultButton(btnEntrar);
    }

    /** Valida los campos y verifica las credenciales en la base de datos. */
    private void iniciarSesion() {
        String usuario = txtUsuario.getText().trim();
        String password = new String(txtPassword.getPassword());

        // Requisito: si falta algún campo, mostrar este mensaje
        if (usuario.isEmpty() || password.isEmpty()) {
            mostrarError("Debe ingresar su usuario y contraseña, "
                    + "si no está registrado debe registrarse.");
            return;
        }

        Usuario encontrado = usuarioDAO.login(usuario, password);

        if (encontrado == null) {
            mostrarError("Usuario o contraseña incorrectos.");
            return;
        }

        // Requisito: al iniciar sesión se cierra el login y se abre la ventana principal
        dispose();
        new PrincipalView(encontrado).setVisible(true);
    }

     /** Abre el formulario en modo registro (sin usuario a editar ni acción posterior). */
    private void abrirRegistro() {
        new FormularioUsuarioView(null, null).setVisible(true);
    }
}