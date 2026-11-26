package kigali.clinic.rw.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import kigali.clinic.rw.domain.Presicription;
import kigali.clinic.rw.service.PrescriptionService;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/prescriptions")
public class PresicriptionController {

    @Autowired
    private PrescriptionService prescriptionServ;

    // C1: POST /api/prescriptions/save?appointmentId=...
    @PostMapping("/save")
    public ResponseEntity<?> savePrescription(@RequestParam UUID appointmentId, @RequestBody Presicription prescription) {
        String msg = prescriptionServ.savePrescription(appointmentId, prescription);

        if (msg.equals("Prescription saved successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.CREATED);
        } else if (msg.equals("The appointment with that id does not exist")) {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
        }
    }

    // C2: GET /api/prescriptions/appointment/{appointmentId}
    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<?> getByAppointment(@PathVariable UUID appointmentId) {
        return prescriptionServ.getPrescriptionsOfAppointment(appointmentId)
                .<ResponseEntity<?>>map(list -> new ResponseEntity<>(list, HttpStatus.OK))
                .orElse(new ResponseEntity<>("The appointment with that id does not exist", HttpStatus.NOT_FOUND));
    }

    // C3: GET /api/prescriptions/patient/{ssNumber}
    @GetMapping("/patient/{ssNumber}")
    public ResponseEntity<List<Presicription>> getHistory(@PathVariable String ssNumber) {
        return new ResponseEntity<>(prescriptionServ.getPrescriptionHistory(ssNumber), HttpStatus.OK);
    }

    // C4: PUT /api/prescriptions/update/{id}
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updatePrescription(@PathVariable UUID id, @RequestBody Presicription prescription) {
        String msg = prescriptionServ.updatePrescription(id, prescription);

        if (msg.equals("Prescription updated successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        }
        return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
    }

    // C4: DELETE /api/prescriptions/delete/{id}
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deletePrescription(@PathVariable UUID id) {
        String msg = prescriptionServ.deletePrescription(id);

        if (msg.equals("Prescription deleted successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        }
        return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
    }

    // BONUS: GET /api/prescriptions/stats/top-medicines
    @GetMapping("/stats/top-medicines")
    public ResponseEntity<List<Object[]>> getTopMedicines() {
        return new ResponseEntity<>(prescriptionServ.getTopMedicines(), HttpStatus.OK);
    }
}
