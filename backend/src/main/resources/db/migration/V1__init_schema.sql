-- Core tenancy, identity and workforce structure tables for ShiftSync Chunk 1

CREATE TABLE businesses (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    slug        VARCHAR(160) NOT NULL UNIQUE,
    timezone    VARCHAR(64)  NOT NULL DEFAULT 'UTC',
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE roles (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(32) NOT NULL UNIQUE
);

CREATE TABLE locations (
    id          BIGSERIAL PRIMARY KEY,
    business_id BIGINT NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    name        VARCHAR(150) NOT NULL,
    address     VARCHAR(255),
    timezone    VARCHAR(64) NOT NULL DEFAULT 'UTC',
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_locations_business_name UNIQUE (business_id, name)
);

CREATE TABLE departments (
    id          BIGSERIAL PRIMARY KEY,
    business_id BIGINT NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    location_id BIGINT REFERENCES locations(id) ON DELETE SET NULL,
    name        VARCHAR(150) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_departments_business_location_name UNIQUE (business_id, location_id, name)
);

CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    business_id   BIGINT NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    role_id       BIGINT NOT NULL REFERENCES roles(id),
    email         VARCHAR(190) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    is_active     BOOLEAN NOT NULL DEFAULT TRUE,
    last_login_at TIMESTAMPTZ,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE employees (
    id                 BIGSERIAL PRIMARY KEY,
    user_id            BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    business_id        BIGINT NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    location_id        BIGINT REFERENCES locations(id) ON DELETE SET NULL,
    department_id       BIGINT REFERENCES departments(id) ON DELETE SET NULL,
    full_name          VARCHAR(150) NOT NULL,
    phone              VARCHAR(32),
    employment_status  VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    hire_date          DATE NOT NULL DEFAULT CURRENT_DATE,
    hourly_rate        NUMERIC(10,2),
    created_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE employee_contracts (
    id                      BIGSERIAL PRIMARY KEY,
    employee_id             BIGINT NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    contract_type           VARCHAR(20) NOT NULL DEFAULT 'FULL_TIME',
    weekly_contracted_hours NUMERIC(5,2) NOT NULL DEFAULT 0,
    max_weekly_hours        NUMERIC(5,2) NOT NULL DEFAULT 40,
    min_rest_hours          NUMERIC(4,2) NOT NULL DEFAULT 11,
    effective_from          DATE NOT NULL DEFAULT CURRENT_DATE,
    effective_to            DATE,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_locations_business ON locations(business_id);
CREATE INDEX idx_departments_business ON departments(business_id);
CREATE INDEX idx_departments_location ON departments(location_id);
CREATE INDEX idx_users_business ON users(business_id);
CREATE INDEX idx_employees_business ON employees(business_id);
CREATE INDEX idx_employees_location ON employees(location_id);
CREATE INDEX idx_employees_department ON employees(department_id);
CREATE INDEX idx_employee_contracts_employee ON employee_contracts(employee_id);
