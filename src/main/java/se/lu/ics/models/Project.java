package se.lu.ics.models;

import java.time.LocalDate;

/**
 * A project at ArcticByte. Matches one row in the Project table.
 * The end date is null while the project is still running.
 */
public class Project {
    private int projectId;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;

    /**
     * Creates a project that was read from the database, so the ID is already known.
     */
    public Project(int projectId, String name, LocalDate startDate, LocalDate endDate) {
        this.projectId = projectId;
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    /**
     * Creates a new project. The database gives it an ID when it is saved.
     */
    public Project(String name, LocalDate startDate, LocalDate endDate) {
        this(0, name, startDate, endDate);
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

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    /**
     * The ComboBox in the Milestones tab uses this text to show the project.
     */
    @Override
    public String toString() {
        return name;
    }
}
