
package repository;

import config.DatabaseConfig;
import model.HabitItem;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class HabitRepository {

    // -----------------------------------------
    // CREATE A NEW HABIT
    // -----------------------------------------

    public boolean createHabit(String title, String category) throws SQLException {

        if (title == null || title.isBlank()) {
            return false;
        }

        String cleanTitle = title.trim();
        String cleanCategory =
                (category == null || category.isBlank())
                        ? "General"
                        : category.trim();

        if (cleanTitle.length() > 120 || cleanCategory.length() > 50) {
            return false;
        }

        String query = """
                INSERT INTO user_habits
                (habit_title, category, start_date)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = DatabaseConfig.openConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, cleanTitle);
            ps.setString(2, cleanCategory);
            ps.setDate(3, Date.valueOf(LocalDate.now()));

            ps.executeUpdate();
            return true;

        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }


    // -----------------------------------------
    // RECORD A HABIT CHECK-IN
    // -----------------------------------------

    public boolean recordCheckin(
            int habitId,
            LocalDate date,
            String remarks
    ) throws SQLException {

        if (habitId <= 0 || date == null) {
            return false;
        }

        // Future dates are not allowed
        if (date.isAfter(LocalDate.now())) {
            return false;
        }

        String cleanRemarks =
                (remarks == null || remarks.isBlank())
                        ? "Done"
                        : remarks.trim();

        if (cleanRemarks.length() > 200) {
            return false;
        }

        // Check whether the date is on or after the habit start date
        String validationQuery = """
                SELECT start_date
                FROM user_habits
                WHERE habit_id = ?
                """;

        try (Connection conn = DatabaseConfig.openConnection();
             PreparedStatement validationStatement =
                     conn.prepareStatement(validationQuery)) {

            validationStatement.setInt(1, habitId);

            try (ResultSet rs = validationStatement.executeQuery()) {

                if (!rs.next()) {
                    return false;
                }

                LocalDate startDate =
                        rs.getDate("start_date").toLocalDate();

                if (date.isBefore(startDate)) {
                    return false;
                }
            }

            String insertQuery = """
                    INSERT INTO daily_checkins
                    (habit_id, checkin_date, remarks)
                    VALUES (?, ?, ?)
                    """;

            try (PreparedStatement ps =
                         conn.prepareStatement(insertQuery)) {

                ps.setInt(1, habitId);
                ps.setDate(2, Date.valueOf(date));
                ps.setString(3, cleanRemarks);

                ps.executeUpdate();
                return true;
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }


    // -----------------------------------------
    // FETCH ALL HABITS
    // -----------------------------------------

    public List<HabitItem> fetchAllHabits() throws SQLException {

        String query = """
                SELECT habit_id, habit_title, category, start_date
                FROM user_habits
                ORDER BY habit_id ASC
                """;

        List<HabitItem> habitList = new ArrayList<>();

        try (Connection conn = DatabaseConfig.openConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int id = rs.getInt("habit_id");

                String title = rs.getString("habit_title");
                String category = rs.getString("category");

                LocalDate startDate =
                        rs.getDate("start_date").toLocalDate();

                int streak = calculateStreak(conn, id, startDate);

                double consistency =
                        calculateThirtyDayRate(conn, id, startDate);

                habitList.add(
                        new HabitItem(
                                id,
                                title,
                                category,
                                startDate,
                                streak,
                                consistency
                        )
                );
            }
        }

        return habitList;
    }


    // -----------------------------------------
    // DELETE A HABIT
    // -----------------------------------------

    public boolean removeHabit(int habitId) throws SQLException {

        if (habitId <= 0) {
            return false;
        }

        String query =
                "DELETE FROM user_habits WHERE habit_id = ?";

        try (Connection conn = DatabaseConfig.openConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, habitId);

            return ps.executeUpdate() > 0;
        }
    }


    // -----------------------------------------
    // CALCULATE CURRENT STREAK
    // -----------------------------------------

    private int calculateStreak(
            Connection conn,
            int habitId,
            LocalDate startDate
    ) throws SQLException {

        String query = """
                SELECT checkin_date
                FROM daily_checkins
                WHERE habit_id = ?
                AND checkin_date <= ?
                ORDER BY checkin_date DESC
                """;

        List<LocalDate> checkinDates = new ArrayList<>();

        LocalDate today = LocalDate.now();

        try (PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, habitId);
            ps.setDate(2, Date.valueOf(today));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    checkinDates.add(
                            rs.getDate("checkin_date").toLocalDate()
                    );
                }
            }
        }

        if (checkinDates.isEmpty()) {
            return 0;
        }

        int streak = 0;

        LocalDate expectedDate = today;

        // Allow the streak to continue if today's check-in
        // has not yet been recorded.
        if (!checkinDates.get(0).equals(today)) {
            expectedDate = today.minusDays(1);
        }

        for (LocalDate date : checkinDates) {

            if (date.isBefore(startDate)) {
                break;
            }

            if (date.equals(expectedDate)) {

                streak++;
                expectedDate = expectedDate.minusDays(1);

            } else {
                break;
            }
        }

        return streak;
    }


    // -----------------------------------------
    // CALCULATE 30-DAY CONSISTENCY
    // -----------------------------------------

    private double calculateThirtyDayRate(
            Connection conn,
            int habitId,
            LocalDate startDate
    ) throws SQLException {

        LocalDate today = LocalDate.now();

        LocalDate thirtyDaysAgo = today.minusDays(29);

        // A newly created habit is evaluated only
        // over the days since its creation.
        LocalDate calculationStart =
                startDate.isAfter(thirtyDaysAgo)
                        ? startDate
                        : thirtyDaysAgo;

        long totalDays = ChronoUnit.DAYS.between(
                calculationStart,
                today
        ) + 1;

        if (totalDays <= 0) {
            return 0.0;
        }

        String query = """
                SELECT COUNT(*)
                FROM daily_checkins
                WHERE habit_id = ?
                AND checkin_date BETWEEN ? AND ?
                """;

        try (PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, habitId);
            ps.setDate(2, Date.valueOf(calculationStart));
            ps.setDate(3, Date.valueOf(today));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    int totalLogs = rs.getInt(1);

                    return (totalLogs / (double) totalDays) * 100.0;
                }
            }
        }

        return 0.0;
    }
}
