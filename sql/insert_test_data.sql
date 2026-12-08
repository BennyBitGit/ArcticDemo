-- Test data: every entity and every relationship must have rows at presentation time.
-- Extend this with more rows before the presentation.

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
    ('Leadership Program', '2025-09-01', '2026-03-31');

INSERT INTO ProjectAssignment (EmployeeId, ProjectId, HoursWorked)
VALUES
    (1, 2, 320),
    (2, 1, 150),
    (2, 2, 80),
    (3, 1, 410),
    (4, 2, 275);

INSERT INTO Milestone (ProjectId, Name, MilestoneDate)
VALUES
    (1, 'Environmental permit approved', '2024-05-20'),
    (1, 'Phase 1 completed', '2025-08-15'),
    (2, 'Beta release', '2025-11-01'),
    (3, 'First cohort graduated', '2026-01-20');
