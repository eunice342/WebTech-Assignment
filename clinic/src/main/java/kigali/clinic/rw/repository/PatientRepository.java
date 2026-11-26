package kigali.clinic.rw.repository;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import kigali.clinic.rw.domain.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID> {
    //A1
    List<Patient> findByLastNameIgnoreCaseOrderByFirstNameAsc(String lastName);

    //B4
    @Query("SELECT DISTINCT p FROM Appointment a JOIN a.patient p WHERE a.doctor.id = :doctorId")
    List<Patient> findPatientsOfDoctor(@Param("doctorId") UUID doctorId);

    //C2
    @Query("SELECT p FROM Appointment a JOIN a.patient p GROUP BY p HAVING COUNT(a) >= :min ORDER BY COUNT(a) DESC")
    List<Patient> findFrequentPatients(@Param("min") long min);

    // Used by D2 and C3
    Optional<Patient> findBySsNumber(String ssNumber);
}
