package se.lu.ics.models;

/**
 * Says that a consultant works on a project, and for how many hours.
 * Matches one row in the ProjectAssignment table.
 */
public class ProjectAssignment {
    private int employeeId;
    private int projectId;
    private int hoursWorked;

    public ProjectAssignment(int employeeId, int projectId, int hoursWorked) {
        this.employeeId = employeeId;
        this.projectId = projectId;
        this.hoursWorked = hoursWorked;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public int getProjectId() {
        return projectId;
    }

    public int getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(int hoursWorked) {
        this.hoursWorked = hoursWorked;
    }
}
