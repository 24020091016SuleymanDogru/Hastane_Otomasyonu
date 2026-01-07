package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbHelper {
    private String dbUrl = "jdbc:mysql://localhost:3306/hastane_db";
    private String user = "root"; 
    private String pass = "123456"; 

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl, user, pass);
    }
    
    public void showErrorMessage(SQLException exception) {
        System.out.println("Hata: " + exception.getMessage());
        System.out.println("Hata Kodu: " + exception.getErrorCode());
    }
}
