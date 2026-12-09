# ArcticByte Project Registry

JavaFX application for registering ArcticByte's projects, consultants and milestones (SYSB23).

## Setup

1. Run the scripts in `sql/` against SQL Server, in this order:
   `create_tables.sql`, `create_logins.sql` (replace the placeholder passwords first),
   `insert_test_data.sql`. On a database that already exists, run `add_constraints.sql` (as an
   administrator) to add the required fields and date rules from the logical data model.
2. Copy `src/main/resources/config/config.properties.example` to `config.properties` in the
   same folder and fill in your values. `config.properties` is in `.gitignore`: never commit it.
3. Put the Excel file at `excel/arcticbyte_data.xlsx`.
4. Run with `mvn javafx:run`, or run `se.lu.ics.App` from the IDE.

## Settings (`config.properties`)

| Key | Meaning |
|---|---|
| `database.server` | Address of the Azure VM running SQL Server |
| `database.port` | SQL Server port, normally 1433 |
| `database.name` | Database name |
| `database.user` | Application login (not sysadmin or db_owner) |
| `database.password` | Password for the application login |

## Structure

```
src/main/java/
  module-info.java            which libraries the app uses, and what JavaFX may access
  se/lu/ics/
    App.java                  starts the application and loads MainView.fxml
    models/                   plain data classes: Consultant, Project, ProjectAssignment,
                              Milestone, TableRowCount
    data/                     everything that talks to the database
      ConnectionHandler.java  reads config.properties and opens connections
      DaoException.java       error thrown by the DAOs, with a message for the user
      *Dao.java               one DAO per table (all SQL lives here)
    controllers/              one controller per FXML view
    util/                     ExcelFileOpener, Dialogs (pop-ups), InputValidator
src/main/resources/
  fxml/                       the views: MainView plus one view per tab
  config/                     config.properties (your own, not on GitHub) and the example file
sql/                          schema, logins, test data, metadata queries
excel/                        the Excel file opened from the application
```

## Where each feature is

| Tab | Features |
|---|---|
| Consultants | Register (optionally straight onto a project, saved in one transaction), update, remove, find by ID, find by title, show all, count, total hours for the selected consultant, consultants on three projects or fewer, hardest working consultant |
| Projects | Register, update, remove, find by ID, show all, total hours on all projects, projects with every consultant, consultants on the selected project, add a consultant to the project, update their hours, warning when a project has more than 60 % of all consultants |
| Milestones | Milestones of a project sorted by date, number of milestones, add a milestone, remove a milestone |
| Metadata | All column names, primary keys, check constraints, non-integer columns in Consultant, the table with the most rows |
| Top bar | Open the Excel file |

## How a button click flows

1. The user clicks a button in an FXML view, for example **Show all** in `ConsultantView.fxml`.
2. `onAction="#handleShowAllConsultants"` calls that method in `ConsultantController`.
3. The controller asks the DAO: `consultantDao.findAllConsultants()`.
4. The DAO runs the SQL with a `PreparedStatement` and turns each row into a `Consultant`.
5. If something goes wrong, the DAO throws a `DaoException`; the controller catches it and
   shows the message in `labelErrorMessage`.
