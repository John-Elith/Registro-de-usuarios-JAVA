import view.FormularioRegistro;

import java.sql.Connection;
import java.sql.DriverManager;


public class Main {
    public static void main(String[] args) {

        try {
            String url = "jdbc:mysql://localhost:3306/crud_java";
            String user = "root";
            String password = "";


            Connection conexion = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/crud_java", "root", "");

            // Mostrando la ventana formulario
            new FormularioRegistro(conexion);


        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}