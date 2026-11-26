package kigali.clinic.rw.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.Presicription;

@Repository 
public interface PresicriptionRepository extends JpaRepository<Presicription, UUID> {

    // C2
    List<Presicription> findByAppointment(Appointment appointment);

    // C3
    @Query("SELECT p FROM Presicription p WHERE p.appointment.patient.ssNumber = :ssNumber ORDER BY p.issuedDate DESC")
    List<Presicription> findHistoryByNumber(@Param("ssNumber") String ssNumber);

    @Query("SELECT p FROM Presicription p WHERE p.appointment.patient.ssNumber = :ssNumber ORDER BY p.issuedDate DESC")
    List<Presicription> findHistoryBySsNumber(@Param("ssNumber") String ssNumber);

    // C4
    boolean existsByAppointmentId(UUID appointmentId);

    // Bonus
    @Query("SELECT p.medicineName, COUNT(p) FROM Presicription p GROUP BY p.medicineName ORDER BY COUNT(p) DESC")
    List<Object[]> findTopMedicines();
}
