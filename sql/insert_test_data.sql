-- Test data: every entity and every relationship has rows, as required at presentation time.
-- Run create_tables.sql first, so the IDs below start at 1.
--
-- The data is chosen so every feature has something to show:
--   * Customer Portal (project 2) involves every consultant -> "Projects with every consultant"
--   * Erik (consultant 2) works on four projects -> left out of "three projects or fewer"
--   * Sara (consultant 3) has the most hours (470) -> "Hardest working consultant"

INSERT INTO Consultant (FirstName, LastName, Title)
VALUES
    ('Anna', 'Lindqvist', 'Software Developer'),
    ('Erik', 'Johansson', 'Project Manager'),
    ('Sara', 'Nilsson', 'Civil Engineer'),
    ('Johan', 'Berg', 'Software Developer');

INSERT INTO Project (Name, StartDate, EndDate)
VALUES
    ('E6 Road Expansion', '2024-03-01', '2026-06-30'),
    ('Customer Portal', '2025-01-15', NULL),
    ('Leadership Program', '2025-09-01', '2026-03-31'),
    ('Data Warehouse Migration', '2025-05-01', NULL);

INSERT INTO ProjectAssignment (EmployeeId, ProjectId, HoursWorked)
VALUES
    (1, 2, 320),
    (2, 1, 150),
    (2, 2, 80),
    (2, 3, 40),
    (2, 4, 60),
    (3, 1, 410),
    (3, 2, 60),
    (4, 2, 275),
    (4, 4, 120);

INSERT INTO Milestone (ProjectId, Name, MilestoneDate)
VALUES
    (1, 'Environmental permit approved', '2024-05-20'),
    (1, 'Phase 1 completed', '2025-08-15'),
    (2, 'Beta release', '2025-11-01'),
    (3, 'First cohort graduated', '2026-01-20'),
    (4, 'Old warehouse switched off', '2026-02-28');
