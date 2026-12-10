package com.chnowafama.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;

/** Organization profile owned by an ORGANIZER account and subject to admin approval. */
@Entity
@Table(name = "organizations")
public class Organization {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 150)
	private String name;

	@Column(nullable = false, length = 1000)
	private String description;

	@Enumerated(EnumType.STRING)
	@Column(name = "approval_status", nullable = false, length = 30)
	private ApprovalStatus approvalStatus = ApprovalStatus.PENDING;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "owner_id", nullable = false, unique = true)
	private User owner;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected Organization() {
	}

	public Organization(String name, String description, User owner) {
		this.name = name;
		this.description = description;
		this.owner = owner;
		this.approvalStatus = ApprovalStatus.PENDING;
	}

	@PrePersist
	void onCreate() {
		if (this.createdAt == null) {
			this.createdAt = Instant.now();
		}
		if (this.approvalStatus == null) {
			this.approvalStatus = ApprovalStatus.PENDING;
		}
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public ApprovalStatus getApprovalStatus() {
		return approvalStatus;
	}

	public void setApprovalStatus(ApprovalStatus approvalStatus) {
		this.approvalStatus = approvalStatus;
	}

	public User getOwner() {
		return owner;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
