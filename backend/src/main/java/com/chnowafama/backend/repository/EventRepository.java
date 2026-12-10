package com.chnowafama.backend.repository;

import com.chnowafama.backend.entity.Event;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/** Data access for {@link Event} entities with dynamic specification filtering. */
public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {

	@Override
	@EntityGraph(attributePaths = "organization")
	List<Event> findAll(Specification<Event> spec, Sort sort);

	@EntityGraph(attributePaths = "organization")
	Optional<Event> findWithOrganizationById(Long id);

	@EntityGraph(attributePaths = "organization")
	List<Event> findAllByOrganizationIdOrderByCreatedAtDesc(Long organizationId);
}
