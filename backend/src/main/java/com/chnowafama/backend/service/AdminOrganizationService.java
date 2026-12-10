package com.chnowafama.backend.service;

import com.chnowafama.backend.dto.OrganizationResponse;
import com.chnowafama.backend.entity.ApprovalStatus;
import com.chnowafama.backend.entity.Organization;
import com.chnowafama.backend.entity.User;
import com.chnowafama.backend.exception.BadRequestException;
import com.chnowafama.backend.exception.ResourceNotFoundException;
import com.chnowafama.backend.repository.OrganizationRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Admin-only operations for listing and approving/rejecting organizations. */
@Service
public class AdminOrganizationService {

	private final OrganizationRepository organizationRepository;

	public AdminOrganizationService(OrganizationRepository organizationRepository) {
		this.organizationRepository = organizationRepository;
	}

	@Transactional(readOnly = true)
	public List<OrganizationResponse> listOrganizations(ApprovalStatus status) {
		List<Organization> organizations = status == null
				? organizationRepository.findAllByOrderByCreatedAtDesc()
				: organizationRepository.findAllByApprovalStatusOrderByCreatedAtDesc(status);
		return organizations.stream().map(this::toResponse).toList();
	}

	@Transactional
	public OrganizationResponse updateApprovalStatus(Long organizationId, ApprovalStatus status) {
		if (status == ApprovalStatus.PENDING) {
			throw new BadRequestException("Approval decision must be APPROVED or REJECTED");
		}
		Organization organization = organizationRepository.findById(organizationId)
				.orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

		organization.setApprovalStatus(status);
		Organization saved = organizationRepository.save(organization);
		return toResponse(saved);
	}

	private OrganizationResponse toResponse(Organization organization) {
		User owner = organization.getOwner();
		return new OrganizationResponse(
				organization.getId(),
				organization.getName(),
				organization.getDescription(),
				organization.getApprovalStatus(),
				organization.getCreatedAt(),
				owner.getId(),
				owner.getFullName(),
				owner.getEmail()
		);
	}
}
