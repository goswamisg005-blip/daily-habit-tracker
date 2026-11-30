package model;

import java.time.LocalDate;

public class HabitItem {
    private int habitId;
    private String title;
    private String category;
    private LocalDate startDate;
    private int streakDays;
    private double consistencyPercent;

    public HabitItem(int habitId, String title, String category, LocalDate startDate, int streakDays, double consistencyPercent) {
        this.habitId = habitId;
        this.title = title;
        this.category = category;
        this.startDate = startDate;
        this.streakDays = streakDays;
        this.consistencyPercent = consistencyPercent;
    }

    public int getHabitId() { return habitId; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public LocalDate getStartDate() { return startDate; }
    public int getStreakDays() { return streakDays; }
    public double getConsistencyPercent() { return consistencyPercent; }
}