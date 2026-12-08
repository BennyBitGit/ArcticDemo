package se.lu.ics.models;

import java.time.LocalDate;

/**
 * A milestone in a project. Matches one row in the Milestone table.
 */
public class Milestone {
    private int milestoneId;
    private int projectId;
    private String name;
    private LocalDate date;

    /**
     * Creates a milestone that was read from the database, so the ID is already known.
     */
    public Milestone(int milestoneId, int projectId, String name, LocalDate date) {
        this.milestoneId = milestoneId;
        this.projectId = projectId;
        this.name = name;
        this.date = date;
    }

    /**
     * Creates a new milestone. The database gives it an ID when it is saved.
     */
    public Milestone(int projectId, String name, LocalDate date) {
        this(0, projectId, name, date);
    }

    public int getMilestoneId() {
        return milestoneId;
    }

    public int getProjectId() {
        return projectId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
