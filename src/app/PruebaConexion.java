package app;

import  conexion.ConexionBD;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Clase de PRUEBA: verifica que podemos conectarnos a MySQL
 * y que el patrón Singleton funciona.
 */

public class PruebaConexion {

    public static void main(String[] arg){
       try{
         // 1) Pedimos la instancia DOS veces
        ConexionBD a = ConexionBD.getInstancia();
        ConexionBD b = ConexionBD.getInstancia();

        System.out.println("Conectado a MySQL correctamente.");
        System.out.println("¿Es la misma instancia? " + (a == b));

         // 2) Hacemos una consulta sencilla al servidor
        Connection con = a.getConexion();
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT VERSION() AS version");

        if (rs.next()) {
                System.out.println("Versión de MySQL: " + rs.getString("version"));
            }

            // 3) Cerramos lo que abrimos para la consulta
            rs.close();
            st.close();

        } catch (SQLException e) {
            System.out.println("No se pudo conectar: " + e.getMessage());
        }
    }
}
