package kigali.clinic.rw.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.PatientRepository;
import kigali.clinic.rw.repository.PresicriptionRepository;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepo;

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private PatientRepository patientRepo;

    @Autowired
    private PresicriptionRepository presicriptionRepo;


    // CREATE + A4 (no double booking)
    public String saveAppointment(Appointment appointment) {

        if (appointment.getDoctor() == null || appointment.getPatient() == null) {
            return "Doctor or patient not found";
        }
        if (appointment.getAppointmentDate() != null
                && appointment.getAppointmentDate().isBefore(LocalDate.now())) {
            return "Appointment date cannot be in the past";
        }

        Doctor doctor = doctorRepo.findById(appointment.getDoctor().getId()).orElse(null);
        Patient patient = patientRepo.findById(appointment.getPatient().getId()).orElse(null);

        if (doctor == null || patient == null) {
            return "Doctor or patient not found";
        }

        boolean booked = appointmentRepo.existsByDoctorIdAndAppointmentDateAndStatusNot(
                doctor.getId(), appointment.getAppointmentDate(), AppointmentStatus.CANCELLED);

        if (booked) {
            return "Doctor is already booked on that date";
        }

        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointmentRepo.save(appointment);
        return "Appointment saved successfully";
    }

    // READ (all)
    public List<Appointment> getAllAppointments() {
        return appointmentRepo.findAll();
    }

    // READ (one)
    public Optional<Appointment> getAppointmentById(UUID id) {
        return appointmentRepo.findById(id);
    }

    // UPDATE
    public String updateAppointment(UUID id, Appointment updated) {
        Appointment existing = appointmentRepo.findById(id).orElse(null);

        if (existing == null) {
            return "Appointment not found";
        }

        existing.setAppointmentDate(updated.getAppointmentDate());
        existing.setReason(updated.getReason());
        

        appointmentRepo.save(existing);
        return "Appointment updated successfully";
    }

    // DELETE
    public String deleteAppointment(UUID id) {
        Appointment existing = appointmentRepo.findById(id).orElse(null);

        if (existing == null) {
            return "Appointment not found";
        }
                if (presicriptionRepo.existsByAppointmentId(id)) {
            return "That appointment has prescriptions, delete them first";
        }

        appointmentRepo.delete(existing);
        return "Appointment deleted successfully";
    }

    // A2
    public List<Appointment> getAppointmentsByStatus(AppointmentStatus status) {
        return appointmentRepo.findByStatusOrderByAppointmentDateAsc(status);
    }

    // A3
    public List<Appointment> getAppointmentsBetween(LocalDate start, LocalDate end) {
        return appointmentRepo.findByAppointmentDateBetweenOrderByAppointmentDateAsc(start, end);
    }

    // C1
    public List<Object[]> getCountByStatus() {
        return appointmentRepo.countByStatusGrouped();
    }

    // C4
    @Transactional
    public String cancelDay(UUID doctorId, LocalDate date) {
        int count = appointmentRepo.cancelDoctorDay(doctorId, date);
        return count + " appointments cancelled";
    }

    // BONUS 1
    public Page<Appointment> getAppointmentsPage(Pageable pageable) {
        return appointmentRepo.findAll(pageable);
    }

    // BONUS 2
    @Transactional
    public String deleteCancelledBefore(LocalDate date) {
        int count = appointmentRepo.deleteCancelledBefore(date);
        return count + " appointments deleted";
    }

        // B2: status flow
    public String updateStatus(UUID id, AppointmentStatus newStatus) {
        Appointment existing = appointmentRepo.findById(id).orElse(null);

        if (existing == null) {
            return "The appointment with that id does not exist";
        }

        AppointmentStatus current = existing.getStatus();
        boolean allowed = false;

        if (current == AppointmentStatus.SCHEDULED
                && (newStatus == AppointmentStatus.CONFIRMED || newStatus == AppointmentStatus.CANCELLED)) {
            allowed = true;
        }
        if (current == AppointmentStatus.CONFIRMED
                && (newStatus == AppointmentStatus.COMPLETED || newStatus == AppointmentStatus.CANCELLED)) {
            allowed = true;
        }

        if (!allowed) {
            return "Cannot change status from " + current + " to " + newStatus;
        }

        existing.setStatus(newStatus);
        appointmentRepo.save(existing);
        return "Appointment status updated successfully";
    }

    // B3: reschedule
    public String rescheduleAppointment(UUID id, LocalDate newDate) {
        Appointment existing = appointmentRepo.findById(id).orElse(null);

        if (existing == null) {
            return "The appointment with that id does not exist";
        }

        if (existing.getStatus() == AppointmentStatus.COMPLETED
                || existing.getStatus() == AppointmentStatus.CANCELLED) {
            return "A " + existing.getStatus() + " appointment cannot be rescheduled";
        }

        if (newDate.isBefore(LocalDate.now())) {
            return "Appointment date cannot be in the past";
        }

        boolean booked = appointmentRepo.existsByDoctorIdAndAppointmentDateAndStatusNot(
                existing.getDoctor().getId(), newDate, AppointmentStatus.CANCELLED);

        if (booked) {
            return "Doctor is already booked on that date";
        }

        existing.setAppointmentDate(newDate);
        existing.setStatus(AppointmentStatus.SCHEDULED);
        appointmentRepo.save(existing);
        return "Appointment rescheduled successfully";
    }
}