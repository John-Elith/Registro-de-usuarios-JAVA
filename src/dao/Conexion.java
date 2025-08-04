package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.InputStream;
import java.io.FileInputStream;
import java.io.IOException;

public class Conexion {
    private static final String PROPERTIES_FILE = "config.properties";

    public static Connection getConnection() {
        Properties props = new Properties();

        try (InputStream input = new FileInputStream(PROPERTIES_FILE)) {
            props.load(input);

            String url = props.getProperty("db.url");
            String usuario = props.getProperty("db.username");
            String contraseña = props.getProperty("db.password");

            return DriverManager.getConnection(url, usuario, contraseña);

        } catch (IOException e) {
            System.err.println("❌ No se pudo leer el archivo de configuración: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("❌ Error al conectar a la base de datos: " + e.getMessage());
        }

        return null;
    }
}
