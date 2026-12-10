package com.chnowafama.backend.repository;

import com.chnowafama.backend.entity.ApprovalStatus;
import com.chnowafama.backend.entity.Organization;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** Data access for {@link Organization} entities. */
public interface OrganizationRepository extends JpaRepository<Organization, Long> {

	Optional<Organization> findByOwnerId(Long ownerId);

	boolean existsByNameIgnoreCase(String name);

	@EntityGraph(attributePaths = "owner")
	List<Organization> findAllByOrderByCreatedAtDesc();

	@EntityGraph(attributePaths = "owner")
	List<Organization> findAllByApprovalStatusOrderByCreatedAtDesc(ApprovalStatus approvalStatus);

	List<Organization> findAllByApprovalStatusOrderByNameAsc(ApprovalStatus approvalStatus);
}
