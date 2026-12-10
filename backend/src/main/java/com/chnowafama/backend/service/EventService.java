package com.chnowafama.backend.service;

import com.chnowafama.backend.dto.CreateEventRequest;
import com.chnowafama.backend.dto.EventBrowseResponse;
import com.chnowafama.backend.dto.EventResponse;
import com.chnowafama.backend.entity.ApprovalStatus;
import com.chnowafama.backend.entity.Event;
import com.chnowafama.backend.entity.Organization;
import com.chnowafama.backend.exception.BadRequestException;
import com.chnowafama.backend.exception.ForbiddenException;
import com.chnowafama.backend.exception.ResourceNotFoundException;
import com.chnowafama.backend.repository.EventRepository;
import com.chnowafama.backend.repository.OrganizationRepository;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business operations for creating events and browsing public events. */
@Service
public class EventService {

	private final EventRepository eventRepository;
	private final OrganizationRepository organizationRepository;

	public EventService(
			EventRepository eventRepository, OrganizationRepository organizationRepository) {
		this.eventRepository = eventRepository;
		this.organizationRepository = organizationRepository;
	}

	@Transactional(readOnly = true)
	public List<EventBrowseResponse> listPublicEvents(
			String search, String category, String priceFilter, String sortOrder) {
		String normalizedSearch = normalizeOptionalFilter(search);
		String normalizedCategory = normalizeOptionalFilter(category);
		String normalizedPriceFilter = normalizePriceFilter(priceFilter);
		String normalizedSortOrder = normalizeSortOrder(sortOrder);

		Specification<Event> specification = (root, query, criteriaBuilder) -> {
			Join<Event, Organization> organization = root.join("organization", JoinType.INNER);
			List<Predicate> predicates = new ArrayList<>();
			predicates.add(criteriaBuilder.equal(
					organization.get("approvalStatus"), ApprovalStatus.APPROVED));

			if (normalizedSearch != null) {
				String searchPattern = "%" + normalizedSearch + "%";
				predicates.add(criteriaBuilder.or(
						criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), searchPattern),
						criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), searchPattern),
						criteriaBuilder.like(criteriaBuilder.lower(root.get("location")), searchPattern),
						criteriaBuilder.like(criteriaBuilder.lower(organization.get("name")), searchPattern)
				));
			}
			if (normalizedCategory != null) {
				predicates.add(criteriaBuilder.equal(
						criteriaBuilder.lower(root.get("category")), normalizedCategory));
			}
			if ("free".equals(normalizedPriceFilter)) {
				predicates.add(criteriaBuilder.equal(root.get("price"), BigDecimal.ZERO));
			} else if ("paid".equals(normalizedPriceFilter)) {
				predicates.add(criteriaBuilder.greaterThan(root.get("price"), BigDecimal.ZERO));
			}

			return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
		};

		return eventRepository.findAll(specification, sortFor(normalizedSortOrder)).stream()
				.map(this::toBrowseResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public EventBrowseResponse getPublicEvent(Long eventId) {
		Event event = eventRepository.findWithOrganizationById(eventId)
				.filter(candidate ->
						candidate.getOrganization().getApprovalStatus() == ApprovalStatus.APPROVED)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found"));
		return toBrowseResponse(event);
	}

	@Transactional
	public EventResponse createEvent(Long organizerId, CreateEventRequest request) {
		Organization organization = organizationRepository.findByOwnerId(organizerId)
				.orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
		if (organization.getApprovalStatus() != ApprovalStatus.APPROVED) {
			throw new ForbiddenException("Organization must be approved before creating events");
		}

		BigDecimal price = request.price() == null ? BigDecimal.ZERO : request.price();
		Event event = new Event(
				request.title(),
				request.description(),
				request.category(),
				request.imageUrl(),
				price,
				request.location(),
				request.applicationDeadline(),
				request.startDate(),
				request.endDate(),
				organization
		);
		return toResponse(eventRepository.save(event));
	}

	@Transactional
	public EventResponse updateEvent(Long organizerId, Long eventId, CreateEventRequest request) {
		Organization organization = findApprovedOrganization(organizerId);
		Event event = findEvent(eventId);
		requireEventOwner(event, organization);

		event.setTitle(request.title());
		event.setDescription(request.description());
		event.setCategory(request.category());
		event.setImageUrl(request.imageUrl());
		event.setPrice(request.price() == null ? BigDecimal.ZERO : request.price());
		event.setLocation(request.location());
		event.setApplicationDeadline(request.applicationDeadline());
		event.setStartDate(request.startDate());
		event.setEndDate(request.endDate());

		return toResponse(eventRepository.save(event));
	}

	@Transactional
	public void deleteEvent(Long organizerId, Long eventId) {
		Organization organization = findApprovedOrganization(organizerId);
		Event event = findEvent(eventId);
		requireEventOwner(event, organization);
		eventRepository.delete(event);
	}

	private EventResponse toResponse(Event event) {
		return new EventResponse(
				event.getId(),
				event.getTitle(),
				event.getDescription(),
				event.getCategory(),
				event.getImageUrl(),
				event.getPrice(),
				event.getLocation(),
				event.getApplicationDeadline(),
				event.getStartDate(),
				event.getEndDate(),
				event.getCreatedAt(),
				event.getOrganization().getId()
		);
	}

	private Organization findApprovedOrganization(Long organizerId) {
		Organization organization = organizationRepository.findByOwnerId(organizerId)
				.orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
		if (organization.getApprovalStatus() != ApprovalStatus.APPROVED) {
			throw new ForbiddenException("Organization must be approved to manage events");
		}
		return organization;
	}

	private Event findEvent(Long eventId) {
		return eventRepository.findWithOrganizationById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found"));
	}

	private void requireEventOwner(Event event, Organization organization) {
		if (!event.getOrganization().getId().equals(organization.getId())) {
			throw new ForbiddenException("You can only manage events owned by your organization");
		}
	}

	private EventBrowseResponse toBrowseResponse(Event event) {
		return new EventBrowseResponse(
				event.getId(),
				event.getTitle(),
				event.getDescription(),
				event.getCategory(),
				event.getImageUrl(),
				event.getPrice(),
				event.getLocation(),
				event.getApplicationDeadline(),
				event.getStartDate(),
				event.getEndDate(),
				event.getCreatedAt(),
				new EventBrowseResponse.OrganizationSummary(
						event.getOrganization().getId(),
						event.getOrganization().getName())
		);
	}

	private String normalizeOptionalFilter(String value) {
		return value == null || value.isBlank()
				? null
				: value.trim().toLowerCase(Locale.ROOT);
	}

	private String normalizePriceFilter(String priceFilter) {
		String normalized = priceFilter == null
				? "all"
				: priceFilter.trim().toLowerCase(Locale.ROOT);
		if (!normalized.equals("all") && !normalized.equals("free") && !normalized.equals("paid")) {
			throw new BadRequestException("Price filter must be all, free, or paid");
		}
		return normalized;
	}

	private String normalizeSortOrder(String sortOrder) {
		String normalized = sortOrder == null
				? "soonest"
				: sortOrder.trim().toLowerCase(Locale.ROOT);
		if (!normalized.equals("soonest") && !normalized.equals("newest")) {
			throw new BadRequestException("Sort order must be soonest or newest");
		}
		return normalized;
	}

	private Sort sortFor(String sortOrder) {
		if ("newest".equals(sortOrder)) {
			return Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));
		}
		return Sort.by(Sort.Order.asc("startDate"), Sort.Order.asc("id"));
	}
}
