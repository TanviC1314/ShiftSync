-- Demo data for ShiftSync, for exploring the app locally.
-- NOT a Flyway migration: run it by hand against a database that has already
-- been migrated (see README.md "Seeding demo data"). Safe to run once on a
-- fresh database; re-running will fail on the unique business slug/user emails.
--
-- All demo users share the password: Demo1234!

INSERT INTO businesses (name, slug, timezone)
VALUES ('Riverside Cafe', 'riverside-cafe-demo', 'UTC');

INSERT INTO locations (business_id, name, address, timezone)
SELECT id, 'Main Street', '12 Main Street', 'UTC' FROM businesses WHERE slug = 'riverside-cafe-demo';

INSERT INTO departments (business_id, location_id, name)
SELECT b.id, l.id, d.name
FROM businesses b
JOIN locations l ON l.business_id = b.id AND l.name = 'Main Street'
CROSS JOIN (VALUES ('Front of House'), ('Kitchen')) AS d(name)
WHERE b.slug = 'riverside-cafe-demo';

-- password hash below is bcrypt('Demo1234!')
INSERT INTO users (business_id, role_id, email, password_hash, is_active)
SELECT b.id, r.id, u.email, '$2a$10$alU55W4r1p2EBXRAYjydf.1JwQO9LjAER8jE7uEdexHWwevBd0wk2', true
FROM businesses b
CROSS JOIN (VALUES
    ('owner@demo.shiftsync.dev', 'OWNER'),
    ('manager@demo.shiftsync.dev', 'MANAGER'),
    ('alice@demo.shiftsync.dev', 'STAFF'),
    ('ben@demo.shiftsync.dev', 'STAFF'),
    ('chen@demo.shiftsync.dev', 'STAFF')
) AS u(email, role_name)
JOIN roles r ON r.name = u.role_name
WHERE b.slug = 'riverside-cafe-demo';

INSERT INTO employees (user_id, business_id, location_id, department_id, full_name, employment_status, hire_date, hourly_rate)
SELECT u.id, b.id, l.id, d.id, e.full_name, 'ACTIVE', CURRENT_DATE - INTERVAL '180 days', e.hourly_rate
FROM businesses b
JOIN locations l ON l.business_id = b.id AND l.name = 'Main Street'
JOIN users u ON u.business_id = b.id
JOIN (VALUES
    ('owner@demo.shiftsync.dev', 'Priya Owner', NULL, 0),
    ('manager@demo.shiftsync.dev', 'Marcus Manager', 'Front of House', 22.00),
    ('alice@demo.shiftsync.dev', 'Alice Staff', 'Front of House', 16.50),
    ('ben@demo.shiftsync.dev', 'Ben Staff', 'Kitchen', 17.25),
    ('chen@demo.shiftsync.dev', 'Chen Staff', 'Kitchen', 17.25)
) AS e(email, full_name, department_name, hourly_rate) ON e.email = u.email
LEFT JOIN departments d ON d.business_id = b.id AND d.name = e.department_name
WHERE b.slug = 'riverside-cafe-demo';

INSERT INTO employee_contracts (employee_id, contract_type, weekly_contracted_hours, max_weekly_hours, min_rest_hours, effective_from)
SELECT emp.id, c.contract_type, c.weekly_hours, 40, 11, CURRENT_DATE - INTERVAL '180 days'
FROM employees emp
JOIN users u ON u.id = emp.user_id
JOIN (VALUES
    ('owner@demo.shiftsync.dev', 'FULL_TIME', 40),
    ('manager@demo.shiftsync.dev', 'FULL_TIME', 40),
    ('alice@demo.shiftsync.dev', 'PART_TIME', 24),
    ('ben@demo.shiftsync.dev', 'FULL_TIME', 38),
    ('chen@demo.shiftsync.dev', 'PART_TIME', 20)
) AS c(email, contract_type, weekly_hours) ON c.email = u.email;

-- Alice is unavailable on Sundays (day_of_week 6 = Sunday)
INSERT INTO availabilities (employee_id, day_of_week, is_unavailable)
SELECT emp.id, 6, true
FROM employees emp JOIN users u ON u.id = emp.user_id
WHERE u.email = 'alice@demo.shiftsync.dev';

-- A few published shifts: some already in the past (for attendance/missed-shift
-- demo data), some upcoming.
INSERT INTO shifts (business_id, location_id, department_id, employee_id, starts_at, ends_at, status)
SELECT b.id, l.id, d.id, emp.id, s.starts_at, s.ends_at, 'PUBLISHED'
FROM businesses b
JOIN locations l ON l.business_id = b.id AND l.name = 'Main Street'
JOIN employees emp ON emp.business_id = b.id
JOIN users u ON u.id = emp.user_id
JOIN (VALUES
    ('alice@demo.shiftsync.dev', 'Front of House', now() - interval '2 days' + interval '9 hours', now() - interval '2 days' + interval '17 hours'),
    ('ben@demo.shiftsync.dev',   'Kitchen',         now() - interval '1 days' + interval '8 hours', now() - interval '1 days' + interval '16 hours'),
    ('chen@demo.shiftsync.dev',  'Kitchen',          now() - interval '1 days' + interval '16 hours', now() - interval '1 days' + interval '22 hours'),
    ('alice@demo.shiftsync.dev', 'Front of House', now() + interval '1 days' + interval '9 hours', now() + interval '1 days' + interval '17 hours'),
    ('ben@demo.shiftsync.dev',   'Kitchen',         now() + interval '2 days' + interval '8 hours', now() + interval '2 days' + interval '16 hours')
) AS s(email, department_name, starts_at, ends_at) ON s.email = u.email
LEFT JOIN departments d ON d.business_id = b.id AND d.name = s.department_name
WHERE b.slug = 'riverside-cafe-demo';

-- Completed attendance for the two oldest past shifts (Chen's past shift is
-- left unclocked, so it shows up as a "missed shift").
INSERT INTO attendance_records (business_id, employee_id, shift_id, clock_in_at, clock_out_at, status)
SELECT sh.business_id, sh.employee_id, sh.id, sh.starts_at + interval '4 minutes', sh.ends_at, 'COMPLETED'
FROM shifts sh
JOIN employees emp ON emp.id = sh.employee_id
JOIN users u ON u.id = emp.user_id
WHERE u.email IN ('alice@demo.shiftsync.dev', 'ben@demo.shiftsync.dev')
  AND sh.starts_at < now();

-- One pending leave request and one pending shift-swap request, for the
-- Approvals page.
INSERT INTO leave_requests (business_id, employee_id, starts_on, ends_on, reason)
SELECT emp.business_id, emp.id, CURRENT_DATE + 10, CURRENT_DATE + 12, 'Family event'
FROM employees emp JOIN users u ON u.id = emp.user_id
WHERE u.email = 'chen@demo.shiftsync.dev';

INSERT INTO shift_swap_requests (business_id, shift_id, requesting_employee_id, target_employee_id)
SELECT sh.business_id, sh.id, sh.employee_id, target.id
FROM shifts sh
JOIN employees requester ON requester.id = sh.employee_id
JOIN users requester_user ON requester_user.id = requester.user_id
JOIN users target_user ON target_user.email = 'chen@demo.shiftsync.dev'
JOIN employees target ON target.user_id = target_user.id
WHERE requester_user.email = 'alice@demo.shiftsync.dev'
  AND sh.starts_at > now()
LIMIT 1;
