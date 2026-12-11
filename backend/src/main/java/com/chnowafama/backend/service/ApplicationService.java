package com.chnowafama.backend.service;

import com.chnowafama.backend.dto.EventApplicationResponse;
import com.chnowafama.backend.dto.ApplicationDecision;
import com.chnowafama.backend.dto.OrganizerApplicationResponse;
import com.chnowafama.backend.entity.Application;
import com.chnowafama.backend.entity.ApplicationStatus;
import com.chnowafama.backend.entity.ApprovalStatus;
import com.chnowafama.backend.entity.Event;
import com.chnowafama.backend.entity.Organization;
import com.chnowafama.backend.entity.User;
import com.chnowafama.backend.entity.UserRole;
import com.chnowafama.backend.exception.BadRequestException;
import com.chnowafama.backend.exception.ConflictException;
import com.chnowafama.backend.exception.ForbiddenException;
import com.chnowafama.backend.exception.ResourceNotFoundException;
import com.chnowafama.backend.repository.ApplicationRepository;
import com.chnowafama.backend.repository.EventRepository;
import com.chnowafama.backend.repository.OrganizationRepository;
import com.chnowafama.backend.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business rules for student event applications. */
@Service
public class ApplicationService {

	private final ApplicationRepository applicationRepository;
	private final EventRepository eventRepository;
	private final OrganizationRepository organizationRepository;
	private final UserRepository userRepository;

	public ApplicationService(
			ApplicationRepository applicationRepository,
			EventRepository eventRepository,
			OrganizationRepository organizationRepository,
			UserRepository userRepository) {
		this.applicationRepository = applicationRepository;
		this.eventRepository = eventRepository;
		this.organizationRepository = organizationRepository;
		this.userRepository = userRepository;
	}

	@Transactional
	public EventApplicationResponse submitApplication(Long studentId, Long eventId) {
		User student = findStudent(studentId);

		Event event = eventRepository.findWithOrganizationById(eventId)
				.filter(candidate ->
						candidate.getOrganization().getApprovalStatus() == ApprovalStatus.APPROVED)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found"));
		if (LocalDateTime.now().isAfter(event.getApplicationDeadline())) {
			throw new BadRequestException("The application deadline has passed");
		}
		Application existingApplication = applicationRepository
				.findByStudentIdAndEventId(studentId, eventId)
				.orElse(null);
		if (existingApplication != null) {
			if (existingApplication.getStatus() != ApplicationStatus.WITHDRAWN) {
				throw new ConflictException("You have already applied to this event");
			}

			existingApplication.reapply();
			return toResponse(applicationRepository.save(existingApplication));
		}

		Application application = applicationRepository.save(new Application(student, event));
		return toResponse(application);
	}

	@Transactional(readOnly = true)
	public List<EventApplicationResponse> listStudentApplications(Long studentId) {
		findStudent(studentId);
		return applicationRepository.findAllByStudentIdOrderBySubmittedAtDescIdDesc(studentId).stream()
				.map(this::toResponse)
				.toList();
	}

	@Transactional
	public EventApplicationResponse withdrawApplication(Long studentId, Long applicationId) {
		findStudent(studentId);
		Application application = applicationRepository.findByIdAndStudentId(applicationId, studentId)
				.orElseThrow(() -> new ResourceNotFoundException("Application not found"));
		if (application.getStatus() != ApplicationStatus.PENDING) {
			throw new ConflictException("Only pending applications can be withdrawn");
		}

		application.setStatus(ApplicationStatus.WITHDRAWN);
		return toResponse(applicationRepository.save(application));
	}

	@Transactional
	public void deleteWithdrawnApplication(Long studentId, Long applicationId) {
		findStudent(studentId);
		Application application = applicationRepository.findByIdAndStudentId(applicationId, studentId)
				.orElseThrow(() -> new ResourceNotFoundException("Application not found"));
		if (application.getStatus() != ApplicationStatus.WITHDRAWN) {
			throw new ConflictException("Only withdrawn applications can be deleted");
		}

		applicationRepository.delete(application);
	}

	@Transactional(readOnly = true)
	public List<OrganizerApplicationResponse> listOrganizationApplications(Long organizerId) {
		findApprovedOrganization(organizerId);
		return applicationRepository.findAllForOrganizer(organizerId).stream()
				.map(this::toOrganizerResponse)
				.toList();
	}

	@Transactional
	public OrganizerApplicationResponse reviewApplication(
			Long organizerId, Long applicationId, ApplicationDecision decision) {
		findApprovedOrganization(organizerId);
		Application application = applicationRepository.findForOrganizer(applicationId, organizerId)
				.orElseThrow(() -> new ResourceNotFoundException("Application not found"));
		if (application.getStatus() != ApplicationStatus.PENDING) {
			throw new ConflictException("Only pending applications can be reviewed");
		}

		application.setStatus(decision == ApplicationDecision.ACCEPTED
				? ApplicationStatus.ACCEPTED
				: ApplicationStatus.REJECTED);
		return toOrganizerResponse(applicationRepository.save(application));
	}

	private User findStudent(Long studentId) {
		User student = userRepository.findById(studentId)
				.orElseThrow(() -> new ResourceNotFoundException("Student not found"));
		if (student.getRole() != UserRole.STUDENT) {
			throw new ForbiddenException("Only students can manage event applications");
		}
		return student;
	}

	private Organization findApprovedOrganization(Long organizerId) {
		Organization organization = organizationRepository.findByOwnerId(organizerId)
				.orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
		if (organization.getApprovalStatus() != ApprovalStatus.APPROVED) {
			throw new ForbiddenException("Organization must be approved to review applications");
		}
		return organization;
	}

	private EventApplicationResponse toResponse(Application application) {
		return new EventApplicationResponse(
				application.getId(),
				application.getStudent().getId(),
				application.getEvent().getId(),
				application.getStatus(),
				application.getSubmittedAt()
		);
	}

	private OrganizerApplicationResponse toOrganizerResponse(Application application) {
		return new OrganizerApplicationResponse(
				application.getId(),
				application.getStudent().getId(),
				application.getStudent().getFullName(),
				application.getStudent().getEmail(),
				application.getEvent().getId(),
				application.getEvent().getTitle(),
				application.getStatus(),
				application.getSubmittedAt()
		);
	}
}
