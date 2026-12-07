package finditunsa.repositorios;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    // AQUÍ ESTÁN LAS VARIABLES DE ENTORNO
    private static final String URL = "jdbc:postgresql://aws-2-us-east-1.pooler.supabase.com:6543/postgres?prepareThreshold=0";
    private static final String USER = "postgres.ajequbkedaqbeblwrtrr";
    private static final String PASSWORD = "QJ6A3SobAHr7wBIU";

    public static Connection getConexion() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Error: Falta el driver de PostgreSQL.");
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
