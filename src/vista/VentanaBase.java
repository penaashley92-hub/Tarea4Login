package vista;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

/**
 * Ventana base de la aplicación. Define el estilo común de todas las pantallas.
 *
 * PILAR POO: ABSTRACCIÓN
 *   - Dónde: clase abstract y el método abstracto inicializarComponentes().
 *   - No se crean objetos VentanaBase; solo sirve de molde para las ventanas.
 *
 * PILAR POO: HERENCIA
 *   - Dónde: "extends JFrame" (hereda el comportamiento de una ventana de Swing).
 *   - Las ventanas de la app heredan de esta clase sus colores, fuentes y métodos.
 *
 * PILAR POO: POLIMORFISMO
 *   - Dónde: inicializarComponentes(); cada ventana lo implementa con @Override.
 *
 * PILAR POO: ENCAPSULAMIENTO
 *   - Dónde: constantes y métodos protected, visibles solo para las ventanas hijas.
 */
public abstract class VentanaBase extends JFrame {
     // Versión de la clase (requerido por JFrame, que es serializable)
    private static final long serialVersionUID = 1L;

    // Paleta de colores de la aplicación
    protected static final Color COLOR_FONDO = new Color(245, 247, 250);
    protected static final Color COLOR_PRIMARIO = new Color(37, 99, 235);
    protected static final Color COLOR_PELIGRO = new Color(220, 38, 38);
    protected static final Color COLOR_TEXTO = new Color(31, 41, 55);

    // Fuentes de la aplicación
    protected static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 26);
    protected static final Font FUENTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    protected static final Font FUENTE_BOTON = new Font("Segoe UI", Font.BOLD, 14);

    /**
     * Configura las propiedades comunes de toda ventana.
     * @param titulo texto de la barra superior
     * @param ancho  ancho en píxeles
     * @param alto   alto en píxeles
     */
    public VentanaBase(String titulo, int ancho, int alto) {
        super(titulo);                                  // constructor de JFrame
        setSize(ancho, alto);
        setLocationRelativeTo(null);                    // centrada en la pantalla
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // la X cierra el programa
        setLayout(null);                                // posiciones manuales
        getContentPane().setBackground(COLOR_FONDO);
    }

    /**
     * Cada ventana crea y acomoda aquí sus propios componentes.
     * POLIMORFISMO: cada clase hija da su propia implementación.
     */
    protected abstract void inicializarComponentes();

    // ===================== MÉTODOS DE ESTILO REUTILIZABLES =====================

    /** Crea un título grande y centrado. */
    protected JLabel crearTitulo(String texto) {
        JLabel titulo = new JLabel(texto, SwingConstants.CENTER);
        titulo.setFont(FUENTE_TITULO);
        titulo.setForeground(COLOR_PRIMARIO);
        return titulo;
    }

    /** Crea una etiqueta de texto normal. */
    protected JLabel crearEtiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(FUENTE_NORMAL);
        etiqueta.setForeground(COLOR_TEXTO);
        return etiqueta;
    }

    /** Crea un botón con el estilo de la aplicación. */
    protected JButton crearBoton(String texto, Color colorFondo) {
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE_BOTON);
        boton.setBackground(colorFondo);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR)); // manito al pasar el mouse
        return boton;
    }

    // ===================== MENSAJES =====================

    /** Muestra un mensaje de error. */
    protected void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Muestra un mensaje informativo. */
    protected void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }
}
