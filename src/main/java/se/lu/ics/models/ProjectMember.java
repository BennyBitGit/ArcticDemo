package se.lu.ics.models;

/**
 * A consultant who works on a certain project, together with their hours on that project.
 * Used for the "consultants on this project" table in the Projects tab.
 */
public class ProjectMember {
    private int employeeId;
    private String firstName;
    private String lastName;
    private String title;
    private int hoursWorked;

    public ProjectMember(int employeeId, String firstName, String lastName, String title, int hoursWorked) {
        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.title = title;
        this.hoursWorked = hoursWorked;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getTitle() {
        return title;
    }

    public int getHoursWorked() {
        return hoursWorked;
    }

    @Override
    public String toString() {
        return firstName + " " + lastName;
    }
}
