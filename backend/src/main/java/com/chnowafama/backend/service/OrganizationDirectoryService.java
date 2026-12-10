package com.chnowafama.backend.service;

import com.chnowafama.backend.dto.OrganizationDirectoryResponse;
import com.chnowafama.backend.entity.ApprovalStatus;
import com.chnowafama.backend.repository.OrganizationRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Public read-only operations for the approved organization directory. */
@Service
public class OrganizationDirectoryService {

	private final OrganizationRepository organizationRepository;

	public OrganizationDirectoryService(OrganizationRepository organizationRepository) {
		this.organizationRepository = organizationRepository;
	}

	@Transactional(readOnly = true)
	public List<OrganizationDirectoryResponse> listApprovedOrganizations() {
		return organizationRepository
				.findAllByApprovalStatusOrderByNameAsc(ApprovalStatus.APPROVED)
				.stream()
				.map(organization -> new OrganizationDirectoryResponse(
						organization.getId(),
						organization.getName(),
						organization.getDescription()))
				.toList();
	}
}
