CREATE TABLE attendance_records (
    id            BIGSERIAL PRIMARY KEY,
    business_id   BIGINT NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    employee_id   BIGINT NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    shift_id      BIGINT REFERENCES shifts(id) ON DELETE SET NULL,
    clock_in_at   TIMESTAMPTZ NOT NULL,
    clock_out_at  TIMESTAMPTZ,
    status        VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_attendance_business ON attendance_records(business_id);
CREATE INDEX idx_attendance_employee ON attendance_records(employee_id);

CREATE TABLE leave_requests (
    id               BIGSERIAL PRIMARY KEY,
    business_id      BIGINT NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    employee_id      BIGINT NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    starts_on        DATE NOT NULL,
    ends_on          DATE NOT NULL,
    reason           VARCHAR(255),
    status           VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    decided_by_user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    decided_at       TIMESTAMPTZ,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_leave_dates CHECK (ends_on >= starts_on)
);

CREATE INDEX idx_leave_requests_business ON leave_requests(business_id);
CREATE INDEX idx_leave_requests_employee ON leave_requests(employee_id);

CREATE TABLE shift_swap_requests (
    id                    BIGSERIAL PRIMARY KEY,
    business_id           BIGINT NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    shift_id              BIGINT NOT NULL REFERENCES shifts(id) ON DELETE CASCADE,
    requesting_employee_id BIGINT NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    target_employee_id    BIGINT REFERENCES employees(id) ON DELETE SET NULL,
    status                VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    decided_by_user_id    BIGINT REFERENCES users(id) ON DELETE SET NULL,
    decided_at            TIMESTAMPTZ,
    created_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_shift_swaps_business ON shift_swap_requests(business_id);
CREATE INDEX idx_shift_swaps_shift ON shift_swap_requests(shift_id);
CREATE INDEX idx_shift_swaps_requester ON shift_swap_requests(requesting_employee_id);
