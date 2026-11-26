package kigali.clinic.rw.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Presicription;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.PresicriptionRepository;

@Service
public class PrescriptionService {

    @Autowired
    private PresicriptionRepository prescriptionRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    // C1
    public String savePrescription(UUID appointmentId, Presicription prescription) {
        Appointment appointment = appointmentRepo.findById(appointmentId).orElse(null);

        if (appointment == null) {
            return "The appointment with that id does not exist";
        }

        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            return "Prescriptions are only for COMPLETED appointments";
        }

        prescription.setIssuedDate(LocalDate.now());
        prescription.setAppointment(appointment);
        prescriptionRepo.save(prescription);
        return "Prescription saved successfully";
    }

    // C2
    public Optional<List<Presicription>> getPrescriptionsOfAppointment(UUID appointmentId) {
        Appointment appointment = appointmentRepo.findById(appointmentId).orElse(null);

        if (appointment == null) {
            return Optional.empty();
        }
        return Optional.of(prescriptionRepo.findByAppointment(appointment));
    }

    // C3
    public List<Presicription> getPrescriptionHistory(String ssNumber) {
        return prescriptionRepo.findHistoryBySsNumber(ssNumber);
    }

    // C4 update
    public String updatePrescription(UUID id, Presicription updated) {
        Presicription existing = prescriptionRepo.findById(id).orElse(null);

        if (existing == null) {
            return "The prescription with that id does not exist";
        }

        existing.setMedicineName(updated.getMedicineName());
        existing.setDosage(updated.getDosage());
        existing.setDurationDays(updated.getDurationDays());

        prescriptionRepo.save(existing);
        return "Prescription updated successfully";
    }

    // C4 delete
    public String deletePrescription(UUID id) {
        Presicription existing = prescriptionRepo.findById(id).orElse(null);

        if (existing == null) {
            return "The prescription with that id does not exist";
        }

        prescriptionRepo.delete(existing);
        return "Prescription deleted successfully";
    }

    // BONUS
    public List<Object[]> getTopMedicines() {
        return prescriptionRepo.findTopMedicines();
    }
}
