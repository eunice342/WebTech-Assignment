package kigali.clinic.rw.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PatchMapping;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.service.DoctorService;

@RestController
@RequestMapping(value = "/api/doctors")
public class DoctorController {
    //B1
    @GetMapping(value = "/by-specialization")
    public ResponseEntity<List<Doctor>> getBySpecialization(@RequestParam String name){
        return new ResponseEntity<>(doctorServ.getDoctorsBySpecialization(name), HttpStatus.OK);
    }
    //B2
    @GetMapping(value = "/without-office")
    public ResponseEntity<List<Doctor>> getWithoutOffice(){
        return new ResponseEntity<>(doctorServ.getDoctorsWithoutOffice(), HttpStatus.OK);
    }

        // A1: PUT /api/doctors/{doctorId}/specializations/{specializationId}
    @PutMapping(value = "/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<?> addSpecialization(@PathVariable UUID doctorId, @PathVariable UUID specializationId) {
        String msg = doctorServ.addSpecialization(doctorId, specializationId);

        if (msg.equals("Specialization added to the doctor")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.equals("The doctor already has that specialization")) {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        }
    }

    // A2: DELETE /api/doctors/{doctorId}/specializations/{specializationId}
    @DeleteMapping(value = "/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<?> removeSpecialization(@PathVariable UUID doctorId, @PathVariable UUID specializationId) {
        String msg = doctorServ.removeSpecialization(doctorId, specializationId);

        if (msg.equals("Specialization removed from the doctor")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.equals("The doctor does not have that specialization")) {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        }
    }

    // A4: PATCH /api/doctors/{doctorId}/office?officeNumber=104
    @PatchMapping(value = "/{doctorId}/office")
    public ResponseEntity<?> changeOffice(@PathVariable UUID doctorId, @RequestParam int officeNumber) {
        String msg = doctorServ.changeOffice(doctorId, officeNumber);

        if (msg.equals("Office changed successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.equals("That office is taken by other doctor")) {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        }
    }

    // D1: GET /api/doctors/{doctorId}/agenda?date=2026-10-20
    @GetMapping(value = "/{doctorId}/agenda")
    public ResponseEntity<?> getAgenda(@PathVariable UUID doctorId, @RequestParam String date) {
        LocalDate day = LocalDate.parse(date);
        return doctorServ.getAgenda(doctorId, day)
                .<ResponseEntity<?>>map(list -> new ResponseEntity<>(list, HttpStatus.OK))
                .orElse(new ResponseEntity<>("The doctor with that id does not exist", HttpStatus.NOT_FOUND));
    }

    // D3: GET /api/doctors/search?name=gis
    @GetMapping(value = "/search")
    public ResponseEntity<List<Doctor>> searchDoctors(@RequestParam String name) {
        return new ResponseEntity<>(doctorServ.searchDoctors(name), HttpStatus.OK);
    }

    // BONUS: GET /api/doctors/workload?start=2026-10-01&end=2026-10-31
    @GetMapping(value = "/workload")
    public ResponseEntity<List<Object[]>> getWorkload(@RequestParam String start, @RequestParam String end) {
        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);
        return new ResponseEntity<>(doctorServ.getWorkload(startDate, endDate), HttpStatus.OK);
    }



    @Autowired
    private DoctorService doctorServ;

    

    // CREATE
    @PostMapping(value = "/save")
    public ResponseEntity<?> saveDoctor(@RequestBody Doctor doctor) {
        String returnedMessage = doctorServ.saveDoctor(doctor);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }

    // READ (all)
    @GetMapping(value = "/all")
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        return new ResponseEntity<>(doctorServ.getAllDoctors(), HttpStatus.OK);
    }

    // READ (one)
    @GetMapping(value = "/{id}")
    public ResponseEntity<?> getDoctorById(@PathVariable UUID id) {
        Doctor doctor = doctorServ.getDoctorById(id);

        if (doctor == null) {
            return new ResponseEntity<>("Doctor not found", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(doctor, HttpStatus.OK);
    }

    // UPDATE
    @PutMapping(value = "/update/{id}")
    public ResponseEntity<?> updateDoctor(@PathVariable UUID id, @RequestBody Doctor doctor) {
        String returnedMessage = doctorServ.updateDoctor(id, doctor);

        if (returnedMessage.equals("Doctor updated successfully")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        }
    }

    // DELETE
    @DeleteMapping(value = "/delete/{id}")
    public ResponseEntity<?> deleteDoctor(@PathVariable UUID id) {
        String returnedMessage = doctorServ.deleteDoctor(id);

        if (returnedMessage.equals("Doctor deleted successfully")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        }
    }
}
