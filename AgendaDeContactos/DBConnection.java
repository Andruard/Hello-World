package agendaDeContactos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = 
        "jdbc:mysql://localhost:3306/agendadecontacto?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";     // cambia si es otro usuario
    private static final String PASS = "";     // tu contraseña de MySQL

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}