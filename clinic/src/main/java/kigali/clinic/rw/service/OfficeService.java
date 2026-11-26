package kigali.clinic.rw.service;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.repository.OfficeRepository;
import kigali.clinic.rw.repository.DoctorRepository;

@Service
public class OfficeService {

    @Autowired
    private OfficeRepository officeRepo;

    @Autowired(required = false)
    private DoctorRepository doctorRepo;

    // C3
    public Optional<Object[]> getBusiestOffice() {
        List<Object[]> rows = officeRepo.findOfficeAppointmentCounts(PageRequest.of(0, 1));
        return rows.stream().findFirst();
    }

    // A3
    public List<Office> getFreeOffices() {
        return officeRepo.findFreeOffices();
    }

    // CREATE
    public String saveOffice(Office office) {
        Office existing = officeRepo.findByOfficeNumber(office.getOfficeNumber());
        if (existing != null) {
            return "Office is already exist";
        }

        officeRepo.save(office);
        return "Office saved successfully";
    }

    // READ (all)
    public List<Office> getAllOffices() {
        return officeRepo.findAll();
    }

    // READ (one)
    public Office getOfficeById(UUID id) {
        return officeRepo.findById(id).orElse(null);
    }

    // UPDATE
    public String updateOffice(UUID id, Office updatedOffice) {
        Office existing = officeRepo.findById(id).orElse(null);

        if (existing == null) {
            return "Office not found";
        }

        existing.setName(updatedOffice.getName());
        existing.setOfficeNumber(updatedOffice.getOfficeNumber());

        officeRepo.save(existing);
        return "Office updated successfully";
    }

    // DELETE BY ID
    @Transactional
    public String deleteOffice(UUID id) {
        Office existing = officeRepo.findById(id).orElse(null);

        if (existing == null) {
            return "Office not found";
        }

        if (existing.getDoctor() != null) {
            existing.getDoctor().setOffice(null);
            if (doctorRepo != null) {
                doctorRepo.save(existing.getDoctor());
            }
        }

        officeRepo.delete(existing);
        return "Office deleted successfully";
    }

    // DELETE BY NUMBER
    @Transactional
    public String deleteOfficeByNumber(int officeNumber) {
        Office existing = officeRepo.findByOfficeNumber(officeNumber);

        if (existing == null) {
            return "Office not found";
        }

        if (existing.getDoctor() != null) {
            existing.getDoctor().setOffice(null);
            if (doctorRepo != null) {
                doctorRepo.save(existing.getDoctor());
            }
        }

        officeRepo.delete(existing);
        return "Office deleted successfully";
    }

    // DELETE BY NAME
    @Transactional
    public String deleteOfficeByName(String name) {
        List<Office> offices = officeRepo.findByName(name);

        if (offices == null || offices.isEmpty()) {
            return "Office not found";
        }

        for (Office existing : offices) {
            if (existing.getDoctor() != null) {
                existing.getDoctor().setOffice(null);
                if (doctorRepo != null) {
                    doctorRepo.save(existing.getDoctor());
                }
            }
            officeRepo.delete(existing);
        }
        return "Office deleted successfully";
    }
}
