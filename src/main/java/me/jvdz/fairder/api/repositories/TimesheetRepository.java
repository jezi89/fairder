package me.jvdz.fairder.api.repositories;

import me.jvdz.fairder.api.entities.Timesheet;
import me.jvdz.fairder.api.entities.TimesheetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TimesheetRepository extends JpaRepository<Timesheet, Long> {

    boolean existsByBookingId(Long bookingId);

    /*
     * Eigen urenstaten van een flexkracht, nieuwste inzending eerst. We
     * navigeren via booking.worker.keycloakSubject: TimesheetService kent
     * bewust geen UserRepository en checkt eigendom altijd op subject-niveau.
     */
    @Query("""
            select t
            from Timesheet t
            where t.booking.worker.keycloakSubject = :subject
            order by t.submittedAt desc, t.id desc
            """)
    List<Timesheet> findByWorkerSubject(@Param("subject") String subject);

    /*
     * Beoordelingsinbox van een opdrachtgever: urenstaten met de gevraagde
     * status (SUBMITTED) op de shifts van deze opdrachtgever, oudste eerst
     * zodat de langst wachtende bovenaan staat.
     */
    @Query("""
            select t
            from Timesheet t
            where t.booking.shift.employer.keycloakSubject = :subject
              and t.status = :status
            order by t.submittedAt asc, t.id asc
            """)
    List<Timesheet> findByEmployerSubjectAndStatus(@Param("subject") String subject,
                                                   @Param("status") TimesheetStatus status);
}
