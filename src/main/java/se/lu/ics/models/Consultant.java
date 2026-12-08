package se.lu.ics.models;

/**
 * A consultant employed by ArcticByte. Matches one row in the Consultant table.
 */
public class Consultant {
    private int employeeId;
    private String firstName;
    private String lastName;
    private String title;

    /**
     * Creates a consultant that was read from the database, so the ID is already known.
     */
    public Consultant(int employeeId, String firstName, String lastName, String title) {
        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.title = title;
    }

    /**
     * Creates a new consultant. The database gives it an ID when it is saved.
     */
    public Consultant(String firstName, String lastName, String title) {
        this(0, firstName, lastName, title);
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return firstName + " " + lastName;
    }
}
