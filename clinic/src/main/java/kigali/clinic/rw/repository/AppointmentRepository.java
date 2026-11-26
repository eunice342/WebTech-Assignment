package kigali.clinic.rw.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    // A2 (DERIVED)
    List<Appointment> findByStatusOrderByAppointmentDateAsc(AppointmentStatus status);

    // A3 (DERIVED)
    List<Appointment> findByAppointmentDateBetweenOrderByAppointmentDateAsc(LocalDate start, LocalDate end);

    // A4 (DERIVED): pass CANCELLED to mean "status is NOT cancelled"
    boolean existsByDoctorIdAndAppointmentDateAndStatusNot(UUID doctorId, LocalDate date, AppointmentStatus status);

    // C1 (JPQL)
    @Query("SELECT a.status, COUNT(a) FROM Appointment a GROUP BY a.status")
    List<Object[]> countByStatusGrouped();

    // C4 (JPQL UPDATE)
    @Modifying
    @Query("UPDATE Appointment a SET a.status = kigali.clinic.rw.domain.AppointmentStatus.CANCELLED " +
           "WHERE a.doctor.id = :doctorId AND a.appointmentDate = :date " +
           "AND a.status <> kigali.clinic.rw.domain.AppointmentStatus.COMPLETED")
    int cancelDoctorDay(@Param("doctorId") UUID doctorId, @Param("date") LocalDate date);

    // BONUS 2 (JPQL DELETE)
    @Modifying
    @Query("DELETE FROM Appointment a WHERE a.status = kigali.clinic.rw.domain.AppointmentStatus.CANCELLED " +
           "AND a.appointmentDate < :date")
    int deleteCancelledBefore(@Param("date") LocalDate date);

    //D1
    List<Appointment> findByDoctorIdAndAppointmentDateAndStatusNot(UUID doctorId, LocalDate date, AppointmentStatus status);

    //D2
    List<Appointment> findByPatientIdAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
            UUID patientId, LocalDate date, List<AppointmentStatus> statuses);

            //D4
            long countByAppointmentDate(LocalDate date);

            long countByStatus(AppointmentStatus status);

            // BONUS
            @Query("SELECT d.firstName, d.lastName, COUNT(a) FROM Appointment a JOIN a.doctor d " +
                   "WHERE a.status = kigali.clinic.rw.domain.AppointmentStatus.COMPLETED " +
                   "AND a.appointmentDate BETWEEN :start AND :end " +
                   "GROUP BY d.id, d.firstName, d.lastName ORDER BY COUNT(a) DESC")
            List<Object[]> findDoctorWorkload(@Param("start") LocalDate start, @Param("end") LocalDate end);
            }