CREATE TABLE events (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(180) NOT NULL,
    description VARCHAR(3000) NOT NULL,
    category VARCHAR(60) NOT NULL,
    image_url VARCHAR(500),
    price DECIMAL(10, 2) NOT NULL,
    location VARCHAR(180) NOT NULL,
    application_deadline DATETIME(6) NOT NULL,
    start_date DATETIME(6) NOT NULL,
    end_date DATETIME(6),
    created_at DATETIME(6) NOT NULL,
    organization_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_events_organization FOREIGN KEY (organization_id) REFERENCES organizations (id)
);

CREATE INDEX idx_events_category ON events (category);
CREATE INDEX idx_events_start_date ON events (start_date);
CREATE INDEX idx_events_organization_id ON events (organization_id);
