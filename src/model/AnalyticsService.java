package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AnalyticsService {

    public static double calculateEfficiency(String visaType, int duration) {
        double weightType = 0.5;
        double weightDuration = 0.5;

        double normType;
        switch (visaType.toLowerCase()) {
            case "туристическая":
                normType = 1.0;
                break;
            case "студенческая":
                normType = 0.8;
                break;
            case "рабочая":
                normType = 0.9;
                break;
            default:
                normType = 0.7;
                break;
        }

        double normDuration = Math.min(duration, 180) / 180.0;

        return weightType * normType + weightDuration * normDuration;
    }

    
    public static String analyzeApplicantEfficiency(Connection con, String fullName) {
        String[] name = fullName.split(" ");
        if (name.length < 2) return "Введите имя и фамилию заявителя";

        StringBuilder sb = new StringBuilder();
        String sql = "SELECT visa_type, duration FROM visa_application v " +
                     "JOIN applicant a ON v.applicant_id = a.applicant_id " +
                     "WHERE a.first_name=? AND a.last_name=?";

        try (Connection c = con;
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, name[0]);
            ps.setString(2, name[1]);

            ResultSet rs = ps.executeQuery();

            int totalApplications = 0;
            int totalDuration = 0;
            int maxDuration = 0;

            while (rs.next()) {
                totalApplications++;
                int duration = rs.getInt("duration");
                totalDuration += duration;
                if (duration > maxDuration) maxDuration = duration;
            }

            if (totalApplications == 0) {
                sb.append("У данного заявителя нет визовых заявок.\n");
            } else {
                double avgDuration = totalDuration * 1.0 / totalApplications;
                double efficiency = (totalApplications / 5.0) * 0.5 + (avgDuration / 180.0) * 0.5;
                if (efficiency > 1) efficiency = 1;

                sb.append("Заявитель: ").append(fullName).append("\n")
                  .append("Количество заявок: ").append(totalApplications).append("\n")
                  .append("Средняя длительность виз: ").append(String.format("%.1f", avgDuration)).append(" дней\n")
                  .append("Эффективность заявителя: ").append(String.format("%.0f", efficiency * 100)).append("%\n");
            }

        } catch (Exception e) {
            return e.getMessage();
        }

        return sb.toString();
    }
}
