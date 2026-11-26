package kigali.clinic.rw.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import kigali.clinic.rw.service.DoctorService;

import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.service.PatientService;

@RestController
@RequestMapping(value = "/api/patients")
public class PatientController {
   

    @Autowired
    private PatientService patientServ;
    @Autowired private DoctorService doctorServ;

     //A1
    
    @GetMapping(value = "/by-last-name")
    public ResponseEntity<List<Patient>> getByLastName(@RequestParam String lastName) {
        return new ResponseEntity<>(patientServ.getPatientsByLastName(lastName), HttpStatus.OK);
    }

    // B4
    @GetMapping(value = "/of-doctor/{doctorId}")
    public ResponseEntity<?> getPatientsOfDoctor(@PathVariable UUID doctorId) {
        if (!doctorServ.doctorExists(doctorId)) {
            return new ResponseEntity<>("The doctor with that id does not exist", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(patientServ.getPatientsOfDoctor(doctorId), HttpStatus.OK);
    }

    // C2
    @GetMapping(value = "/frequent")
    public ResponseEntity<List<Patient>> getFrequent(@RequestParam long min) {
        return new ResponseEntity<>(patientServ.getFrequentPatients(min), HttpStatus.OK);
    }

        // D2: GET /api/patients/{ssNumber}/upcoming
    @GetMapping(value = "/{ssNumber}/upcoming")
    public ResponseEntity<?> getUpcoming(@PathVariable String ssNumber) {
        return patientServ.getUpcomingAppointments(ssNumber)
                .<ResponseEntity<?>>map(list -> new ResponseEntity<>(list, HttpStatus.OK))
                .orElse(new ResponseEntity<>("That patient with that ssnumber does not exist", HttpStatus.NOT_FOUND));
    }

    // CREATE
    @PostMapping(value = "/save")
    public ResponseEntity<?> savePatient(@RequestBody Patient patient) {
        String returnedMessage = patientServ.savePatient(patient);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }

    // READ (all)
    @GetMapping(value = "/all")
    public ResponseEntity<List<Patient>> getAllPatients() {
        return new ResponseEntity<>(patientServ.getAllPatients(), HttpStatus.OK);
    }

    // READ (one)
    @GetMapping(value = "/{id}")
    public ResponseEntity<?> getPatientById(@PathVariable UUID id) {
        Patient patient = patientServ.getPatientById(id);

        if (patient == null) {
            return new ResponseEntity<>("Patient not found", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(patient, HttpStatus.OK);
    }

    // UPDATE
    @PutMapping(value = "/update/{id}")
    public ResponseEntity<?> updatePatient(@PathVariable UUID id, @RequestBody Patient patient) {
        String returnedMessage = patientServ.updatePatient(id, patient);

        if (returnedMessage.equals("Patient updated successfully")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        }
    }

    // DELETE
    @DeleteMapping(value = "/delete/{id}")
    public ResponseEntity<?> deletePatient(@PathVariable UUID id) {
        String returnedMessage = patientServ.deletePatient(id);

        if (returnedMessage.equals("Patient deleted successfully")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        }
    }
}
