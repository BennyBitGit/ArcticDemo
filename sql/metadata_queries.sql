-- Metadata queries required by the assignment.

-- Names of all columns in the database
SELECT TABLE_NAME, COLUMN_NAME
FROM INFORMATION_SCHEMA.COLUMNS
ORDER BY TABLE_NAME, ORDINAL_POSITION;

-- Names of all primary key constraints
SELECT CONSTRAINT_NAME
FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
WHERE CONSTRAINT_TYPE = 'PRIMARY KEY'
ORDER BY CONSTRAINT_NAME;

-- Names of all check constraints
SELECT CONSTRAINT_NAME
FROM INFORMATION_SCHEMA.CHECK_CONSTRAINTS
ORDER BY CONSTRAINT_NAME;

-- Grade C: columns in Consultant that are not of type INTEGER
SELECT COLUMN_NAME
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_NAME = 'Consultant'
    AND DATA_TYPE <> 'int'
ORDER BY ORDINAL_POSITION;

-- Grade B: the table with the highest number of rows
SELECT TOP 1 t.name AS TableName, SUM(p.rows) AS NumberOfRows
FROM sys.tables AS t
JOIN sys.partitions AS p
    ON p.object_id = t.object_id
WHERE p.index_id IN (0, 1)
GROUP BY t.name
ORDER BY NumberOfRows DESC;
