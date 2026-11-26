package kigali.clinic.rw.service;

import java.util.List;
import java.util.UUID;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.OfficeRepository;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.SpecializationRepository;

@Service
public class DoctorService {
       // B1
    public List<Doctor> getDoctorsBySpecialization(String name) {
        return doctorRepo.findDoctorsBySpecialization(name);
    }

    // B2
    public List<Doctor> getDoctorsWithoutOffice() {
        return doctorRepo.findDoctorsWithoutOffice();
    }

    // used by B4 in PatientController
    public boolean doctorExists(UUID id) {
        return doctorRepo.existsById(id);
    }

    //A1
    @Transactional 
    public String addSpecialization(UUID doctorId, UUID specializationId){
        Doctor doctor = doctorRepo.findById(doctorId).orElse(null);
        if (doctor == null){
            return "The doctor with that id does not exist";

        }
        Specialization spec = specializationRepo.findById(specializationId).orElse(null);
        if (spec == null){
            return "The  specialization doesn't exist";


        }
        if (spec.getDoctors().contains(doctor)){
            return "The doctor already has that specialization";
        }
        spec.getDoctors().add(doctor);
        specializationRepo.save(spec);
        return "Specialization added to the doctor";


    }

    //A2
    @Transactional 
    public String removeSpecialization(UUID doctorId, UUID specializationId){
        Doctor doctor = doctorRepo.findById(doctorId).orElse(null);
        if (doctor == null){
            return "The doctor with that id doesnot exist";

        }

        Specialization spec = specializationRepo.findById(specializationId).orElse(null);
        if (spec == null){
            return "That specialization does not exist";
        }
        if (!spec.getDoctors().contains(doctor)){
            return "The does not have that specialization";
        }

        spec.getDoctors().remove(doctor);
        specializationRepo.save(spec);
        return "Specialization removed from the doctor";

    }

    //A4
    public String changeOffice(UUID doctorId, int officeNumber) {
        Doctor doctor = doctorRepo.findById(doctorId).orElse(null);
        if (doctor == null) {
            return "The doctor with that id does not exist";
        }

        Office office = officeRepo.findByOfficeNumber(officeNumber);
        if (office == null) {
            return "The office with that office number does not exist";
        }

        if (doctorRepo.existsByOfficeIdAndIdNot(office.getId(), doctorId)) {
            return "That office is taken by other doctor";
        }

        doctor.setOffice(office);
        doctorRepo.save(doctor);
        return "Office changed successfully";
    }

    // D1
    public Optional<List<Appointment>> getAgenda(UUID doctorId, LocalDate date) {
        if (!doctorRepo.existsById(doctorId)) {
            return Optional.empty();
        }
        return Optional.of(appointmentRepo.findByDoctorIdAndAppointmentDateAndStatusNot(
                doctorId, date, AppointmentStatus.CANCELLED));
    }

    // D3
    public List<Doctor> searchDoctors(String name) {
        return doctorRepo.searchByName(name);
    }

    // BONUS workload
    public List<Object[]> getWorkload(LocalDate start, LocalDate end) {
        return appointmentRepo.findDoctorWorkload(start, end);
    }




    
   

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private OfficeRepository officeRepo;

    @Autowired 
    private SpecializationRepository specializationRepo;

    @Autowired 
    private AppointmentRepository appointmentRepo;


    // CREATE
    public String saveDoctor(Doctor doctor) {
        resolveOffice(doctor);
        doctorRepo.save(doctor);
        return "Doctor saved successfully";
    }

    // READ (all)
    public List<Doctor> getAllDoctors() {
        return doctorRepo.findAll();
    }

    // READ (one)
    public Doctor getDoctorById(UUID id) {
        return doctorRepo.findById(id).orElse(null);
    }

    // UPDATE
    public String updateDoctor(UUID id, Doctor updatedDoctor) {
        Doctor existing = doctorRepo.findById(id).orElse(null);

        if (existing == null) {
            return "Doctor not found";
        }

        existing.setFirstName(updatedDoctor.getFirstName());
        existing.setLastName(updatedDoctor.getLastName());
        existing.setDateOfBirth(updatedDoctor.getDateOfBirth());

        resolveOffice(updatedDoctor);
        existing.setOffice(updatedDoctor.getOffice());

        doctorRepo.save(existing);
        return "Doctor updated successfully";
    }

    // DELETE
    public String deleteDoctor(UUID id) {
        Doctor existing = doctorRepo.findById(id).orElse(null);

        if (existing == null) {
            return "Doctor not found";
        }

        doctorRepo.delete(existing);
        return "Doctor deleted successfully";
    }

    // The request body only needs to send an office "stub" like {"id": "..."} inside the
    // "office" field. This looks it up to get the REAL managed Office from the database,
    // instead of Hibernate trying to insert a brand-new, incomplete office row.
    private void resolveOffice(Doctor doctor) {
        if (doctor.getOffice() == null || doctor.getOffice().getId() == null) {
            doctor.setOffice(null);
            return;
        }

        Office managedOffice = officeRepo.findById(doctor.getOffice().getId()).orElse(null);
        doctor.setOffice(managedOffice);
    }
}
