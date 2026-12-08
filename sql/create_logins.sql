-- Creates the login accounts. Run as an administrator on the SQL Server VM.
-- Replace the placeholder passwords before running, and never commit the real ones.
-- Neither account gets sysadmin or db_owner (assignment security requirement).

USE master;
CREATE LOGIN arcticbyte_app WITH PASSWORD = 'REPLACE_WITH_STRONG_PASSWORD';
CREATE LOGIN excel_reader WITH PASSWORD = 'REPLACE_WITH_STRONG_PASSWORD';
GO

USE ArcticByte;
CREATE USER arcticbyte_app FOR LOGIN arcticbyte_app;
CREATE USER excel_reader FOR LOGIN excel_reader;
GO

-- The application needs to read and change data, but not the schema.
ALTER ROLE db_datareader ADD MEMBER arcticbyte_app;
ALTER ROLE db_datawriter ADD MEMBER arcticbyte_app;

-- Excel only reads.
GRANT SELECT ON Consultant TO excel_reader;
GRANT SELECT ON Project TO excel_reader;
GRANT SELECT ON ProjectAssignment TO excel_reader;
GRANT SELECT ON Milestone TO excel_reader;
GO
