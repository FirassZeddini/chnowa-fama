package com.chnowafama.backend.repository;

import com.chnowafama.backend.entity.Application;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

/** Data access for student event applications. */
public interface ApplicationRepository extends JpaRepository<Application, Long> {

	Optional<Application> findByStudentIdAndEventId(Long studentId, Long eventId);

	List<Application> findAllByStudentIdOrderBySubmittedAtDescIdDesc(Long studentId);

	Optional<Application> findByIdAndStudentId(Long applicationId, Long studentId);

	@Query("""
			select application
			from Application application
			join fetch application.student
			join fetch application.event event
			where event.organization.owner.id = :organizerId
			order by application.submittedAt desc, application.id desc
			""")
	List<Application> findAllForOrganizer(@Param("organizerId") Long organizerId);

	@Query("""
			select application
			from Application application
			join fetch application.student
			join fetch application.event event
			where application.id = :applicationId
			  and event.organization.owner.id = :organizerId
			""")
	Optional<Application> findForOrganizer(
			@Param("applicationId") Long applicationId,
			@Param("organizerId") Long organizerId);
}
