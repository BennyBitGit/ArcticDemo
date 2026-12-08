-- Creates the login accounts. Run as an administrator on the SQL Server VM.
-- Neither account gets sysadmin or db_owner (assignment security requirement).
--
-- BEFORE RUNNING: replace both REPLACE_WITH_... values with real passwords.
-- SQL Server only accepts a password with at least 8 characters and at least three of:
-- uppercase letters, lowercase letters, digits and symbols. Example shape: Arctic#Reader2026
-- Never commit the real passwords: undo your edit of this file after running it.
--
-- The script can be run again safely: anything that already exists is skipped.

USE master;
GO

IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'arcticbyte_app')
    CREATE LOGIN arcticbyte_app WITH PASSWORD = 'REPLACE_WITH_APP_PASSWORD';

IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'excel_reader')
    CREATE LOGIN excel_reader WITH PASSWORD = 'REPLACE_WITH_EXCEL_PASSWORD';
GO

USE ArcticByte;
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'arcticbyte_app')
    CREATE USER arcticbyte_app FOR LOGIN arcticbyte_app;

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'excel_reader')
    CREATE USER excel_reader FOR LOGIN excel_reader;
GO

-- The application needs to read and change data, but not the schema.
ALTER ROLE db_datareader ADD MEMBER arcticbyte_app;
ALTER ROLE db_datawriter ADD MEMBER arcticbyte_app;

-- Excel only reads.
GRANT SELECT ON CONSULTANT TO excel_reader;
GRANT SELECT ON PROJECT TO excel_reader;
GRANT SELECT ON PROJECT_ASSIGNMENT TO excel_reader;
GRANT SELECT ON MILESTONE TO excel_reader;
GO
