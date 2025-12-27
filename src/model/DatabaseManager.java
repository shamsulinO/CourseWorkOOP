package model;

import java.sql.*;

public class DatabaseManager {

    private static final String URL = "jdbc:mysql://localhost:3306/visa_support";
    private static final String USER = "root";
    private static final String PASS = "";

    private static Connection getCon() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static String findApplicantsFX(String name, String visa) {
        StringBuilder sb = new StringBuilder();
        String header;
    
        if (name.isEmpty() && visa.isEmpty()) {
            header = "Все заявители с визовыми заявками:\n";
        } else if (!name.isEmpty() && visa.isEmpty()) {
            header = "Заявители с именем '" + name + "':\n";
        } else if (!name.isEmpty() && !visa.isEmpty()) {
            header = "Заявители с именем '" + name + "' и типом визы '" + visa + "':\n";
        } else {
            header = "Результаты поиска:\n";
        }
    
        sb.append(header).append("------------------------------------------------------------\n");
    
        String sql =
                "SELECT a.first_name, a.last_name, a.email, a.phone, v.visa_type, v.duration " +
                "FROM applicant a JOIN visa_application v ON a.applicant_id=v.applicant_id WHERE 1=1";
    
        if (!name.isEmpty()) sql += " AND CONCAT(a.first_name,' ',a.last_name)=?";
        if (!visa.isEmpty()) sql += " AND v.visa_type=?";
    
        try (Connection c = getCon();
             PreparedStatement ps = c.prepareStatement(sql)) {
            
            int idx = 1;
            if (!name.isEmpty()) ps.setString(idx++, name);
            if (!visa.isEmpty()) ps.setString(idx, visa);
            
            ResultSet rs = ps.executeQuery();
            
            boolean hasResults = false;

            while (rs.next()) {
                hasResults = true;
            
                String visaType = rs.getString("visa_type");
                int duration = rs.getInt("duration");
            
                sb.append(String.format("%s %s | Email: %s | Телефон: %s\n",
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("email"),
                    rs.getString("phone")));

                sb.append(String.format("  Виза: %s | Длительность: %d дней",
                    rs.getString("visa_type"),
                    rs.getInt("duration")));
            

                double efficiency = AnalyticsService.calculateEfficiency(visaType, duration);
                sb.append(" | Эффективность: ").append(String.format("%.2f", efficiency));
                sb.append("\n------------------------------------------------------------\n");
            }
        
            if (!hasResults) sb.append("Нет заявителей с визовыми заявками\n");

            if (!name.isEmpty()) {
                sb.append("\nАнализ эффективности заявителя:\n");
                sb.append(AnalyticsService.analyzeApplicantEfficiency(getCon(), name)).append("\n");
            }   
        
            if (name.isEmpty()) {
                sb.append("\nЗаявители без визовых заявок:\n");
                String sqlNoVisa = "SELECT first_name, last_name, email, phone FROM applicant " +
                        "WHERE applicant_id NOT IN (SELECT applicant_id FROM visa_application)";
                Statement st = c.createStatement();
                ResultSet rsNoVisa = st.executeQuery(sqlNoVisa);
            
                while (rsNoVisa.next()) {
                    sb.append("  - ").append(rsNoVisa.getString("first_name")).append(" ")
                      .append(rsNoVisa.getString("last_name")).append(" | ")
                      .append("Email: ").append(rsNoVisa.getString("email")).append(" | ")
                      .append("Телефон: ").append(rsNoVisa.getString("phone")).append("\n");
                }
            }
        
        } catch (Exception e) {
            return e.getMessage();
        }
    
        return sb.toString();
    }



    public static String addApplicantFX(Applicant a) {
        String sql = "INSERT INTO applicant(first_name,last_name,passport_number,nationality,email,phone) VALUES(?,?,?,?,?,?)";
        try (Connection c = getCon();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, a.getFirstName());
            ps.setString(2, a.getLastName());
            ps.setString(3, a.getPassportNumber());
            ps.setString(4, a.getNationality());
            ps.setString(5, a.getContactEmail());
            ps.setString(6, a.getContactPhone());

            ps.executeUpdate();
            return "Заявитель добавлен";

        } catch (Exception e) {
            return e.getMessage();
        }
    }

    public static String addVisaFX(String fullName, String type, String duration) {
        if (fullName.isEmpty() || type.isEmpty())
            return "Ошибка: данные не заполнены";

        String[] n = fullName.split(" ");
        if (n.length < 2) return "Введите имя и фамилию";

        try (Connection c = getCon()) {

            PreparedStatement ps = c.prepareStatement(
                    "SELECT applicant_id FROM applicant WHERE first_name=? AND last_name=?");
            ps.setString(1, n[0]);
            ps.setString(2, n[1]);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) return "Заявитель не найден";

            int id = rs.getInt(1);

            PreparedStatement ins = c.prepareStatement(
                    "INSERT INTO visa_application(applicant_id, visa_type, submission_date, duration) VALUES(?,?,CURDATE(),?)");
            ins.setInt(1, id);
            ins.setString(2, type);
            ins.setInt(3, Integer.parseInt(duration));
            ins.executeUpdate();

            return "Заявка создана";

        } catch (Exception e) {
            return e.getMessage();
        }
    }

    public static String editApplicantFX(String fullName, String email, String phone, String pass) {
        String[] n = fullName.trim().split(" ");
        if (n.length < 2) return "Введите имя и фамилию";
    
        StringBuilder sql = new StringBuilder("UPDATE applicant SET ");
        boolean firstField = true;
    
        if (email != null) {
            sql.append("email = ?");
            firstField = false;
        }
        if (phone != null) {
            if (!firstField) sql.append(", ");
            sql.append("phone = ?");
        }
        if (pass != null) {
            if (!firstField) sql.append(", ");
            sql.append("passport_number = ?");
        }
        sql.append(" WHERE first_name = ? AND last_name = ?");
    
        try (Connection c = getCon();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            
            int paramIndex = 1;
            if (email != null) {
                ps.setString(paramIndex++, email);
            }
            if (phone != null) {
                ps.setString(paramIndex++, phone);
            }
            if (pass != null) {
                ps.setString(paramIndex++, pass);
            }
        
            ps.setString(paramIndex++, n[0]);
            ps.setString(paramIndex, n[1]);
        
            int r = ps.executeUpdate();
            return r > 0 ? "Данные обновлены" : "Заявитель не найден";
        
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    public static String deleteVisaFX(String fullName, String visa) {
        String[] n = fullName.split(" ");
        if (n.length < 2) return "Введите имя и фамилию";

        try (Connection c = getCon();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE v FROM visa_application v JOIN applicant a ON a.applicant_id=v.applicant_id " +
                             "WHERE a.first_name=? AND a.last_name=? AND v.visa_type=?")) {

            ps.setString(1, n[0]);
            ps.setString(2, n[1]);
            ps.setString(3, visa);

            return ps.executeUpdate() > 0 ? "Удалено" : "Ничего не найдено";

        } catch (Exception e) {
            return e.getMessage();
        }
    }
}
