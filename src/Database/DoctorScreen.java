package Database;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class DoctorScreen extends JFrame {
    
    private JTable table;
    private DefaultTableModel model;
    private JTextField adSoyadField, tcField, sikayetField;

    public DoctorScreen() {
        setTitle("Doktor Paneli - Hasta Yönetimi");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // --- Üst Kısım: Hasta Ekleme Alanı ---
        JLabel l1 = new JLabel("Ad Soyad:");
        l1.setBounds(20, 20, 80, 25);
        add(l1);

        adSoyadField = new JTextField();
        adSoyadField.setBounds(90, 20, 150, 25);
        add(adSoyadField);

        JLabel l2 = new JLabel("TC No:");
        l2.setBounds(260, 20, 50, 25);
        add(l2);

        tcField = new JTextField();
        tcField.setBounds(310, 20, 150, 25);
        add(tcField);

        JLabel l3 = new JLabel("Şikayet:");
        l3.setBounds(20, 60, 80, 25);
        add(l3);

        sikayetField = new JTextField();
        sikayetField.setBounds(90, 60, 370, 25);
        add(sikayetField);

        // EKLE BUTONU
        JButton ekleBtn = new JButton("Ekle");
        ekleBtn.setBounds(480, 20, 80, 65);
        add(ekleBtn);
        
        // SİL BUTONU (YENİ GELDİ)
        JButton silBtn = new JButton("Sil");
        silBtn.setBounds(570, 20, 80, 65);
        add(silBtn);

        // --- Alt Kısım: Tablo (Liste) ---
        model = new DefaultTableModel();
        Object[] colums = {"ID", "Ad Soyad", "TC No", "Şikayet", "Tarih"};
        model.setColumnIdentifiers(colums);
        
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(20, 100, 640, 340);
        add(scrollPane);

        // Program açılınca listeyi getir
        hastalariGetir();

        // Buton Aksiyonları
        ekleBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hastaEkle();
            }
        });
        
        // Silme butonu aksiyonu
        silBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hastaSil();
            }
        });
    }

    private void hastalariGetir() {
        model.setRowCount(0);
        DbHelper db = new DbHelper();
        try {
            Connection connect = db.getConnection();
            Statement st = connect.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM patients");

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("ad_soyad"),
                    rs.getString("tc_no"),
                    rs.getString("sikayet"),
                    rs.getString("tarih")
                };
                model.addRow(row);
            }
            connect.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void hastaEkle() {
        DbHelper db = new DbHelper();
        try {
            Connection connect = db.getConnection();
            String sql = "INSERT INTO patients (ad_soyad, tc_no, sikayet) VALUES (?, ?, ?)";
            PreparedStatement ps = connect.prepareStatement(sql);
            ps.setString(1, adSoyadField.getText());
            ps.setString(2, tcField.getText());
            ps.setString(3, sikayetField.getText());
            
            ps.executeUpdate();
            
            JOptionPane.showMessageDialog(null, "Hasta eklendi!");
            hastalariGetir();
            
            adSoyadField.setText("");
            tcField.setText("");
            sikayetField.setText("");
            
            connect.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    
    // YENİ EKLENEN FONKSİYON: SEÇİLİ OLANI SİLME
    private void hastaSil() {
        // Tablodan seçili satırın numarasını al (-1 ise seçili yok demektir)
        int seciliSatir = table.getSelectedRow();
        
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(null, "Lütfen silinecek hastayı tablodan seçin!");
        } else {
            // Seçili satırın 0. sütunundaki (ID) veriyi al
            int id = Integer.parseInt(model.getValueAt(seciliSatir, 0).toString());
            
            DbHelper db = new DbHelper();
            try {
                Connection connect = db.getConnection();
                // Veritabanından o ID'ye sahip satırı sil
                String sql = "DELETE FROM patients WHERE id = ?";
                PreparedStatement ps = connect.prepareStatement(sql);
                ps.setInt(1, id);
                ps.executeUpdate();
                
                JOptionPane.showMessageDialog(null, "Hasta silindi!");
                hastalariGetir(); // Listeyi güncelle
                connect.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}