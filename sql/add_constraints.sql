-- Adds the rules that the application already checks to the database itself,
-- so the database and the logical data model (Databas ArcticByte.txt) say the same thing.
-- Run as an administrator on the SQL Server VM: the application login may not change tables.
--
-- Everything runs in one transaction: if any step fails, nothing is changed.
-- The script can be run again safely.

USE ArcticByte;
GO

SET XACT_ABORT ON; -- any error cancels the whole transaction
BEGIN TRANSACTION;

-- 1. Fill in missing values first: a column cannot become NOT NULL while it contains NULL.
--    Noah Eriksson (EmployeeID 12) has no title. Replace 'Consultant' with his real title if you know it.
UPDATE CONSULTANT SET Title = 'Consultant' WHERE Title IS NULL;

-- 2. SQL Server cannot change a column that a CHECK constraint uses,
--    so these two checks are removed here and added back in step 4.
IF OBJECT_ID('CK_PROJECT_ASSIGNMENT_HoursWorked', 'C') IS NOT NULL
    ALTER TABLE PROJECT_ASSIGNMENT DROP CONSTRAINT CK_PROJECT_ASSIGNMENT_HoursWorked;

IF OBJECT_ID('CK_MILESTONE_Date', 'C') IS NOT NULL
    ALTER TABLE MILESTONE DROP CONSTRAINT CK_MILESTONE_Date;

-- 3. Make the columns mandatory. The data types stay the same as before.
ALTER TABLE CONSULTANT ALTER COLUMN Title VARCHAR(50) NOT NULL;
ALTER TABLE PROJECT ALTER COLUMN Name VARCHAR(100) NOT NULL;
ALTER TABLE PROJECT ALTER COLUMN StartDate DATE NOT NULL;
ALTER TABLE PROJECT_ASSIGNMENT ALTER COLUMN HoursWorked DECIMAL(7, 2) NOT NULL;
ALTER TABLE MILESTONE ALTER COLUMN Name VARCHAR(100) NOT NULL;
ALTER TABLE MILESTONE ALTER COLUMN Date DATE NOT NULL;

-- 4. Check constraints. The first two are the same as before.
ALTER TABLE PROJECT_ASSIGNMENT
    ADD CONSTRAINT CK_PROJECT_ASSIGNMENT_HoursWorked CHECK (HoursWorked >= 0);

ALTER TABLE MILESTONE
    ADD CONSTRAINT CK_MILESTONE_Date CHECK (Date >= '2022-01-01');

-- A project may end on the day it starts, but not before. A missing end date (NULL) is allowed.
IF OBJECT_ID('CK_PROJECT_EndDate', 'C') IS NULL
    ALTER TABLE PROJECT
        ADD CONSTRAINT CK_PROJECT_EndDate CHECK (EndDate >= StartDate);

COMMIT TRANSACTION;
GO
