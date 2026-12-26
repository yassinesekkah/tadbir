CREATE TABLE departments (
    id UUID PRIMARY KEY,
    name TEXT NOT NULL,
    CONSTRAINT ck_departments_name_nonblank CHECK (name ~ '[^[:space:]]')
);

CREATE TABLE user_accounts (
    id UUID PRIMARY KEY,
    department_id UUID NOT NULL,
    username TEXT NOT NULL,
    full_name TEXT NOT NULL,
    role TEXT NOT NULL,
    active BOOLEAN NOT NULL,
    password_hash TEXT NOT NULL,
    CONSTRAINT fk_user_accounts_department
        FOREIGN KEY (department_id) REFERENCES departments (id) ON DELETE NO ACTION ON UPDATE NO ACTION,
    CONSTRAINT uq_user_accounts_username UNIQUE (username),
    CONSTRAINT ck_user_accounts_username_nonblank CHECK (username ~ '[^[:space:]]'),
    CONSTRAINT ck_user_accounts_full_name_nonblank CHECK (full_name ~ '[^[:space:]]'),
    CONSTRAINT ck_user_accounts_role CHECK (role IN ('ADMIN', 'MANAGER', 'FINANCE', 'BUYER')),
    CONSTRAINT ck_user_accounts_password_hash_nonblank CHECK (password_hash ~ '[^[:space:]]')
);

CREATE UNIQUE INDEX uq_user_accounts_active_manager_per_department
    ON user_accounts (department_id)
    WHERE active AND role = 'MANAGER';
