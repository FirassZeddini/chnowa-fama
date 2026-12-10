CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(190) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE organizations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    approval_status VARCHAR(30) NOT NULL,
    owner_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_organizations_owner UNIQUE (owner_id),
    CONSTRAINT uk_organizations_name UNIQUE (name),
    CONSTRAINT fk_organizations_owner FOREIGN KEY (owner_id) REFERENCES users (id)
);

CREATE INDEX idx_organizations_approval_status ON organizations (approval_status);
