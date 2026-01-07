package Database;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class Login extends JFrame {

    private JTextField userField;
    private JPasswordField passField;
    private JButton loginButton;

    public Login() {
        setTitle("Hastane Otomasyonu");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel userLabel = new JLabel("Kullanıcı Adı:");
        userLabel.setBounds(50, 40, 100, 30);
        add(userLabel);

        userField = new JTextField();
        userField.setBounds(150, 40, 150, 30);
        add(userField);

        JLabel passLabel = new JLabel("Şifre:");
        passLabel.setBounds(50, 90, 100, 30);
        add(passLabel);

        passField = new JPasswordField();
        passField.setBounds(150, 90, 150, 30);
        add(passField);

        loginButton = new JButton("Giriş Yap");
        loginButton.setBounds(150, 140, 100, 30);
        add(loginButton);

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loginFunc();
            }
        });
    }

    private void loginFunc() {
        String username = userField.getText();
        String password = new String(passField.getPassword());
        
        DbHelper db = new DbHelper();
        Connection connect = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connect = db.getConnection();
            String sql = "SELECT * FROM doctors WHERE username = ? AND password = ?";
            statement = connect.prepareStatement(sql);
            statement.setString(1, username);
            statement.setString(2, password);
            
            resultSet = statement.executeQuery();

            if (resultSet.next()) {
                // Mesajı göster
                JOptionPane.showMessageDialog(null, "Hoşgeldiniz " + resultSet.getString("full_name"));
                
                // Login ekranını kapat
                dispose(); 
                
                // Doktor Ana Ekranını aç
                DoctorScreen anaEkran = new DoctorScreen();
                anaEkran.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(null, "Hatalı Giriş!", "Hata", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException exception) {
            db.showErrorMessage(exception);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }
}