package kigali.clinic.rw.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.SpecializationRepository;

@Service
public class SpecializationService {

    @Autowired
    private SpecializationRepository specializationRepo;

    @Autowired
    private DoctorRepository doctorRepo;

    // CREATE
    public String saveSpecialization(Specialization specialization) {

        if (specializationRepo.findByName(specialization.getName()).isPresent()) {
            return "Specialization already exists";
        }

        resolveDoctors(specialization);
        specializationRepo.save(specialization);
        return "Specialization saved successfully";
    }

    // READ (all)
    public List<Specialization> getAllSpecializations() {
        return specializationRepo.findAll();
    }

    // READ (one)
    public Specialization getSpecializationById(UUID id) {
        return specializationRepo.findById(id).orElse(null);
    }

    // B3
    public List<Specialization> getUnusedSpecializations() {
        return specializationRepo.findUnusedSpecializations();
    }

    // UPDATE
    public String updateSpecialization(UUID id, Specialization updated) {
        Specialization existing = specializationRepo.findById(id).orElse(null);

        if (existing == null) {
            return "Specialization not found";
        }

        existing.setName(updated.getName());

        resolveDoctors(updated);
        existing.setDoctors(updated.getDoctors());

        specializationRepo.save(existing);
        return "Specialization updated successfully";
    }

    // DELETE
    public String deleteSpecialization(UUID id) {
        Specialization existing = specializationRepo.findById(id).orElse(null);

        if (existing == null) {
            return "Specialization not found";
        }

        specializationRepo.delete(existing);
        return "Specialization deleted successfully";
    }

    // Turns the doctor stubs from the request ({"id": "..."}) into real Doctor
    // entities from the database, so the join table is filled correctly.
    private void resolveDoctors(Specialization specialization) {
        if (specialization.getDoctors() == null || specialization.getDoctors().isEmpty()) {
            specialization.setDoctors(new ArrayList<>());
            return;
        }

        List<UUID> doctorIds = specialization.getDoctors().stream()
                .map(Doctor::getId)
                .collect(Collectors.toList());

        specialization.setDoctors(doctorRepo.findAllById(doctorIds));
    }
}