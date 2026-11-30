import model.HabitItem;
import repository.HabitRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        HabitRepository repo = new HabitRepository();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n==========================================");
            System.out.println("     DAILY HABIT & CONSISTENCY TRACKER    ");
            System.out.println("==========================================");
            System.out.println("1. Show My Habits & Streaks");
            System.out.println("2. Add a New Habit");
            System.out.println("3. Check-In for Today");
            System.out.println("4. Log a Missed Past Day (Backfill)");
            System.out.println("5. Delete a Habit");
            System.out.println("6. Exit");
            System.out.print("Enter choice (1-6): ");

            String option = sc.nextLine().trim();

            try {
                switch (option) {
                    case "1":
                        List<HabitItem> list = repo.fetchAllHabits();
                        if (list.isEmpty()) {
                            System.out.println("No habits added yet. Choose option 2 to create one!");
                        } else {
                            System.out.printf("\n%-4s %-22s %-13s %-12s %-12s%n",
                                    "ID", "Habit Title", "Category", "Streak", "30d Rate");
                            System.out.println("-------------------------------------------------------------------");
                            for (HabitItem item : list) {
                                System.out.printf("%-4d %-22s %-13s %-12s %.1f%%%n",
                                        item.getHabitId(),
                                        item.getTitle(),
                                        item.getCategory(),
                                        item.getStreakDays() + " days",
                                        item.getConsistencyPercent());
                            }
                        }
                        break;

                    case "2":
                        System.out.print("Habit name : ");
                        String title = sc.nextLine();
                        System.out.print("Category : ");
                        String category = sc.nextLine();

                        if (repo.createHabit(title, category)) {
                            System.out.println("Saved! New habit added to tracker.");
                        } else {
                            System.out.println("This habit already exists.");
                        }
                        break;

                    case "3":
                        System.out.print("Enter Habit ID: ");
                        int idToday = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Quick note/remarks (press Enter to skip): ");
                        String noteToday = sc.nextLine();

                        if (repo.recordCheckin(idToday, LocalDate.now(), noteToday)) {
                            System.out.println("Awesome! Checked in for today.");
                        } else {
                            System.out.println("Could not log: Either already checked in today or ID is invalid.");
                        }
                        break;

                    case "4":
                        System.out.print("Enter Habit ID: ");
                        int idPast = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Enter past date (YYYY-MM-DD): ");
                        LocalDate pastDate = LocalDate.parse(sc.nextLine().trim());
                        System.out.print("Quick note/remarks (press Enter to skip): ");
                        String notePast = sc.nextLine();

                        if (repo.recordCheckin(idPast, pastDate, notePast)) {
                            System.out.println("Backfilled check-in for " + pastDate + ".");
                        } else {
                            System.out.println("Could not log: Date already logged or invalid ID.");
                        }
                        break;

                    case "5":
                        System.out.print("Enter Habit ID to delete: ");
                        int delId = Integer.parseInt(sc.nextLine().trim());
                        if (repo.removeHabit(delId)) {
                            System.out.println("Habit and its check-in history deleted.");
                        } else {
                            System.out.println("No habit found with ID " + delId);
                        }
                        break;

                    case "6":
                        System.out.println("Stay consistent! Exiting...");
                        sc.close();
                        return;

                    default:
                        System.out.println("Invalid input. Please choose between 1 and 6.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input: Please enter a numeric Habit ID.");
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format! Please use YYYY-MM-DD (e.g., 2026-11-28).");
            } catch (SQLException e) {
                System.out.println("Database Error: " + e.getMessage());
            }
        }
    }
}