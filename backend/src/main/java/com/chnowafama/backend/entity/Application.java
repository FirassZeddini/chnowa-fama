package com.chnowafama.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

/** A student's application to one event. */
@Entity
@Table(
		name = "applications",
		uniqueConstraints = @UniqueConstraint(
				name = "uk_applications_student_event",
				columnNames = {"student_id", "event_id"}),
		indexes = @Index(name = "idx_applications_event_id", columnList = "event_id")
)
public class Application {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "student_id", nullable = false)
	private User student;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "event_id", nullable = false)
	private Event event;

	@Enumerated(EnumType.STRING)
	@Column(name = "application_status", nullable = false, length = 30)
	private ApplicationStatus status = ApplicationStatus.PENDING;

	@Column(name = "submitted_at", nullable = false)
	private LocalDateTime submittedAt;

	protected Application() {
	}

	public Application(User student, Event event) {
		this.student = student;
		this.event = event;
	}

	@PrePersist
	void onCreate() {
		if (this.status == null) {
			this.status = ApplicationStatus.PENDING;
		}
		if (this.submittedAt == null) {
			this.submittedAt = LocalDateTime.now();
		}
	}

	public Long getId() {
		return id;
	}

	public User getStudent() {
		return student;
	}

	public Event getEvent() {
		return event;
	}

	public ApplicationStatus getStatus() {
		return status;
	}

	public void setStatus(ApplicationStatus status) {
		this.status = status;
	}

	public void reapply() {
		this.status = ApplicationStatus.PENDING;
		this.submittedAt = LocalDateTime.now();
	}

	public LocalDateTime getSubmittedAt() {
		return submittedAt;
	}
}
