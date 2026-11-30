-- Demo employees for testing. Login password for both: Employee123!
-- Run AFTER schema.sql.

INSERT INTO employees (first_name, last_name, email, password_hash) VALUES
                                                                        ('Dana', 'Reyes', 'dana.reyes@bank.com', '$2a$12$b.HVBrur8fPLN2oCyJU1Hey5z/nKJCkKKaXpvdmCzPoBUerupUyru'),
                                                                        ('Marcus', 'Lee', 'marcus.lee@bank.com', '$2a$12$b.HVBrur8fPLN2oCyJU1Hey5z/nKJCkKKaXpvdmCzPoBUerupUyru');