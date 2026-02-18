-- Insert clean data
INSERT INTO company_record (employee_name, department, security_training_completed, last_background_check, access_level)
VALUES ('Sarah Connor', 'Defense', true, '2025-11-01', 'ADMIN');

-- Insert "Violation" data (Training not completed)
INSERT INTO company_record (employee_name, department, security_training_completed, last_background_check, access_level)
VALUES ('John Doe', 'Engineering', false, '2026-01-10', 'USER');

-- Insert "Violation" data (Outdated background check)
INSERT INTO company_record (employee_name, department, security_training_completed, last_background_check, access_level)
VALUES ('Bob Vance', 'Refrigeration', true, '2020-05-15', 'GUEST');