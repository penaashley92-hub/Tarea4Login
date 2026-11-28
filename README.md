# Tarea 4 – Login de Usuarios

**Estudiante:** Ashley Peña Perez
**Matrícula:** 2026/0148
**Asignatura:** Programación Orientada a Objetos

Aplicación de escritorio en Java (Swing) con inicio de sesión y registro de usuarios. Al iniciar sesión muestra el listado de todos los usuarios registrados, desde donde se pueden crear, actualizar y eliminar usuarios. Los datos se guardan en MySQL.

## Video de demostración

https://youtu.be/NZuCqLiESIU

## Tecnologías

- Java 21
- Swing / AWT (interfaz gráfica)
- MySQL 26.10
- MySQL Connector/J (JDBC), incluido en la carpeta `lib`

## Cómo ejecutarlo

1. Tener MySQL funcionando en `localhost:3306` con el usuario `root`.
2. Revisar los datos de conexión en `src/conexion/ConexionBD.java` (`USUARIO_LOCAL` y `CLAVE_LOCAL`).
3. Abrir el proyecto en VS Code o Eclipse, agregar `lib/mysql-connector-j-26.10.0.jar` al classpath y ejecutar `src/app/Main.java`.

La base de datos `almacenitlafinal` y la tabla `usuarios` se crean automáticamente la primera vez que se ejecuta el programa.

## Funcionalidades

1. **Inicio de sesión** con usuario y contraseña; la contraseña se oculta al escribirla.
2. Si se intenta entrar con algún campo vacío, muestra: *"Debe ingresar su usuario y contraseña, si no está registrado debe registrarse"*.
3. **Registro** con nombre de usuario, nombre, apellido, teléfono, correo electrónico, contraseña y confirmación.
4. Todos los campos del registro son obligatorios; si falta uno, se indica cuál.
5. Si la contraseña y su confirmación no coinciden, muestra un mensaje de error.
6. Al iniciar sesión se cierra el login y se abre la **pantalla principal** con el listado de usuarios (nombre, apellido, teléfono, correo y usuario).
7. **Actualizar** y **eliminar** usuarios; los cambios se reflejan automáticamente en la tabla.
8. **Cerrar sesión** vuelve a mostrar la pantalla de login.

## Estructura del proyecto

```
src/
├── app/        Main.java (punto de entrada), PruebaConexion.java
├── conexion/   ConexionBD.java (conexión a MySQL)
├── dao/        IDao.java (interfaz CRUD), UsuarioDAO.java (consultas SQL)
├── modelo/     Persona.java, Usuario.java
└── vista/      VentanaBase.java, LoginView.java, FormularioUsuarioView.java, PrincipalView.java
```

## Programación Orientada a Objetos

| Pilar | Dónde se aplica |
|---|---|
| **Abstracción** | `Persona` y `VentanaBase` son clases `abstract`; `IDao` define qué operaciones CRUD existen sin decir cómo se hacen. |
| **Encapsulamiento** | Atributos `private` con getters y setters en `Persona` y `Usuario`; datos de conexión `private` en `ConexionBD`; componentes y DAO `private` en las ventanas. |
| **Herencia** | `Usuario extends Persona`; `VentanaBase extends JFrame`; `LoginView`, `FormularioUsuarioView` y `PrincipalView` heredan de `VentanaBase`. |
| **Polimorfismo** | Cada ventana implementa a su manera `inicializarComponentes()` (`@Override`); `UsuarioDAO` implementa `IDao<Usuario>`; `Usuario` sobrescribe `mostrarInfo()` y `toString()`. |

## Patrones de diseño

- **Singleton** – `ConexionBD`: constructor `private`, atributo estático `instancia` y método `getInstancia()`, para que toda la aplicación use una sola conexión.
- **DAO (Data Access Object)** – `IDao` y `UsuarioDAO`: separan el acceso a la base de datos del código de las ventanas.
