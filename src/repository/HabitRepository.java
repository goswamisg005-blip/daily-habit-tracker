package repository;

import config.DatabaseConfig;
import model.HabitItem;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HabitRepository {

    public boolean createHabit(String title, String category) throws SQLException {
        String query = "INSERT INTO user_habits (habit_title, category, start_date) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.openConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, title.trim());
            ps.setString(2, category.isBlank() ? "General" : category.trim());
            ps.setDate(3, Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
            return true;

        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }

    public boolean recordCheckin(int habitId, LocalDate date, String remarks) throws SQLException {
        String query = "INSERT INTO daily_checkins (habit_id, checkin_date, remarks) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.openConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, habitId);
            ps.setDate(2, Date.valueOf(date));
            ps.setString(3, (remarks == null || remarks.isBlank()) ? "Done" : remarks.trim());
            ps.executeUpdate();
            return true;

        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }

    public List<HabitItem> fetchAllHabits() throws SQLException {
        String query = "SELECT habit_id, habit_title, category, start_date FROM user_habits ORDER BY habit_id ASC";
        List<HabitItem> habitList = new ArrayList<>();

        try (Connection conn = DatabaseConfig.openConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("habit_id");
                String title = rs.getString("habit_title");
                String category = rs.getString("category");
                LocalDate startDate = rs.getDate("start_date").toLocalDate();

                int streak = calculateStreak(conn, id);
                double consistency = calculateThirtyDayRate(conn, id);

                habitList.add(new HabitItem(id, title, category, startDate, streak, consistency));
            }
        }
        return habitList;
    }

    public boolean removeHabit(int habitId) throws SQLException {
        String query = "DELETE FROM user_habits WHERE habit_id = ?";
        try (Connection conn = DatabaseConfig.openConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, habitId);
            return ps.executeUpdate() > 0;
        }
    }

    private int calculateStreak(Connection conn, int habitId) throws SQLException {
        String query = "SELECT checkin_date FROM daily_checkins WHERE habit_id = ? ORDER BY checkin_date DESC";
        List<LocalDate> checkinDates = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, habitId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    checkinDates.add(rs.getDate("checkin_date").toLocalDate());
                }
            }
        }

        if (checkinDates.isEmpty()) return 0;

        int streak = 0;
        LocalDate expectedDate = LocalDate.now();

        if (!checkinDates.get(0).equals(expectedDate)) {
            expectedDate = expectedDate.minusDays(1);
        }

        for (LocalDate date : checkinDates) {
            if (date.equals(expectedDate)) {
                streak++;
                expectedDate = expectedDate.minusDays(1);
            } else {
                break;
            }
        }
        return streak;
    }

    private double calculateThirtyDayRate(Connection conn, int habitId) throws SQLException {
        String query = "SELECT COUNT(*) FROM daily_checkins WHERE habit_id = ? AND checkin_date >= ?";
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(29);

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, habitId);
            ps.setDate(2, Date.valueOf(thirtyDaysAgo));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int totalLogs = rs.getInt(1);
                    return (totalLogs / 30.0) * 100.0;
                }
            }
        }
        return 0.0;
    }
}