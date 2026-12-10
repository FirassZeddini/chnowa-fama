CREATE TABLE applications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    event_id BIGINT NOT NULL,
    application_status VARCHAR(30) NOT NULL,
    submitted_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_applications_student_event UNIQUE (student_id, event_id),
    CONSTRAINT fk_applications_student FOREIGN KEY (student_id) REFERENCES users (id),
    CONSTRAINT fk_applications_event FOREIGN KEY (event_id) REFERENCES events (id)
);

CREATE INDEX idx_applications_event_id ON applications (event_id);
