-- Creates the ArcticByte schema. Run against the ArcticByte database.
-- Tables are dropped in reverse dependency order so the script can be re-run.

DROP TABLE IF EXISTS Milestone;
DROP TABLE IF EXISTS ProjectAssignment;
DROP TABLE IF EXISTS Project;
DROP TABLE IF EXISTS Consultant;

CREATE TABLE Consultant (
    EmployeeId  INT          IDENTITY(1, 1) NOT NULL,
    FirstName   VARCHAR(50)  NOT NULL,
    LastName    VARCHAR(50)  NOT NULL,
    Title       VARCHAR(100) NOT NULL,
    CONSTRAINT PK_Consultant_EmployeeId PRIMARY KEY (EmployeeId),
    -- "Consultants must have names": NOT NULL alone would still allow empty strings.
    CONSTRAINT CK_Consultant_FirstName CHECK (LEN(FirstName) > 0),
    CONSTRAINT CK_Consultant_LastName CHECK (LEN(LastName) > 0)
);

CREATE TABLE Project (
    ProjectId  INT          IDENTITY(1, 1) NOT NULL,
    Name       VARCHAR(100) NOT NULL,
    StartDate  DATE         NOT NULL,
    EndDate    DATE         NULL,
    CONSTRAINT PK_Project_ProjectId PRIMARY KEY (ProjectId),
    CONSTRAINT CK_Project_EndDate CHECK (EndDate IS NULL OR EndDate >= StartDate)
);

CREATE TABLE ProjectAssignment (
    EmployeeId   INT NOT NULL,
    ProjectId    INT NOT NULL,
    HoursWorked  INT NOT NULL,
    CONSTRAINT PK_ProjectAssignment_EmployeeId_ProjectId PRIMARY KEY (EmployeeId, ProjectId),
    -- An assignment has no meaning without both its consultant and its project,
    -- so removing either one removes the assignment.
    CONSTRAINT FK_ProjectAssignment_Consultant_EmployeeId FOREIGN KEY (EmployeeId)
        REFERENCES Consultant (EmployeeId) ON DELETE CASCADE,
    CONSTRAINT FK_ProjectAssignment_Project_ProjectId FOREIGN KEY (ProjectId)
        REFERENCES Project (ProjectId) ON DELETE CASCADE,
    CONSTRAINT CK_ProjectAssignment_HoursWorked CHECK (HoursWorked >= 0)
);

CREATE TABLE Milestone (
    MilestoneId    INT          IDENTITY(1, 1) NOT NULL,
    ProjectId      INT          NOT NULL,
    Name           VARCHAR(100) NOT NULL,
    MilestoneDate  DATE         NOT NULL,
    CONSTRAINT PK_Milestone_MilestoneId PRIMARY KEY (MilestoneId),
    -- A milestone belongs to exactly one project and cannot exist without it.
    CONSTRAINT FK_Milestone_Project_ProjectId FOREIGN KEY (ProjectId)
        REFERENCES Project (ProjectId) ON DELETE CASCADE,
    CONSTRAINT CK_Milestone_MilestoneDate CHECK (MilestoneDate >= '2022-01-01')
);
